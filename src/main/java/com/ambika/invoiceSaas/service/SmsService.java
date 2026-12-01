package com.ambika.invoiceSaas.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SmsService {

    private static final Logger logger = LoggerFactory.getLogger(SmsService.class);

    @Value("${textbee.api-key:}")
    private String apiKey;

    @Value("${textbee.device-id:}")
    private String deviceId;

    @Value("${textbee.base-url:https://api.textbee.dev/api/v1}")
    private String baseUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public boolean sendSms(String mobileNumber, String message) {
        logger.info("Sending SMS to {}: {}", mobileNumber, message);

        // Standardize mobile number (add +91 if 10 digits)
        String phone = mobileNumber.trim();
        if (phone.length() == 10 && !phone.startsWith("+")) {
            phone = "+91" + phone;
        }

        // If TextBee credentials are provided, send live SMS via TextBee Gateway
        if (apiKey != null && !apiKey.isBlank() && deviceId != null && !deviceId.isBlank()) {
            try {
                String endpoint = baseUrl + "/gateway/devices/" + deviceId + "/send-sms";

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("x-api-key", apiKey);

                Map<String, Object> body = new HashMap<>();
                body.put("recipients", List.of(phone));
                body.put("message", message);

                HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
                ResponseEntity<String> response = restTemplate.postForEntity(endpoint, entity, String.class);

                logger.info("TextBee response status: {}", response.getStatusCode());
                return response.getStatusCode().is2xxSuccessful();
            } catch (Exception e) {
                logger.error("Failed to send SMS via TextBee: {}", e.getMessage(), e);
                // Non-breaking fallback so user signup is never halted
                return false;
            }
        } else {
            logger.warn("TextBee API key or Device ID not yet configured. Simulated OTP sent: {}", message);
            return true;
        }
    }
}
