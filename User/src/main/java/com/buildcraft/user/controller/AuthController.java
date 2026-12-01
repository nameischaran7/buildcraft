package com.buildcraft.user.controller;

import com.buildcraft.user.dto.AuthResponse;
import com.buildcraft.user.dto.LoginRequest;
import com.buildcraft.user.dto.RefreshRequest;
import com.buildcraft.user.dto.RegisterRequest;
import com.buildcraft.user.entity.User;
import com.buildcraft.user.repository.UserRepository;
import com.buildcraft.user.security.RefreshTokenService;
import com.buildcraft.user.service.AuthService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;
    public AuthController(AuthService authService, RefreshTokenService refreshTokenService){
        this.authService=authService;
        this.refreshTokenService = refreshTokenService;
    }
@PostMapping("/register")
    public String userRegister(@RequestBody RegisterRequest registerRequest){

        authService.register(registerRequest);
        return "User registered successfully";
}
@PostMapping("/login")
    public AuthResponse userLogin(@RequestBody LoginRequest loginRequest){
        return  authService.login(loginRequest);
}
@PostMapping("/refresh")
    public AuthResponse refresh(@RequestBody RefreshRequest request){
        return refreshTokenService.refresh(request.getRefreshToken());
}
}
