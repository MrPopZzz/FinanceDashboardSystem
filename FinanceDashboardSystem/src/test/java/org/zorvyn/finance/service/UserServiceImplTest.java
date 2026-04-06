package org.zorvyn.finance.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.zorvyn.finance.domain.Role;
import org.zorvyn.finance.dto.request.UpdateUserStatusRequest;
import org.zorvyn.finance.dto.response.UserResponse;
import org.zorvyn.finance.entity.User;
import org.zorvyn.finance.exception.ResourceNotFoundException;
import org.zorvyn.finance.mapper.UserMapper;
import org.zorvyn.finance.repository.UserRepository;
import org.zorvyn.finance.service.impl.UserServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock 
    private UserRepository userRepository;
    
    @Mock 
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    private User mockUser;
    private UserResponse mockUserResponse;

    @BeforeEach
    void setUp() {
        mockUser = User.builder()
                .id(1L)
                .fullName("Sayan C")
                .email("sayan@gmail.com")
                .role(Role.ADMIN)
                .active(true)
                .build();

        mockUserResponse = UserResponse.builder()
                .id(1L)
                .fullName("Sayan C")
                .email("sayan@gmail.com")
                .role(Role.ADMIN)
                .active(true)
                .build();
    }

    @Test
    void getAllUsersReturnsListOfUserResponses() {
        when(userRepository.findAll()).thenReturn(List.of(mockUser));
        when(userMapper.toResponseList(List.of(mockUser)))
                .thenReturn(List.of(mockUserResponse));

        List<UserResponse> result = userService.getAllUsers();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getEmail()).isEqualTo("sayan@gmail.com");
    }

    @Test
    void getUserByIdWithValidIdReturnsUserResponse() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(userMapper.toResponse(mockUser)).thenReturn(mockUserResponse);

        UserResponse result = userService.getUserById(1L);

        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void getUserByIdWithInvalidIdThrowsResourceNotFoundException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void updateUserStatusDeactivatesUser() {
        UpdateUserStatusRequest request = new UpdateUserStatusRequest();
        request.setActive(false);

        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(userRepository.save(mockUser)).thenReturn(mockUser);
        when(userMapper.toResponse(mockUser)).thenReturn(mockUserResponse);

        userService.updateUserStatus(1L, request);

        assertThat(mockUser.isActive()).isFalse();
        verify(userRepository, times(1)).save(mockUser);
    }

    @Test
    void deleteUserWithValidIdDeletesUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));

        userService.deleteUser(1L);

        verify(userRepository, times(1)).delete(mockUser);
    }

    @Test
    void deleteUserWithInvalidIdThrowsResourceNotFoundException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.deleteUser(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(userRepository, never()).delete(any());
    }
}
