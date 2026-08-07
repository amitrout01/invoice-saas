//package com.ambika.invoiceSaas.security;
//
//import org.springframework.boot.context.properties.ConfigurationProperties;
//import org.springframework.stereotype.Component;
//
//@Component
//@ConfigurationProperties(prefix = "jwt")
//public class JwtProperties {
//
//	private String secretKey;
//
//	private Long accessTokenExpiration;
//
//	private Long refreshTokenExpiration;
//
//	public JwtProperties() {
//
//	}
//
//	public String getSecretKey() {
//		return secretKey;
//	}
//
//	public void setSecretKey(String secretKey) {
//		this.secretKey = secretKey;
//	}
//
//	public Long getAccessTokenExpiration() {
//		return accessTokenExpiration;
//	}
//
//	public void setAccessTokenExpiration(Long accessTokenExpiration) {
//		this.accessTokenExpiration = accessTokenExpiration;
//	}
//
//	public Long getRefreshTokenExpiration() {
//		return refreshTokenExpiration;
//	}
//
//	public void setRefreshTokenExpiration(Long refreshTokenExpiration) {
//		this.refreshTokenExpiration = refreshTokenExpiration;
//	}
//
//	@Override
//	public String toString() {
//		return "JwtProperties [secretKey=" + secretKey + ", accessTokenExpiration=" + accessTokenExpiration
//				+ ", refreshTokenExpiration=" + refreshTokenExpiration + "]";
//	}
//
//}