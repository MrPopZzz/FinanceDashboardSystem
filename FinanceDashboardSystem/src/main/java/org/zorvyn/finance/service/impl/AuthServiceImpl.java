package org.zorvyn.finance.service.impl;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.zorvyn.finance.dto.request.LoginRequest;
import org.zorvyn.finance.dto.request.RegisterRequest;
import org.zorvyn.finance.dto.response.AuthResponse;
import org.zorvyn.finance.dto.response.UserResponse;
import org.zorvyn.finance.entity.User;
import org.zorvyn.finance.exception.DuplicateEmailException;
import org.zorvyn.finance.mapper.UserMapper;
import org.zorvyn.finance.repository.UserRepository;
import org.zorvyn.finance.security.JwtUtil;
import org.zorvyn.finance.service.AuthService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService  {
	
	private final AuthenticationManager authenticationManager;
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtUtil jwtUtil;
	private final UserMapper userMapper;
	
	@Override
	public AuthResponse login(LoginRequest request) {
		authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()
				)
		);
		
		User user = userRepository.findByEmail(request.getEmail())
				.orElseThrow();
		
		String token = jwtUtil.generateToken(user);
		
		return new AuthResponse(token, user.getEmail(), user.getRole().name(), user.getFullName());
	}

	@Override
	public UserResponse register(RegisterRequest request) {
		if(userRepository.existsByEmail(request.getEmail())) {
			throw new DuplicateEmailException("Email already registered: " + request.getEmail());
		}
		
		User user = User.builder()
				.fullName(request.getFullName())
				.email(request.getEmail())
				.password(passwordEncoder.encode(request.getPassword()))
				.role(request.getRole())
				.active(true)
				.build();
		
		User savedUser = userRepository.save(user);
		
		return userMapper.toResponse(savedUser);
	}

}
