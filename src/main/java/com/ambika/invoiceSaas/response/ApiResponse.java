package com.ambika.invoiceSaas.response;

public class ApiResponse<T> {

	private String status;

	private String success;

	private String message;

	private T data;

	private String timestamp;

	public ApiResponse() {

	}

	public ApiResponse(String status, String success, String message, T data, String timestamp) {

		this.status = status;
		this.success = success;
		this.message = message;
		this.data = data;
		this.timestamp = timestamp;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getSuccess() {
		return success;
	}

	public void setSuccess(String success) {
		this.success = success;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public T getData() {
		return data;
	}

	public void setData(T data) {
		this.data = data;
	}

	public String getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(String timestamp) {
		this.timestamp = timestamp;
	}

	@Override
	public String toString() {
		return "ApiResponse [status=" + status + ", success=" + success + ", message=" + message + ", data=" + data
				+ ", timestamp=" + timestamp + "]";
	}

}