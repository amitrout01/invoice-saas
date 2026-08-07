//package com.ambika.invoiceSaas.security;
//
//import java.util.Date;
//import java.util.HashMap;
//import java.util.Map;
//import java.util.function.Function;
//
//import javax.crypto.SecretKey;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.stereotype.Service;
//
//import io.jsonwebtoken.Claims;
//import io.jsonwebtoken.Jwts;
//import java.nio.charset.StandardCharsets;
//import io.jsonwebtoken.security.Keys;
//
//@Service
//public class JwtService {
//
//	private final JwtProperties jwtProperties;
//
//	@Autowired
//	public JwtService(JwtProperties jwtProperties) {
//		this.jwtProperties = jwtProperties;
//	}
//
//	/**
//	 * Generate Access Token
//	 */
//	public String generateAccessToken(UserDetails userDetails) {
//
//		Map<String, Object> claims = new HashMap<>();
//
//		return buildToken(claims, userDetails, jwtProperties.getAccessTokenExpiration());
//	}
//
//	/**
//	 * Generate Refresh Token
//	 */
//	public String generateRefreshToken(UserDetails userDetails) {
//
//		Map<String, Object> claims = new HashMap<>();
//
//		claims.put("type", "REFRESH_TOKEN");
//
//		return buildToken(claims, userDetails, jwtProperties.getRefreshTokenExpiration());
//	}
//
//	/**
//	 * Common JWT Builder
//	 */
//	private String buildToken(Map<String, Object> claims, UserDetails userDetails, Long expiration) {
//
//		Date now = new Date();
//
//		Date expiryDate = new Date(now.getTime() + expiration);
//
//		return Jwts.builder().claims(claims).subject(userDetails.getUsername()).issuedAt(now).expiration(expiryDate)
//				.signWith(getSigningKey()).compact();
//	}
//
//	// Extract Username
//	public String extractUsername(String token) {
//
//		return extractClaim(token, Claims::getSubject);
//	}
//
//	// Extract Expiration
//	public Date extractExpiration(String token) {
//
//		return extractClaim(token, Claims::getExpiration);
//	}
//
//	// Generic Claim Extractor
//	public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
//
//		Claims claims = extractAllClaims(token);
//
//		return claimsResolver.apply(claims);
//	}
//
//	// Extract All Claims
//	private Claims extractAllClaims(String token) {
//
//		return Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token).getPayload();
//	}
//
//	// Validate Token
//	public boolean isTokenValid(String token, UserDetails userDetails) {
//
//		String username = extractUsername(token);
//
//		return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
//	}
//
//	// Check Token Expired
//	private boolean isTokenExpired(String token) {
//
//		return extractExpiration(token).before(new Date());
//	}
//
//	// Secret Key
//	private SecretKey getSigningKey() {
//
//		return Keys.hmacShaKeyFor(jwtProperties.getSecretKey().getBytes(StandardCharsets.UTF_8));
//	}
//
//	// Access Token Expiration
//	public Long getAccessTokenExpiration() {
//
//		return jwtProperties.getAccessTokenExpiration();
//	}
//
//	// Refresh Token Expiration
//	public Long getRefreshTokenExpiration() {
//
//		return jwtProperties.getRefreshTokenExpiration();
//	}
//
//}