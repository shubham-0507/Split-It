package com.shubham.splitIt.service.security;

import com.shubham.splitIt.request.SignUpRequest;
import com.shubham.splitIt.request.SigninRequest;
import com.shubham.splitIt.response.JwtAuthenticationResponse;

public interface AuthenticationService {
    JwtAuthenticationResponse signup(SignUpRequest request);

    JwtAuthenticationResponse signin(SigninRequest request);
}