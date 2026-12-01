package com.ambika.invoiceSaas.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpService {

    @Autowired
    private SmsService smsService;

    // In-memory OTP storage with expiration (mobile -> {otp, expiry})
    private final Map<String, OtpRecord> otpStore = new ConcurrentHashMap<>();

    private static class OtpRecord {
        String otp;
        LocalDateTime expiresAt;

        OtpRecord(String otp, LocalDateTime expiresAt) {
            this.otp = otp;
            this.expiresAt = expiresAt;
        }
    }

    public String generateAndSendOtp(String mobileNumber) {
        String cleanPhone = mobileNumber.replaceAll("[^0-9]", "");
        if (cleanPhone.length() > 10) {
            cleanPhone = cleanPhone.substring(cleanPhone.length() - 10);
        }

        // Generate 6-digit OTP
        String otp = String.format("%06d", new Random().nextInt(999999));
        otpStore.put(cleanPhone, new OtpRecord(otp, LocalDateTime.now().plusMinutes(5)));

        String message = "Your verification OTP for Invoice SaaS is: " + otp + ". Valid for 5 minutes. Do not share it with anyone.";
        smsService.sendSms(cleanPhone, message);

        return otp;
    }

    public boolean verifyOtp(String mobileNumber, String enteredOtp) {
        String cleanPhone = mobileNumber.replaceAll("[^0-9]", "");
        if (cleanPhone.length() > 10) {
            cleanPhone = cleanPhone.substring(cleanPhone.length() - 10);
        }

        OtpRecord record = otpStore.get(cleanPhone);
        if (record == null) {
            return false;
        }

        if (LocalDateTime.now().isAfter(record.expiresAt)) {
            otpStore.remove(cleanPhone);
            return false;
        }

        boolean isValid = record.otp.equals(enteredOtp.trim());
        if (isValid) {
            otpStore.remove(cleanPhone); // One-time use
        }
        return isValid;
    }
}
