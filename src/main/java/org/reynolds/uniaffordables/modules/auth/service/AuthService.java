package org.reynolds.uniaffordables.modules.auth.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import io.github.cdimascio.dotenv.Dotenv;
import lombok.extern.slf4j.Slf4j;
import org.reynolds.uniaffordables.modules.auth.dto.*;
import org.reynolds.uniaffordables.modules.auth.exception.InvalidOTP;
import org.reynolds.uniaffordables.modules.auth.exception.UserAlreadyExists;
import org.reynolds.uniaffordables.modules.config.CloudinaryService;
import org.reynolds.uniaffordables.modules.config.EmailService;
import org.reynolds.uniaffordables.modules.config.JWTService;
import org.reynolds.uniaffordables.modules.payment.dto.PaymentRequest;
import org.reynolds.uniaffordables.modules.payment.dto.PaymentResponse;
import org.reynolds.uniaffordables.modules.payment.models.TransferRecipient;
import org.reynolds.uniaffordables.modules.payment.repository.TransferRecipientRepository;
import org.reynolds.uniaffordables.modules.payment.service.SubAccountsService;
import org.reynolds.uniaffordables.modules.user.enums.Roles;
import org.reynolds.uniaffordables.modules.user.enums.SellerStatus;
import org.reynolds.uniaffordables.modules.user.exceptions.UserNotFoundException;
import org.reynolds.uniaffordables.modules.user.models.Sellers;
import org.reynolds.uniaffordables.modules.user.models.Users;
import org.reynolds.uniaffordables.modules.user.repository.SellersRepository;
import org.reynolds.uniaffordables.modules.user.repository.UserRepository;
import org.reynolds.uniaffordables.modules.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.thymeleaf.context.Context;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.regex.Pattern;

@Slf4j
@Service
public class AuthService {
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final JWTService jwtService;
    private final OTPService otpService;
    private final SellersRepository sellersRepository;
    private final UserService userService;
    private final CloudinaryService cloudinaryService;
    private final RestTemplate restTemplate;
    private final TransferRecipientRepository transferRecipientRepository;
    private final SubAccountsService subAccountsService;
    private final ArkeselSMSService arkeselSMSService;
    private final ObjectMapper objectMapper;

    Dotenv dotenv = Dotenv.configure().load();
    private final String secretKey = dotenv.get("PAYSTACK_SECRET");

