package com.shubham.splitIt.service.security.impl;

import com.shubham.splitIt.request.SignUpRequest;
import com.shubham.splitIt.request.SigninRequest;
import com.shubham.splitIt.response.JwtAuthenticationResponse;
import com.shubham.splitIt.model.user.User;
import com.shubham.splitIt.repository.UserRepository;
import com.shubham.splitIt.service.security.AuthenticationService;
import com.shubham.splitIt.service.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    @Override
    public JwtAuthenticationResponse signup(SignUpRequest request) {
        User user = User.builder().name(request.getFirstName())
                .emailId(request.getEmail()).password(passwordEncoder.encode(request.getPassword()))
                .mobileNumber(request.getMobileNumber()).build();
        userRepository.save(user);
        String jwt = jwtService.generateToken(user);
        return JwtAuthenticationResponse.builder().token(jwt).build();
    }

    @Override
    public JwtAuthenticationResponse signin(SigninRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        User user = userRepository.findByEmailId(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password."));
        String jwt = jwtService.generateToken(user);
        return JwtAuthenticationResponse.builder().token(jwt).build();
    }
}
