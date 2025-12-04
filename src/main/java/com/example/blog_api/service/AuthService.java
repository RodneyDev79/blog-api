package com.example.blog_api.service;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.blog_api.dto.RegisterDTO;
import com.example.blog_api.model.Role;
import com.example.blog_api.model.User;
import com.example.blog_api.repository.RoleRepository;
import com.example.blog_api.repository.UserRepository;

@Service
public class AuthService {
	
	private final UserRepository userRepository;
	private final RoleRepository roleRepository;
	private final PasswordEncoder passwordEncoder;
	
	public AuthService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.roleRepository = roleRepository;
		this.passwordEncoder = passwordEncoder;
	}
	
	public User registerUser(RegisterDTO registerDto) {
//		Check if username and email exist.
		if (userRepository.existsByUsername(registerDto.getUsername())) {
			throw new RuntimeException("Username already taken.");
		}
		if (userRepository.existsByEmail(registerDto.getEmail())) {
			throw new RuntimeException("Email already in use.");
		}
		
//		2. Data Preparation: Create User and Hash Password
		User user = new User();
		user.setUsername(registerDto.getUsername());
		user.setEmail(registerDto.getEmail());
		
		// CRITICAL: Hash the plain text password before saving!
		user.setPassword(passwordEncoder.encode(registerDto.getPassword()));
		
		// 3. Role Assignment
		Set<Role> roles = new HashSet<>();
		
		// --- Role Retrieval and Assignment Logic ---
		
		// We use the count() method to assign the ADMIN role only to the first user.
		if (userRepository.count() == 0) {
			Optional<Role> adminRoleOpt = roleRepository.findByName("ROLE_ADMIN");
			
			if (adminRoleOpt.isPresent()) {
				roles.add(adminRoleOpt.get());
			}else {
				throw new RuntimeException("Error: ROLE_USER not found. Check data.sql");
			}
		} else {
			// All subsequent users get the default USER role
			Optional<Role> userRoleOpt = roleRepository.findByName("ROLE_USER");
			
			if (userRoleOpt.isPresent()) {
				roles.add(userRoleOpt.get());
			}else {
				throw new RuntimeException("Error: ROLE_USER not found. Check data.sql.");
			}
			
		}
		
		user.setRoles(roles);
		
		// 4. Persistence
		return userRepository.save(user);
		
		
		
		
	}
}
