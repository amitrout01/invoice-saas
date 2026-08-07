//package com.ambika.invoiceSaas.service.impl;
//
//import com.ambika.invoiceSaas.repository.UserRepository;
//import com.ambika.invoiceSaas.request.LoginRequest;
//import com.ambika.invoiceSaas.response.ApiResponse;
//import com.ambika.invoiceSaas.response.LoginResponse;
//import com.ambika.invoiceSaas.service.AuthService;
//import com.ambika.invoiceSaas.util.ResponseUtil;
//import com.ambika.invoiceSaas.security.JwtService;
//import com.ambika.invoiceSaas.security.CustomUserDetails;
//import com.ambika.invoiceSaas.exception.BusinessException;
//
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.Authentication;
//import org.springframework.stereotype.Service;
//
//@Service
//public class AuthServiceImpl implements AuthService {
//
//	private static final long serialVersionUID = 1L;
//
//	private static final Logger LOGGER = LoggerFactory.getLogger(AuthServiceImpl.class);
//
//	private final AuthenticationManager authenticationManager;
//
//	private final JwtService jwtService;
//
//	private final UserRepository userRepository;
//
//	public AuthServiceImpl(AuthenticationManager authenticationManager, JwtService jwtService,
//			UserRepository userRepository) {
//
//		this.authenticationManager = authenticationManager;
//		this.jwtService = jwtService;
//		this.userRepository = userRepository;
//	}
//
//	@Override
//	public ApiResponse login(LoginRequest loginRequest) {
//
//		LOGGER.info("Login request received for email : " + loginRequest.getEmail());
//
//		try {
//
//			Authentication authentication = authenticationManager.authenticate(
//
//					new UsernamePasswordAuthenticationToken(
//
//							loginRequest.getEmail(),
//
//							loginRequest.getPassword()));
//
//			CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
//
//			String accessToken = jwtService.generateAccessToken(userDetails);
//
//			// Refresh token will be implemented later.
//
//			LoginResponse loginResponse = new LoginResponse();
//
//			loginResponse.setAccessToken(accessToken);
//			loginResponse.setRefreshToken("");
//			loginResponse.setTokenType("Bearer");
//			loginResponse.setExpiresIn(String.valueOf(jwtService.getAccessTokenExpiration()));
//
//			LOGGER.info("User logged in successfully : " + userDetails.getUsername());
//
//			return ResponseUtil.success("Login Successful", loginResponse);
//
//		} catch (Exception ex) {
//
//			LOGGER.error("Login failed for email : " + loginRequest.getEmail(), ex);
//
//			throw new BusinessException("Invalid Email or Password");
//		}
//
//	}
//
//}