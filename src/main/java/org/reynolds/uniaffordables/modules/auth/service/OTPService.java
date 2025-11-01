package org.reynolds.uniaffordables.modules.auth.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.concurrent.TimeUnit;

@Service
public class OTPService {
    private final StringRedisTemplate stringRedisTemplate;
    private static final int EXPIRE_TIME_MINUTES = 15;
    private static final SecureRandom random = new SecureRandom();

    public OTPService(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public void storeOTP(String email, String otp) {
        stringRedisTemplate.opsForValue().set("OTP: " + email, otp, 15, TimeUnit.MINUTES);
    }

    public String getOTP(String email) {
        return stringRedisTemplate.opsForValue().get(email);
    }

    public void deleteOTP(String email) {
        if (email != null) {
            stringRedisTemplate.delete(email);
        }
    }

    public String generateAndStoreOTP(String identifier) {
        if (identifier == null) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }

        String otp = generateOTP();
        stringRedisTemplate.opsForValue().set(identifier, otp, EXPIRE_TIME_MINUTES, TimeUnit.MINUTES);
        return otp;
    }

    public boolean verifyOTP(String identifier, String otp) {
        String storedOTP = stringRedisTemplate.opsForValue().get(identifier);
        if(storedOTP == null || !storedOTP.equals(otp)) {
            return false;
        }
        stringRedisTemplate.delete(identifier);
        return true;
    }

    private String generateOTP() {
        int otp = random.nextInt(1000, 9000);
        return String.valueOf(otp);
    }
}
