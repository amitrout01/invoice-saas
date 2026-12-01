package com.ambika.invoiceSaas.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.ambika.invoiceSaas.constant.ApplicationConstant;
import com.ambika.invoiceSaas.response.ApiResponse;

public final class ResponseUtil {

	private static final DateTimeFormatter FORMATTER = DateTimeFormatter
			.ofPattern(ApplicationConstant.DATE_TIME_PATTERN);

	private ResponseUtil() {

	}

	public static <T> ApiResponse<T> success(String message, T data) {
		return buildResponse(ApplicationConstant.STATUS_OK, ApplicationConstant.SUCCESS, message, data);
	}

	public static <T> ApiResponse<T> created(String message, T data) {
		return buildResponse(ApplicationConstant.STATUS_CREATED, ApplicationConstant.SUCCESS, message, data);
	}

	public static <T> ApiResponse<T> badRequest(String message) {
		return buildResponse(ApplicationConstant.STATUS_BAD_REQUEST, ApplicationConstant.FAILURE, message, null);
	}

	public static <T> ApiResponse<T> unauthorized(String message) {
		return buildResponse(ApplicationConstant.STATUS_UNAUTHORIZED, ApplicationConstant.FAILURE, message, null);
	}

	public static <T> ApiResponse<T> forbidden(String message) {
		return buildResponse(ApplicationConstant.STATUS_FORBIDDEN, ApplicationConstant.FAILURE, message, null);
	}

	public static <T> ApiResponse<T> notFound(String message) {
		return buildResponse(ApplicationConstant.STATUS_NOT_FOUND, ApplicationConstant.FAILURE, message, null);
	}

	public static <T> ApiResponse<T> conflict(String message) {
		return buildResponse("409", ApplicationConstant.FAILURE, message, null);
	}

	public static <T> ApiResponse<T> serverError(String message) {
		return buildResponse(ApplicationConstant.STATUS_INTERNAL_SERVER_ERROR, ApplicationConstant.FAILURE, message,
				null);
	}

	private static <T> ApiResponse<T> buildResponse(String status, String success, String message, T data) {

		ApiResponse<T> response = new ApiResponse<>();

		response.setStatus(status);
		response.setSuccess(success);
		response.setMessage(message);
		response.setData(data);
		response.setTimestamp(LocalDateTime.now().format(FORMATTER));

		return response;
	}

}