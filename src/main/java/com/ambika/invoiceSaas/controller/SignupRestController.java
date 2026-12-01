package com.ambika.invoiceSaas.controller;

import com.ambika.invoiceSaas.entity.Role;
import com.ambika.invoiceSaas.entity.User;
import com.ambika.invoiceSaas.repository.RoleRepository;
import com.ambika.invoiceSaas.repository.UserRepository;
import com.ambika.invoiceSaas.request.SignupRequest;
import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.service.OtpService;
import com.ambika.invoiceSaas.service.SubscriptionService;
import com.ambika.invoiceSaas.util.ResponseUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth/api")
public class SignupRestController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private OtpService otpService;

    @Autowired
    private SubscriptionService subscriptionService;

    @PostMapping("/send-otp")
    public ResponseEntity<ApiResponse<String>> sendOtp(@RequestBody Map<String, String> body) {
        String mobile = body.get("mobileNumber");
        if (mobile == null || mobile.trim().length() < 10) {
            return ResponseEntity.badRequest().body(ResponseUtil.badRequest("Please enter a valid 10-digit mobile number"));
        }

        String cleanMobile = mobile.replaceAll("[^0-9]", "");
        if (cleanMobile.length() > 10) cleanMobile = cleanMobile.substring(cleanMobile.length() - 10);

        if (userRepository.existsByMobileNumber(cleanMobile)) {
            return ResponseEntity.badRequest().body(ResponseUtil.badRequest("Mobile number is already registered. Please login instead."));
        }

        otpService.generateAndSendOtp(cleanMobile);
        return ResponseEntity.ok(ResponseUtil.success("OTP sent to mobile: " + cleanMobile, "OTP_SENT"));
    }

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<String>> signup(@Valid @RequestBody SignupRequest request) {
        String cleanMobile = request.getMobileNumber().replaceAll("[^0-9]", "");
        if (cleanMobile.length() > 10) cleanMobile = cleanMobile.substring(cleanMobile.length() - 10);

        if (userRepository.existsByMobileNumber(cleanMobile)) {
            return ResponseEntity.badRequest().body(ResponseUtil.badRequest("Mobile number is already registered"));
        }

        // Verify OTP
        if (request.getOtp() == null || !otpService.verifyOtp(cleanMobile, request.getOtp())) {
            return ResponseEntity.badRequest().body(ResponseUtil.badRequest("Invalid or expired OTP. Please try again."));
        }

        // Email handling: if not provided, generate a fallback unique identifier
        String email = request.getEmail();
        if (email == null || email.isBlank()) {
            email = cleanMobile + "@invoicesaas.local";
        }

        if (userRepository.existsByEmail(email)) {
            return ResponseEntity.badRequest().body(ResponseUtil.badRequest("Email is already in use"));
        }

        Role role = roleRepository.findByRoleName("ROLE_USER")
                .orElseGet(() -> {
                    Role r = new Role();
                    r.setRoleName("ROLE_USER");
                    return roleRepository.save(r);
                });

        User user = new User();
        user.setFullName(request.getFullName());
        user.setMobileNumber(cleanMobile);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEnabled(true);
        user.setAccountNonLocked(true);
        user.setRole(role);

        User savedUser = userRepository.save(user);

        // Auto-initialize 14 days free trial for new dukandar
        subscriptionService.getOrCreateSubscription(savedUser);

        return ResponseEntity.ok(ResponseUtil.success("Account created successfully! Please login.", "SUCCESS"));
    }
}
