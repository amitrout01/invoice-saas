package com.ambika.invoiceSaas.response;

public class LoginResponse {

	private String accessToken;
	private String refreshToken;
	private String tokenType;
	private String expiresIn;
	private String redirectUrl;

	public LoginResponse() {
	}

	public LoginResponse(String accessToken, String refreshToken, String tokenType, String expiresIn) {

		this.accessToken = accessToken;
		this.refreshToken = refreshToken;
		this.tokenType = tokenType;
		this.expiresIn = expiresIn;
	}

	public LoginResponse(String accessToken, String refreshToken, String tokenType, String expiresIn, String redirectUrl) {

		this.accessToken = accessToken;
		this.refreshToken = refreshToken;
		this.tokenType = tokenType;
		this.expiresIn = expiresIn;
		this.redirectUrl = redirectUrl;
	}

	public String getAccessToken() {
		return accessToken;
	}

	public String getToken() {
		return accessToken;
	}

	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}

	public String getRefreshToken() {
		return refreshToken;
	}

	public void setRefreshToken(String refreshToken) {
		this.refreshToken = refreshToken;
	}

	public String getTokenType() {
		return tokenType;
	}

	public void setTokenType(String tokenType) {
		this.tokenType = tokenType;
	}

	public String getExpiresIn() {
		return expiresIn;
	}

	public void setExpiresIn(String expiresIn) {
		this.expiresIn = expiresIn;
	}

	public String getRedirectUrl() {
		return redirectUrl;
	}

	public void setRedirectUrl(String redirectUrl) {
		this.redirectUrl = redirectUrl;
	}
}