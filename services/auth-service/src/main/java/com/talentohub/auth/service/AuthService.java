package com.talentohub.auth.service;

import com.talentohub.auth.dto.RegisterRequest;
import com.talentohub.auth.dto.UserResponse;
import com.talentohub.auth.entity.Role;
import com.talentohub.auth.entity.User;
import com.talentohub.auth.exception.EmailAlreadyExistsException;
import com.talentohub.auth.repository.RoleRepository;
import com.talentohub.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponse register(RegisterRequest request){
        if(userRepository.existsByEmail(request.email())){
            throw new EmailAlreadyExistsException("The email is already registered: "+ request.email());
        }

        User user = new User();

        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));

        Role role = roleRepository.findByName("ROLE_EMPLOYEE")
                .orElseThrow(()-> new IllegalStateException("Default role not found"));

        user.getRoles().add(role);

        User savedUser = userRepository.save(user);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getRoles().stream()
                        .map(Role::getName)
                        .collect(Collectors.toSet()),
                savedUser.getCreatedAt()
        );
    }
}
