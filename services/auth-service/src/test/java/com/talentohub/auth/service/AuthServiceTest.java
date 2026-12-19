package com.talentohub.auth.service;

import com.talentohub.auth.dto.RegisterRequest;
import com.talentohub.auth.dto.UserResponse;
import com.talentohub.auth.entity.Role;
import com.talentohub.auth.entity.User;
import com.talentohub.auth.exception.EmailAlreadyExistsException;
import com.talentohub.auth.repository.RoleRepository;
import com.talentohub.auth.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private AuthService authService;

    @Test
    public void registersThrowsWhenEmailExists(){
        RegisterRequest registerRequest = new RegisterRequest("misterPepe@gmail.com", "12345pro");
        when(userRepository.existsByEmail(registerRequest.email())).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class, () -> authService.register(registerRequest));

        verify(userRepository,never()).save(any());

    }

    @Test
    public void registerSavesUserWhenEmailsNew(){
        RegisterRequest registerRequest = new RegisterRequest("eidancuadros21@gmail.com", "12345pro");
        when(userRepository.existsByEmail(registerRequest.email())).thenReturn(false);

        Role role = new Role();

        role.setName("ROLE_EMPLOYEE");

        when(roleRepository.findByName("ROLE_EMPLOYEE")).thenReturn(Optional.of(role));

        when(passwordEncoder.encode(registerRequest.password())).thenReturn("HashedPassword");

        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = authService.register(registerRequest);

        assertEquals(registerRequest.email(), response.email());
        assertEquals(Set.of("ROLE_EMPLOYEE"), response.roles());
    }
}
