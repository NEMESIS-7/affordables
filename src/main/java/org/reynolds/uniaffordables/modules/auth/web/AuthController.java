package org.reynolds.uniaffordables.modules.auth.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.reynolds.uniaffordables.modules.auth.dto.*;
import org.reynolds.uniaffordables.modules.auth.exception.UserAlreadyExists;
import org.reynolds.uniaffordables.modules.auth.service.AuthService;
import org.reynolds.uniaffordables.modules.config.CloudinaryService;
import org.reynolds.uniaffordables.modules.config.JWTService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;
    private final JWTService jwtService;
    private final ObjectMapper objectMapper;
    private final CloudinaryService cloudinaryService;
    private final HttpServletRequest request;

    public AuthController(AuthService authService,
                          JWTService jwtService,
                          ObjectMapper objectMapper,
                          CloudinaryService cloudinaryService,
                          HttpServletRequest request) {
        this.authService = authService;
        this.jwtService = jwtService;
        this.objectMapper = objectMapper;
        this.cloudinaryService = cloudinaryService;
        this.request = request;
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody Map<String, Object> payload) {
        try {
            UserSignupDTO signupDTO = objectMapper.convertValue(payload, UserSignupDTO.class);
            return new ResponseEntity<>(authService.userSignUp(signupDTO), HttpStatus.CREATED);

        } catch (UserAlreadyExists e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.CONFLICT);
        }
    }

    @PostMapping(value = "/seller-signup", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    public ResponseEntity<?> sellerSignup(@RequestPart("seller") String payload,
                                          @RequestPart("sellerIdCardFront") MultipartFile IdCardFront,
                                          @RequestPart("sellerIdCardBack") MultipartFile IdCardBack
    ) {
        try {
            String authHeader = request.getHeader("Authorization");
            String jwtToken = authHeader.substring(7);
            UUID userID = jwtService.extractUserId(jwtToken);

            SellerSignupDTO sellerSignupDTO = objectMapper.readValue(payload, SellerSignupDTO.class);
            sellerSignupDTO.setUserId(userID);

            return new ResponseEntity<>(authService.sellerSignUp(sellerSignupDTO,
                    IdCardFront,
                    IdCardBack),
                    HttpStatus.CREATED);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(e.getMessage(), HttpStatus.CONFLICT);
        }
    }

    @PostMapping("/google/mobile")
    public ResponseEntity<?> mobileOauth(@RequestBody OauthPayload payload) {
        return new ResponseEntity<>(authService.loginWithGoogleIdToken(payload.idToken()), HttpStatus.OK);
    }

    @PostMapping("/picUpload")
    public ResponseEntity<?> picUpload(@RequestPart("file") MultipartFile file) throws IOException {
        return new ResponseEntity<>(cloudinaryService.uploadFile(file), HttpStatus.OK);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestWrapper request) {
        if (request.email() != null) {
            authService.login(request.email());
            return ResponseEntity.ok("OTP sent to email");

        } else if (request.phone() != null) {
            authService.sendSMS(request.phone());
            return ResponseEntity.ok("OTP sent to phone");
        }
        return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyUser(@RequestBody VerifyUserDTO verifyUserDTO) {
        try {
            return new ResponseEntity<>(authService.verifyUser(verifyUserDTO), HttpStatus.OK);
        } catch (Exception e) {
            log.error("user verification failed for user: {}", verifyUserDTO.email(), e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/resend")
    public ResponseEntity<?> resendVerificationCode(@RequestParam String email) {
        try {
            authService.resendVerificationCode(email);
            return ResponseEntity.ok("Verification code resent");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    private UUID extractID(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        String token = authHeader.substring(7);
        return jwtService.extractUserId(token);
    }

    @GetMapping("list-banks")
    public List<?> listBanks() {
        return authService.getBanks();
    }
}

