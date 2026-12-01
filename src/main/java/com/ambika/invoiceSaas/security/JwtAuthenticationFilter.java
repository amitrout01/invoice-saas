package com.ambika.invoiceSaas.security;

import com.ambika.invoiceSaas.constant.SecurityConstant;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private static final Logger LOGGER = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

	private final JwtService jwtService;
	private final CustomUserDetailsService customUserDetailsService;

	@Autowired
	public JwtAuthenticationFilter(JwtService jwtService, CustomUserDetailsService customUserDetailsService) {
		this.jwtService = jwtService;
		this.customUserDetailsService = customUserDetailsService;
	}

	@Override
	protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
			@NonNull FilterChain filterChain) throws ServletException, IOException {

		try {
			String token = null;

			// 1. Check Authorization Bearer Header
			final String authorizationHeader = request.getHeader(SecurityConstant.AUTHORIZATION);
			if (authorizationHeader != null && authorizationHeader.startsWith(SecurityConstant.BEARER)) {
				token = authorizationHeader.substring(SecurityConstant.BEARER.length()).trim();
			}

			// 2. Fallback to HttpOnly Secure Cookie
			if (token == null && request.getCookies() != null) {
				for (Cookie cookie : request.getCookies()) {
					if ("jwtToken".equals(cookie.getName()) || "accessToken".equals(cookie.getName())) {
						token = cookie.getValue();
						break;
					}
				}
			}

			if (token == null || token.isEmpty()) {
				filterChain.doFilter(request, response);
				return;
			}

			String username = jwtService.extractUsername(token);

			if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

				UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);

				if (jwtService.isTokenValid(token, userDetails)) {

					UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
							userDetails, null, userDetails.getAuthorities());

					authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

					SecurityContextHolder.getContext().setAuthentication(authentication);

					LOGGER.debug("JWT authentication successful for user: " + username);
				}
			}

		} catch (JwtException ex) {

			LOGGER.warn("Invalid JWT Token : " + ex.getMessage());

		} catch (Exception ex) {

			LOGGER.error("Unexpected error while authenticating request." + ex);

		}

		filterChain.doFilter(request, response);
	}
}
