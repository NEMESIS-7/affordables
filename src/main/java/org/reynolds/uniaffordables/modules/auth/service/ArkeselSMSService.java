package org.reynolds.uniaffordables.modules.auth.service;

import io.github.cdimascio.dotenv.Dotenv;
import org.reynolds.uniaffordables.modules.auth.dto.*;
import org.reynolds.uniaffordables.modules.auth.exception.SMSNotSent;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ArkeselSMSService {
    private final RestTemplate restTemplate;

    public ArkeselSMSService(RestTemplate restTemplate, OTPService oTPService) {
        this.restTemplate = restTemplate;
    }

    private static final String generateAPI = "https://sms.arkesel.com/api/otp/generate";
    private static final String verifyAPI = "https://sms.arkesel.com/api/otp/verify";
    private static final String smsAPI = "https://sms.arkesel.com/api/v2/sms/send";

    static Dotenv dotenv = Dotenv.configure().load();
    private static final String arkeselAPIKey = dotenv.get("ARKESEL_API_KEY");


    public ArkeselResponse sendOTPSms(String phoneNumber){

        ArkeselSMSPayload newSmsPayload = new ArkeselSMSPayload(
                15,
                6,
                "sms",
                "Your Verification OTP",
                phoneNumber,
                "Arkesel",
                "numeric"

        );
        HttpHeaders arkeselHeaders = new HttpHeaders();
        arkeselHeaders.set("api-key", arkeselAPIKey);
        arkeselHeaders.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<ArkeselSMSPayload> smsRequest = new HttpEntity<>(newSmsPayload, arkeselHeaders);

        ResponseEntity<ArkeselResponse> arkeselSMSPayloadResponseEntity = restTemplate.exchange(
                generateAPI,
                HttpMethod.POST,
                smsRequest,
                ArkeselResponse.class

        );

        return arkeselSMSPayloadResponseEntity.getBody();
    }


    public ArkeselVerificationResponse verifyArkeselOTP(ArkeselVerificationRequest request){

        HttpHeaders arkeselVerifyOTPHeader = new HttpHeaders();
        arkeselVerifyOTPHeader.set("api-key", arkeselAPIKey);

        HttpEntity<ArkeselVerificationRequest> requestHttpEntity = new HttpEntity<>(
                request, arkeselVerifyOTPHeader
        );

        ResponseEntity<ArkeselVerificationResponse> response = restTemplate.exchange(
                verifyAPI,
                HttpMethod.POST,
                requestHttpEntity,
                ArkeselVerificationResponse.class
        );

        return response.getBody();
    }

    @Async
    public void sendSMSResponse(String otp, String phoneNumber){
        HttpHeaders headers = new HttpHeaders();
        headers.set("api-key", arkeselAPIKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> apiPayload = new HashMap<>();
        apiPayload.put("sender", "UNIA");
        apiPayload.put("message", "Hello, use this OTP to continue: " + otp +"\n It will expire in 5 minutes.");
        apiPayload.put("recipients", List.of(phoneNumber));

        HttpEntity<Object> requestHttpEntity = new HttpEntity<>(apiPayload, headers);

        try {
            ResponseEntity<ArkeselSendSMSResponse> response = restTemplate.exchange(
                    smsAPI,
                    HttpMethod.POST,
                    requestHttpEntity,
                    ArkeselSendSMSResponse.class
            );
            ArkeselSendSMSResponse exchangeResponse = response.getBody();
            assert exchangeResponse != null;
            if (!exchangeResponse.getStatus().equalsIgnoreCase("success")){
                throw new SMSNotSent("SMS failed to send");
            }
        } catch (HttpClientErrorException e) {
            e.printStackTrace();
            throw e;
        }
    }
}