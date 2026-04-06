package org.zorvyn.finance.mapper;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;
import org.zorvyn.finance.dto.response.UserResponse;
import org.zorvyn.finance.entity.User;

@Component
public class UserMapper {

	public UserResponse toResponse(User user) {
		return UserResponse.builder()
				.id(user.getId())
				.fullName(user.getFullName())
				.email(user.getEmail())
				.role(user.getRole())
				.active(user.isActive())
				.createdAt(user.getCreatedAt())
				.build();
	}
	
	public List<UserResponse> toResponseList(List<User> users) {
		return users.stream()
				.map(this::toResponse)
				.collect(Collectors.toList());
	}
}
