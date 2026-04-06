package org.zorvyn.finance.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.zorvyn.finance.dto.request.UpdateUserStatusRequest;
import org.zorvyn.finance.dto.response.UserResponse;
import org.zorvyn.finance.entity.User;
import org.zorvyn.finance.exception.ResourceNotFoundException;
import org.zorvyn.finance.mapper.UserMapper;
import org.zorvyn.finance.repository.UserRepository;
import org.zorvyn.finance.service.UserService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
	
	private final UserRepository userRepository;
	private final UserMapper userMapper;
	
	@Override
	public List<UserResponse> getAllUsers() {
		return userMapper.toResponseList(userRepository.findAll());
	}

	@Override
	public UserResponse getUserById(Long id) {
		User user = findUserById(id);
		return userMapper.toResponse(user);
	}

	@Override
	public UserResponse updateUserStatus(Long id, UpdateUserStatusRequest request) {
		User user = findUserById(id);
		user.setActive(request.getActive());
		
		User savedUser = userRepository.save(user);
		return userMapper.toResponse(savedUser);
	}

	@Override
	public void deleteUser(Long id) {
		User user = findUserById(id);
		userRepository.delete(user);
	}
	
	// Helper method
	private User findUserById(Long id) {
		return userRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
	}
}
