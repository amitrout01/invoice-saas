package com.ambika.invoiceSaas.loginRestController;

import com.ambika.invoiceSaas.entity.Role;
import com.ambika.invoiceSaas.entity.User;
import com.ambika.invoiceSaas.repository.RoleRepository;
import com.ambika.invoiceSaas.repository.UserRepository;
import com.ambika.invoiceSaas.request.LoginRequest;
import com.ambika.invoiceSaas.request.SignupRequest;
import com.ambika.invoiceSaas.security.JwtService;
import com.ambika.invoiceSaas.security.CustomUserDetails;
import com.ambika.invoiceSaas.constant.MessageConstant;
import com.ambika.invoiceSaas.constant.SecurityConstant;
import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.response.LoginResponse;
import com.ambika.invoiceSaas.util.ResponseUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth/api")
public class LoginController {

	private static final Logger logger = LogManager.getLogger(LoginController.class);

	private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired
	private JwtService jwtService;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private RoleRepository roleRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private com.ambika.invoiceSaas.service.OtpService otpService;

	@PostMapping("/login")
	public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request,
			HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
		try {
			Authentication authentication = authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

			CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
			String token = jwtService.generateAccessToken(userDetails);

			SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
			securityContext.setAuthentication(authentication);
			SecurityContextHolder.setContext(securityContext);
			securityContextRepository.saveContext(securityContext, httpRequest, httpResponse);

			// Set Secure HttpOnly Cookie for JWT Token
			Cookie jwtCookie = new Cookie("jwtToken", token);
			jwtCookie.setHttpOnly(true);
			jwtCookie.setSecure(httpRequest.isSecure());
			jwtCookie.setPath("/");
			jwtCookie.setMaxAge((int) (jwtService.getAccessTokenExpiration() / 1000));
			httpResponse.addCookie(jwtCookie);

			LoginResponse loginResponse = new LoginResponse();
			loginResponse.setAccessToken(token);
			loginResponse.setTokenType(SecurityConstant.BEARER.trim());
			loginResponse.setExpiresIn(String.valueOf(jwtService.getAccessTokenExpiration()));
			loginResponse.setRedirectUrl("/dashboard");

			return ResponseEntity.ok(ResponseUtil.success("Login successful", loginResponse));
		} catch (AuthenticationException e) {
			logger.warn("Authentication failed for email: {}", request.getEmail());
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
					.body(ResponseUtil.unauthorized("Invalid email or password"));
		} catch (Exception e) {
			logger.error("Unexpected error during login for email: {}", request.getEmail(), e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(ResponseUtil.serverError(MessageConstant.INTERNAL_SERVER_ERROR));
		}
	}

	@PostMapping("/mobile-login")
	public ResponseEntity<ApiResponse<String>> sendLoginOtp(@RequestBody java.util.Map<String, String> body) {
		String mobile = body.get("mobileNumber");
		if (mobile == null || mobile.trim().length() < 10) {
			return ResponseEntity.badRequest().body(ResponseUtil.badRequest("Please enter a valid 10-digit mobile number"));
		}
		String cleanMobile = mobile.replaceAll("[^0-9]", "");
		if (cleanMobile.length() > 10) cleanMobile = cleanMobile.substring(cleanMobile.length() - 10);

		if (!userRepository.existsByMobileNumber(cleanMobile)) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(ResponseUtil.notFound("Mobile number not registered. Please sign up first."));
		}

		otpService.generateAndSendOtp(cleanMobile);
		return ResponseEntity.ok(ResponseUtil.success("OTP sent successfully to " + cleanMobile, "OTP_SENT"));
	}

	@PostMapping("/verify-login-otp")
	public ResponseEntity<ApiResponse<LoginResponse>> verifyLoginOtp(@RequestBody java.util.Map<String, String> body,
			HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
		String mobile = body.get("mobileNumber");
		String otp = body.get("otp");

		if (mobile == null || otp == null) {
			return ResponseEntity.badRequest().body(ResponseUtil.badRequest("Mobile number and OTP are required"));
		}
		String cleanMobile = mobile.replaceAll("[^0-9]", "");
		if (cleanMobile.length() > 10) cleanMobile = cleanMobile.substring(cleanMobile.length() - 10);

		if (!otpService.verifyOtp(cleanMobile, otp)) {
			return ResponseEntity.badRequest().body(ResponseUtil.badRequest("Invalid or expired OTP"));
		}

		User user = userRepository.findByMobileNumber(cleanMobile).orElse(null);
		if (user == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ResponseUtil.notFound("User not found"));
		}

		CustomUserDetails userDetails = new CustomUserDetails(user);
		String token = jwtService.generateAccessToken(userDetails);

		LoginResponse loginResponse = new LoginResponse();
		loginResponse.setAccessToken(token);
		loginResponse.setTokenType(SecurityConstant.BEARER.trim());
		loginResponse.setExpiresIn(String.valueOf(jwtService.getAccessTokenExpiration()));
		loginResponse.setRedirectUrl("/dashboard");

		return ResponseEntity.ok(ResponseUtil.success("OTP verified successfully. Login granted.", loginResponse));
	}
}
