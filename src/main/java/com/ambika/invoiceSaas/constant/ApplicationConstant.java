package com.ambika.invoiceSaas.constant;

public final class ApplicationConstant {

    private ApplicationConstant() {
    }

    // Success Flag
    public static final String SUCCESS = "true";
    public static final String FAILURE = "false";

    // HTTP Status
    public static final String STATUS_OK = "200";
    public static final String STATUS_CREATED = "201";
    public static final String STATUS_BAD_REQUEST = "400";
    public static final String STATUS_UNAUTHORIZED = "401";
    public static final String STATUS_FORBIDDEN = "403";
    public static final String STATUS_NOT_FOUND = "404";
    public static final String STATUS_INTERNAL_SERVER_ERROR = "500";

    // Date Format
    public static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

}