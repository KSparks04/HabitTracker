package com.project.service;

import com.project.dto.JwtResponse;
import com.project.dto.LoginRequest;
import com.project.dto.RegisterRequest;
import com.project.dto.UserResponse;
import com.project.model.User;
import com.project.repository.UserRepository;
import com.project.security.CustomUserDetails;
import com.project.security.JwtTokenProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


import java.util.Optional;

@Service
@Slf4j
public class AuthService {


    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private AuthenticationManager authenticationManager;
    private JwtTokenProvider tokenProvider;
    public AuthService (UserRepository userRepository, PasswordEncoder passwordEncoder,AuthenticationManager authenticationManager, JwtTokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenProvider =  tokenProvider;


    }
    public JwtResponse registerUser(RegisterRequest registerRequest) {
        if (userRepository.existsByEmail(registerRequest.getEmail())) {

            JwtResponse resp = new JwtResponse(null,null);
            resp.setError("INVALID CREDENTIALS");
            return resp;
        }
        String encodedPassword = passwordEncoder.encode(registerRequest.getPassword());
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setEmail(registerRequest.getEmail());
        user.setPassword(encodedPassword);
        userRepository.save(user);
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(registerRequest.getEmail(), registerRequest.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt =  tokenProvider.generateToken(authentication);
        UserResponse userResponse = new UserResponse(registerRequest.getUsername(), registerRequest.getEmail());
        log.debug("Registered: ",jwt);
        JwtResponse resp =  new JwtResponse(jwt,userResponse);
        resp.setError("VALID CREDENTIALS");
        return resp;


    }
    public JwtResponse authenticateUser(LoginRequest loginRequest){
        System.out.println(loginRequest);
        if (!userRepository.existsByEmail(loginRequest.getEmail())) {
            JwtResponse resp = new JwtResponse(null,null);
            resp.setError("INVALID CREDENTIALS");
            return resp;
        }
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),
                            loginRequest.getPassword()
                    )
            );

            log.debug("Authenticated user with email: {}", loginRequest.getEmail());
            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = tokenProvider.generateToken(authentication);
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();


            String actualUsername = userDetails.getUser().getUsername();


            UserResponse userResponse = new UserResponse(actualUsername, loginRequest.getEmail());
            JwtResponse resp =  new JwtResponse(jwt,userResponse);
            resp.setError("VALID CREDENTIALS");
            return resp;

        } catch (Exception e) {
            System.err.println("AUTHENTICATION FAILED: " + e.getMessage());
            e.printStackTrace(); // This will print the full stack trace to your console
//            throw new RuntimeException("Invalid email or password");
            JwtResponse resp = new JwtResponse(null,null);
            resp.setError("INVALID CREDENTIALS");
            return resp;
        }
    }
}