    @Autowired
    public AuthService(UserRepository userRepository,
                       EmailService emailService,
                       JWTService jwtService,
                       OTPService otpService,
                       SellersRepository sellersRepository,
                       UserService userService,
                       CloudinaryService cloudinaryService,
                       RestTemplate restTemplate,
                       TransferRecipientRepository transferRecipientRepository,
                       SubAccountsService subAccountsService,
                       ArkeselSMSService arkeselSMSService, ObjectMapper objectMapper) {
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.jwtService = jwtService;
        this.otpService = otpService;
        this.sellersRepository = sellersRepository;
        this.userService = userService;
        this.cloudinaryService = cloudinaryService;
        this.restTemplate = restTemplate;
        this.transferRecipientRepository = transferRecipientRepository;
        this.subAccountsService = subAccountsService;
        this.arkeselSMSService = arkeselSMSService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public Users userSignUp(UserSignupDTO input) {
        if (input.email() == null || input.email().isEmpty()) {
            throw new UserNotFoundException("Email is required");
        }

        Optional<Users> existingUser = userRepository.findByEmailOrPhone(input.email());
        if (existingUser.isPresent()) {
            throw new UserAlreadyExists("User with this email or phone number already exists");
        }

        Users buyer = new Users();
        buyer.setEmail(input.email());
        buyer.setFullName(input.fullName());
        buyer.setPhone(input.phoneNumber());
        buyer.setRole(Roles.BUYER);

        userRepository.save(buyer);

        String otp = otpService.generateAndStoreOTP(buyer.getEmail());

        Context context = new Context();
        context.setVariable("otp", otp);
        context.setVariable("username", buyer.getFullName());

        EmailRequest request = new EmailRequest();
        request.setRecipient(buyer.getEmail());
        request.setSubject("Account Creation with UNIAffordables");

        emailService.sendEmail(request, "CreateAccount", context);
        return buyer;
    }

    public void sendSMS(String phone) {
        String otp = otpService.generateAndStoreOTP(phone);
        arkeselSMSService.sendSMSResponse(otp, phone);
    }

    @Transactional
    public SellerSignupResponse sellerSignUp(SellerSignupDTO input, MultipartFile idCardFront, MultipartFile idCardBack) throws IOException {
        try {
            Users user = userRepository.findById(input.getUserId())
                    .orElseThrow(() -> new UserNotFoundException("User not found"));

            String idCardFrontImage = cloudinaryService.uploadFile(idCardFront);
            String idCardBackImage = cloudinaryService.uploadFile(idCardBack);

            Sellers seller = new Sellers();
            seller.setUserId(user.getUserId()); // Store user ID instead of entity
            seller.setBusinessName(input.getBusinessName());
            seller.setOwnerName(user.getFullName());
            seller.setCity(input.getCity());
            seller.setAddress(input.getStreetAddress());
            seller.setRegion(input.getRegion());
            seller.setUserReferences(input.getUserReferences());
            seller.setStatus(SellerStatus.INACTIVE);

            Map<String, String> idCardImages = new HashMap<>();
            idCardImages.put("idFront", idCardFrontImage);
            idCardImages.put("idBack", idCardBackImage);
            seller.setSellerIdCard(objectMapper.writeValueAsString(idCardImages));

            sellersRepository.save(seller);

            // Initialize payment for seller registration
            PaymentRequest paymentRequest = new PaymentRequest();
            paymentRequest.setAmount("10000");
            paymentRequest.setReference(seller.getSellerId());
            paymentRequest.setEmail(user.getEmail());

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + secretKey);
            headers.set("Content-Type", "application/json");
            String url = "https://api.paystack.co/transaction/initialize";

            HttpEntity<PaymentRequest> request = new HttpEntity<>(paymentRequest, headers);

            ResponseEntity<PaymentResponse> sellerPaymentResponse = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    PaymentResponse.class
            );

            SellerSignupResponse sellerSignupResponse = new SellerSignupResponse(
                    sellerPaymentResponse.getBody(),
                    seller
            );

            // Send confirmation email to seller
            Context context = new Context();
            context.setVariable("username", user.getFullName());
            context.setVariable("paymentlink", sellerPaymentResponse.getBody().getData().getAuthorization_url());

            EmailRequest emailRequest = EmailRequest.builder()
                    .recipient(user.getEmail())
                    .subject("Seller Registration With UniAffordables")
                    .build();
            emailService.sendEmail(emailRequest, "SellerSignupEmail", context);

            // Notify all admins
            notifyAdminsAboutNewSeller(seller);

            log.info("Seller signup completed for user: {}", user.getEmail());
            return sellerSignupResponse;

        } catch (Exception e) {
            log.error("Error during seller signup", e);
            throw new RuntimeException("Seller signup failed: " + e.getMessage(), e);
        }
    }

    /**
     * Notify all admins about a new seller signup
     */
    private void notifyAdminsAboutNewSeller(Sellers seller) {
        try {
            List<Users> admins = userRepository.findByRole(Roles.ADMIN);

            if (admins.isEmpty()) {
                log.warn("No admins found to notify about new seller");
                return;
            }

            for (Users admin : admins) {
                try {
                    EmailRequest adminAlert = EmailRequest.builder()
                            .recipient(admin.getEmail())
                            .subject("New Seller Signup")
                            .build();

                    Context adminContext = new Context();
                    adminContext.setVariable("businessName", seller.getBusinessName());
                    adminContext.setVariable("ownerName", seller.getOwnerName());
                    adminContext.setVariable("city", seller.getCity());
                    adminContext.setVariable("region", seller.getRegion());

                    emailService.sendEmail(adminAlert, "AdminSellerSignupAlert", adminContext);
                    log.info("Admin notification sent to: {}", admin.getEmail());
                } catch (Exception e) {
                    log.error("Failed to send admin notification to: {}", admin.getEmail(), e);
                    // Continue with other admins
                }
            }
        } catch (Exception e) {
            log.error("Error notifying admins about new seller", e);
            // Don't throw - this shouldn't fail the signup
        }
    }

    /**
     * Create a transfer recipient for seller payouts
     */
    private TransferRecipientResponse createTransferRecipient(Sellers seller) {
        // Get the user for phone number
        Users user = userRepository.findById(seller.getUserId())
                .orElseThrow(() -> new UserNotFoundException("User not found for seller"));

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + secretKey);
        headers.set("Content-Type", "application/json");

        TransferRecipient transferRecipient = new TransferRecipient();
        transferRecipient.setType("mobile_money");
        transferRecipient.setName(seller.getOwnerName());
        transferRecipient.setAccount_number(user.getPhone());
        transferRecipient.setCurrency("GHS");
        transferRecipient.setBank_code("ATL");

        transferRecipientRepository.save(transferRecipient);
        transferRecipientRepository.flush();

        sellersRepository.saveAndFlush(seller);

        String transferRecipientURI = "https://api.paystack.co/transferrecipient";
        HttpEntity<TransferRecipient> request = new HttpEntity<>(transferRecipient, headers);

        ResponseEntity<TransferRecipientResponse> responseEntity = restTemplate.exchange(
                transferRecipientURI,
                HttpMethod.POST,
                request,
                TransferRecipientResponse.class
        );

        return responseEntity.getBody();
    }

    private boolean checkForNumber(String email) {
        String regexPattern = "^\\d{10,13}$";
        return patternMatches(email, regexPattern);
    }

    private boolean patternMatches(String phoneNumber, String regexPattern) {
        return Pattern.compile(regexPattern)
                .matcher(phoneNumber)
                .matches();
    }

    public boolean login(String email) {
        try {
            if (email == null || email.trim().isEmpty()) {
                throw new IllegalArgumentException("Email cannot be null or empty");
            }

            Users user = userRepository.findByEmailOrPhone(email)
                    .orElseThrow(() -> new UserNotFoundException("User not found"));

            if (!user.isEnabled()) {
                throw new UserNotFoundException("User not verified. Please verify your account and try again.");
            }

            String otp = otpService.generateAndStoreOTP(user.getEmail());

            // Check if it's a phone number login
            if (checkForNumber(email)) {
                arkeselSMSService.sendSMSResponse(otp, user.getPhone());
                return true;
            }

            // Send OTP via email
            Context context = new Context();
            context.setVariable("otp", otp);

            EmailRequest emailRequest = new EmailRequest();
            emailRequest.setRecipient(email);
            emailRequest.setSubject("Login OTP request");

            emailService.sendEmail(emailRequest, "LoginEmailTemplate", context);
            return true;

        } catch (IllegalArgumentException | UserNotFoundException e) {
            log.error("Login failed for: {}", email, e);
            throw new RuntimeException(e);
        }
    }

    public LoginResponse loginWithGoogle(String idToken) throws GeneralSecurityException, IOException {
        String googleClientID = dotenv.get("OAUTH_CLIENT_ID");
        GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                new NetHttpTransport(),
                GsonFactory.getDefaultInstance()
        ).setAudience(Collections.singletonList(googleClientID))
                .build();

        GoogleIdToken token = verifier.verify(idToken);

        if (token == null) {
            throw new InvalidOTP("Token is invalid");
        }

        GoogleIdToken.Payload payload = token.getPayload();
        String email = payload.getEmail();
        String name = (String) payload.get("name");

        Users user = userRepository.findByEmailOrPhone(email)
                .orElseGet(() -> {
                    Users newUser = new Users();
                    newUser.setEmail(email);
                    newUser.setFullName(name);
                    newUser.setRole(Roles.BUYER);
                    newUser.setEnabled(true);
                    return userRepository.save(newUser);
                });

        String accessToken = jwtService.generateToken(email, 15552000000L, user.getRole(), user.getUserId());

        LoginResponse response = new LoginResponse();
        response.setMessage("Google auth successful");
        response.setSuccess(true);
        response.setToken(accessToken);
        response.setRole(user.getRole().toString());
        response.setUserId(user.getUserId());

        // If user is a seller, get seller ID
        if (user.getRole().equals(Roles.SELLER)) {
            sellersRepository.findByUserId(user.getUserId())
                    .ifPresent(seller -> response.setSellerId(seller.getSellerId()));
        }

        return response;
    }

    public LoginResponse loginWithGoogleIdToken(String idToken) {
        try {
            // 1. Parse the token
            SignedJWT signedJWT = SignedJWT.parse(idToken);
            JWTClaimsSet claims = signedJWT.getJWTClaimsSet();

            // 2. Extract claims
            String email = claims.getStringClaim("email");
            String name = claims.getStringClaim("name");
            String aud = claims.getAudience().get(0); // client ID
            String issuer = claims.getIssuer();

            // 3. Validate issuer
            if (!"https://accounts.google.com".equals(issuer) &&
                    !"accounts.google.com".equals(issuer)) {
                throw new RuntimeException("Invalid issuer");
            }

            // 4. Validate client ID
            Set<String> expectedClientIds = Set.of(
                    dotenv.get("OAUTH_CLIENT_ID"),
                    dotenv.get("OAUTH_CLIENT_ID_IOS"),
                    dotenv.get("OAUTH_CLIENT_ID_ANDROID")
            );
            if (!expectedClientIds.contains(aud)) {
                throw new RuntimeException("Invalid client ID");
            }

            // 5. Load or create user
            Users user = userRepository.findByEmailOrPhone(email)
                    .orElseGet(() -> {
                        Users newUser = new Users();
                        newUser.setEmail(email);
                        newUser.setFullName(name);
                        newUser.setRole(Roles.BUYER);
                        newUser.setEnabled(true);
                        return userRepository.save(newUser);
                    });

            // 6. Issue JWT
            String accessToken = jwtService.generateToken(
                    email,
                    15552000000L,
                    user.getRole(),
                    user.getUserId()
            );

            // 7. Build response
            LoginResponse response = new LoginResponse();
            response.setMessage("Google auth successful");
            response.setSuccess(true);
            response.setToken(accessToken);
            response.setRole(user.getRole().toString());
            response.setUserId(user.getUserId());

            // If user is a seller, get seller ID
            if (user.getRole().equals(Roles.SELLER)) {
                sellersRepository.findByUserId(user.getUserId())
                        .ifPresent(seller -> response.setSellerId(seller.getSellerId()));
            }

            return response;

        } catch (Exception e) {
            log.error("Google ID token login unsuccessful", e);
            throw new RuntimeException("Invalid Google token", e);
        }
    }

    public LoginResponse loginWithGooglePayload(String payloadJson) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode node = mapper.readTree(payloadJson);

        String aud = node.get("aud").asText();
        if (!aud.equals(dotenv.get("OAUTH_CLIENT_ID"))) {
            throw new SecurityException("Invalid client ID");
        }

        String email = node.get("email").asText();
        String name = node.get("name").asText();

        Users user = userRepository.findByEmailOrPhone(email)
                .orElseGet(() -> {
                    Users newUser = new Users();
                    newUser.setEmail(email);
                    newUser.setFullName(name);
                    newUser.setRole(Roles.BUYER);
                    newUser.setEnabled(true);
                    return userRepository.save(newUser);
                });

        String accessToken = jwtService.generateToken(email, 15552000000L, user.getRole(), user.getUserId());

        LoginResponse response = new LoginResponse();
        response.setMessage("Google auth successful");
        response.setSuccess(true);
        response.setToken(accessToken);
        response.setRole(user.getRole().toString());
        response.setUserId(user.getUserId());

        // If user is a seller, get seller ID
        if (user.getRole().equals(Roles.SELLER)) {
            sellersRepository.findByUserId(user.getUserId())
                    .ifPresent(seller -> response.setSellerId(seller.getSellerId()));
        }

        return response;
    }

    public LoginResponse verifyUser(VerifyUserDTO input) {
        String identifier = input.email() == null ? input.phone() : input.email();

        Users user = userRepository.findByEmailOrPhone(identifier)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        boolean isValidOTP = otpService.verifyOTP(identifier, input.verificationCode());

        if (!isValidOTP) {
            throw new InvalidOTP("User entered an invalid OTP");
        }

        String userRole = user.getRole().toString();
        String jwtToken = jwtService.generateToken(user.getEmail(), 15552000000L, user.getRole(), user.getUserId());

        LoginResponse response = new LoginResponse();
        response.setToken(jwtToken);
        response.setSuccess(true);
        response.setMessage("User verified");
        response.setRole(userRole);
        response.setUserId(user.getUserId());

        // If user is a seller, get seller ID
        if (user.getRole().equals(Roles.SELLER)) {
            sellersRepository.findByUserId(user.getUserId())
                    .ifPresent(seller -> response.setSellerId(seller.getSellerId()));
        }

        user.setLastLoggedIn(Timestamp.from(Instant.now()));
        userRepository.save(user);

        return response;
    }

    public void resendVerificationCode(String email) {
        Users user = userRepository.findByEmailOrPhone(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        String otp = otpService.getOTP(user.getEmail());

        if (otp == null) {
            throw new IllegalArgumentException("OTP has been used. Please request for a new one by logging in again.");
        }
        sendVerificationEmail(email, otp);
    }

    public void sendVerificationEmail(String email, String otp) {
        EmailRequest request = new EmailRequest();
        request.setSubject("Verification Code");
        request.setBodyText("Please enter the verification code to continue:" + otp);
        request.setRecipient(email);

        Context context = new Context();
        context.setVariable("otp", otp);

        try {
            emailService.sendEmail(request, "", context);
        } catch (Exception e) {
            log.error("Failed to send verification email", e);
        }
    }

    private String generateVerificationCode() {
        Random random = new Random();
        int code = random.nextInt(900000) + 100000;
        return String.valueOf(code);
    }

    public List<ListBanksResponse.Data> getBanks() {
        String uri = "https://api.paystack.co/bank?currency=GHS&type=mobile_money";
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + secretKey);

        HttpEntity<?> request = new HttpEntity<>(headers);

        ResponseEntity<ListBanksResponse> response = restTemplate.exchange(
                uri,
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<ListBanksResponse>() {}
        );
        return response.getBody().getData();
    }

    public void sendArkeselCodeToEmail(String email, String userPhone) throws ExecutionException, InterruptedException {
        ArkeselResponse response = arkeselSMSService.sendOTPSms(userPhone);

        String arkeselOTP = response.code();

        Context context = new Context();
        context.setVariable("otp", arkeselOTP);

        EmailRequest emailRequest = new EmailRequest();
        emailRequest.setRecipient(email);
        emailRequest.setSubject("Login OTP request");

        emailService.sendEmail(emailRequest, "LoginEmailTemplate", context);
    }
}