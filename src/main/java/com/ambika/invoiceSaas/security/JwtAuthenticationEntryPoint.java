//package com.ambika.invoiceSaas.security;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.http.MediaType;
//import org.springframework.security.core.AuthenticationException;
//import org.springframework.security.web.AuthenticationEntryPoint;
//import org.springframework.stereotype.Component;
//
//import java.io.IOException;
//import java.time.LocalDateTime;
//import java.util.LinkedHashMap;
//import java.util.Map;
//
//@Component
//public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {
//
//	private static final Logger LOGGER = LoggerFactory.getLogger(JwtAuthenticationEntryPoint.class);
//
//	private final ObjectMapper objectMapper;
//
//	public JwtAuthenticationEntryPoint(ObjectMapper objectMapper) {
//		this.objectMapper = objectMapper;
//	}
//
//	@Override
//	public void commence(HttpServletRequest request, HttpServletResponse response,
//			AuthenticationException authException) throws IOException, ServletException {
//
//		LOGGER.warn("Unauthorized request. URI : + Message : " + request.getRequestURI(), authException.getMessage());
//
//		response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
//		response.setCharacterEncoding("UTF-8");
//
//		Map<String, String> responseMap = new LinkedHashMap<>();
//
//		responseMap.put("status", "401");
//		responseMap.put("success", "false");
//		responseMap.put("message", "Unauthorized Access");
//		responseMap.put("path", request.getRequestURI());
//		responseMap.put("timestamp", LocalDateTime.now().toString());
//
//		objectMapper.writeValue(response.getWriter(), responseMap);
//	}
//}