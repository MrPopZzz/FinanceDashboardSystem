package org.zorvyn.finance.service;

import org.zorvyn.finance.dto.request.LoginRequest;
import org.zorvyn.finance.dto.request.RegisterRequest;
import org.zorvyn.finance.dto.response.AuthResponse;
import org.zorvyn.finance.dto.response.UserResponse;

public interface AuthService {

	AuthResponse login(LoginRequest request);
	
	UserResponse register(RegisterRequest request);
}
