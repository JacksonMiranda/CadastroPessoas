package com.attus.pessoas.infrastructure.web;

import com.attus.pessoas.config.JwtProperties;
import com.attus.pessoas.infrastructure.security.JwtService;
import com.attus.pessoas.infrastructure.web.dto.LoginRequest;
import com.attus.pessoas.infrastructure.web.dto.LoginResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;

    public AuthService(UserDetailsService userDetailsService, PasswordEncoder passwordEncoder, JwtService jwtService,
            JwtProperties jwtProperties) {
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
    }

    public LoginResponse login(LoginRequest request) {
        log.info("[AuthService] Login requested username={}", request.username());
        try {
            UserDetails userDetails = userDetailsService.loadUserByUsername(request.username());
            if (!passwordEncoder.matches(request.password(), userDetails.getPassword())) {
                throw new BadCredentialsException("Credenciais invalidas");
            }
            log.info("[AuthService] Login succeeded username={}", request.username());
            return new LoginResponse(jwtService.generateToken(userDetails), jwtProperties.getJwtExpirationMinutes());
        } catch (RuntimeException exception) {
            log.warn("[AuthService] Login failed username={}", request.username());
            throw new BadCredentialsException("Credenciais invalidas");
        }
    }
}
