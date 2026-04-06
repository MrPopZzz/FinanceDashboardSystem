package org.zorvyn.finance.dto.response;

import java.time.LocalDateTime;

import org.zorvyn.finance.domain.Role;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserResponse {

	private Long id;
	private String fullName;
	private String email;
	private Role role;
	private boolean active;
	private LocalDateTime createdAt;
}
