package com.ambika.invoiceSaas.service;

import com.ambika.invoiceSaas.request.LoginRequest;
import com.ambika.invoiceSaas.response.ApiResponse;

public interface AuthService {

    ApiResponse login(LoginRequest loginRequest);

}