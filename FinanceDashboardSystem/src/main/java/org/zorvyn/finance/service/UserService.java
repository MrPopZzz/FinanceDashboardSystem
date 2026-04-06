package org.zorvyn.finance.service;

import java.util.List;

import org.zorvyn.finance.dto.request.UpdateUserStatusRequest;
import org.zorvyn.finance.dto.response.UserResponse;

public interface UserService {

	List<UserResponse> getAllUsers();
	
	UserResponse getUserById(Long id);
	
	UserResponse updateUserStatus(Long id, UpdateUserStatusRequest request);
	
	void deleteUser(Long id);
}
