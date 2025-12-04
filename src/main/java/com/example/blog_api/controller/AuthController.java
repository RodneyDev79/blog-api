package com.example.blog_api.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.blog_api.dto.LoginDTO;
import com.example.blog_api.dto.RegisterDTO;
import com.example.blog_api.security.JwtTokenProvider;
import com.example.blog_api.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	
	private final AuthService authService;
	private final AuthenticationManager authenticationManager;
	private final JwtTokenProvider tokenProvider;
	
	//	Inject the service (for business logic) and the manager (for login)
	public AuthController(AuthService authService, 
			AuthenticationManager authenticationManager,
			JwtTokenProvider tokenProvider) {;
		this.authService = authService;
		this.authenticationManager = authenticationManager;
		this.tokenProvider = tokenProvider;
	}
	
	// --- 1. Signup Endpoint ---
    // POST: http://localhost:8080/api/auth/signup
	@PostMapping("/signup")
	public ResponseEntity<String> registerUser(@RequestBody RegisterDTO registerDto) {
		try {
			authService.registerUser(registerDto);
			return new ResponseEntity<>("User registered successfully!", HttpStatus.CREATED);
		} catch (RuntimeException e) {
			return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}
	
	@PostMapping("/login")
	public ResponseEntity<String> authenticateUser(@RequestBody LoginDTO loginDto) {
		
		Authentication authentication = authenticationManager.authenticate(
	            new UsernamePasswordAuthenticationToken(
	                loginDto.getUsername(),
	                loginDto.getPassword()
	            )
	        );
		
		SecurityContextHolder.getContext().setAuthentication(authentication);
		
		String token = tokenProvider.generateToken(authentication);
		
		return new ResponseEntity<>(token, HttpStatus.OK);
	}
	

}
