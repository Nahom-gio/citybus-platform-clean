package com.citybus.service;

import com.citybus.dto.AuthRequest;
import com.citybus.dto.AuthResponse;
import com.citybus.dto.UserProfileDto;
import com.citybus.entity.User;
import com.citybus.security.JwtService;
import com.citybus.repository.UserRepository;
import com.citybus.utils.PasswordValidator;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;

    public AuthService(AuthenticationManager authenticationManager, JwtService jwtService, UserRepository userRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    public AuthResponse login(AuthRequest request) {
        try {
            PasswordValidator.validate(request.getPassword());
        } catch (IllegalArgumentException ex) {
            throw new BadCredentialsException("Bad credentials", ex);
        }
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        User user = userRepository.findByUsername(request.getUsername()).orElseThrow();
        Set<String> roles = user.getRoles().stream().map(role -> role.getCode().name()).collect(Collectors.toSet());
        String token = jwtService.generateToken(user.getUsername(), Map.of("roles", roles));
        return new AuthResponse(token);
    }

    public UserProfileDto me(String username) {
        User user = userRepository.findByUsername(username).orElseThrow();
        Set<String> roles = user.getRoles().stream().map(role -> role.getCode().name()).collect(Collectors.toSet());
        return new UserProfileDto(user.getId(), user.getUsername(), user.getDisplayName(), roles);
    }
}
