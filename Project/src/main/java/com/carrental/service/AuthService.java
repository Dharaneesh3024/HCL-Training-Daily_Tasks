
package com.carrental.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.carrental.model.User;
import com.carrental.repository.UserRepository;
import com.carrental.security.JwtService;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService=jwtService;
        
    }

    public User register(User user) {

        if (userRepository.existsByEmail(user.getEmail())) {
            log.warn("Registration rejected: email already registered");
            throw new IllegalArgumentException("Email is already registered");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        if (user.getRole() == null || user.getRole().isBlank()) {
            user.setRole("CUSTOMER");
        }

        User saved = userRepository.save(user);
        log.info("User registered: userId={} role={}", saved.getId(), saved.getRole());
        return saved;
    }
    
    public String login(String email,String password) {
    	User user = userRepository.findByEmail(email).orElseThrow(() -> {
            log.warn("Login failed: invalid credentials");
            return new IllegalArgumentException("Invalid email or password");
        });
    	if(!passwordEncoder.matches(password, user.getPassword())) {
            log.warn("Login failed: invalid credentials for userId={}", user.getId());
    		throw new IllegalArgumentException("Invalid email or password");
    	}
        log.info("User logged in: userId={} role={}", user.getId(), user.getRole());
    	return jwtService.generateToken(user.getEmail());
    }
    
}
