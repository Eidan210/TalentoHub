package com.talentohub.auth.service;

import com.talentohub.auth.dto.RegisterRequest;
import com.talentohub.auth.exception.EmailAlreadyExistsException;
import com.talentohub.auth.repository.RoleRepository;
import com.talentohub.auth.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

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
    public void RegistersThrowsWhenEmailExists(){
        RegisterRequest registerRequest = new RegisterRequest("eidancuadros21@gmail.com", "12345pro");
        when(userRepository.existsByEmail(registerRequest.email())).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class, () -> authService.register(registerRequest));

        verify(userRepository,never()).save(any());

    }
}
