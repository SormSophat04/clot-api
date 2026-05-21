package com.ecm.clot_api.service.impl;

import com.ecm.clot_api.dto.AuthResponse;
import com.ecm.clot_api.dto.LoginRequest;
import com.ecm.clot_api.dto.UserRequest;
import com.ecm.clot_api.dto.UserResponse;
import com.ecm.clot_api.entity.Permission;
import com.ecm.clot_api.entity.Role;
import com.ecm.clot_api.entity.User;
import com.ecm.clot_api.jwt.JwtService;
import com.ecm.clot_api.repository.PermissionRepository;
import com.ecm.clot_api.repository.RoleRepository;
import com.ecm.clot_api.repository.UserRepository;
import com.ecm.clot_api.security.AuthUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PermissionRepository permissionRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void registerShouldThrowConflictWhenPhoneAlreadyExists() {
        UserRequest request = new UserRequest("testuser", "1234567890", "test@example.com", "password123");
        when(userRepository.existsByPhone("1234567890")).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.register(request)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals("Phone number already exists", exception.getReason());
    }

    @Test
    void registerShouldThrowConflictWhenEmailAlreadyExists() {
        UserRequest request = new UserRequest("testuser", "1234567890", "test@example.com", "password123");
        when(userRepository.existsByPhone("1234567890")).thenReturn(false);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.register(request)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals("Email already exists", exception.getReason());
    }

    @Test
    void registerShouldSaveUserAndReturnResponse() {
        UserRequest request = new UserRequest("testuser", "1234567890", "test@example.com", "password123");

        Role defaultRole = new Role();
        defaultRole.setName("USER");

        Permission permission = new Permission();
        permission.setName("ROLE_USER");

        User savedUser = new User();
        savedUser.setUserId(1L);
        savedUser.setUsername("testuser");
        savedUser.setPhone("1234567890");
        savedUser.setEmail("test@example.com");
        savedUser.setPassword("encodedPassword");
        savedUser.setEnabled(false);
        savedUser.setAccountNonExpired(true);
        savedUser.setAccountNonLocked(true);
        savedUser.setCredentialsNonExpired(true);
        savedUser.setRoles(Set.of(defaultRole));

        lenient().when(userRepository.existsByPhone("1234567890")).thenReturn(false);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(roleRepository.findByNameIgnoreCase("USER")).thenReturn(Optional.of(defaultRole));
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        lenient().when(userRepository.findByPhone("1234567890")).thenReturn(Optional.of(savedUser));
        lenient().when(roleRepository.save(any(Role.class))).thenReturn(defaultRole);
        lenient().when(permissionRepository.findByNameIgnoreCase(anyString())).thenReturn(Optional.of(permission));
        lenient().when(permissionRepository.save(any(Permission.class))).thenReturn(permission);

        AuthResponse response = userService.register(request);

        assertNotNull(response);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void loginShouldThrowUnauthorizedWhenUserNotFound() {
        LoginRequest request = new LoginRequest("1234567890", "password123", false);
        when(userRepository.findByPhone("1234567890")).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.login(request)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
    }

    @Test
    void loginShouldThrowUnauthorizedWhenPasswordInvalid() {
        LoginRequest request = new LoginRequest("1234567890", "wrongPassword", false);

        User user = new User();
        user.setPhone("1234567890");
        user.setPassword("encodedPassword");
        user.setEnabled(true);
        user.setRoles(Collections.emptySet());

        when(userRepository.findByPhone("1234567890")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongPassword", "encodedPassword")).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.login(request)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
    }

    @Test
    void loginShouldThrowForbiddenWhenAdminAccessingApp() {
        LoginRequest request = new LoginRequest("1234567890", "password123", false);

        Role adminRole = new Role();
        adminRole.setName("ADMIN");

        User user = new User();
        user.setPhone("1234567890");
        user.setPassword("encodedPassword");
        user.setEnabled(true);
        user.setRoles(Set.of(adminRole));

        when(userRepository.findByPhone("1234567890")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "encodedPassword")).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.login(request)
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void loginShouldThrowForbiddenWhenUserNotVerified() {
        LoginRequest request = new LoginRequest("1234567890", "password123", false);

        User user = new User();
        user.setPhone("1234567890");
        user.setPassword("encodedPassword");
        user.setEnabled(false);
        user.setRoles(Collections.emptySet());

        when(userRepository.findByPhone("1234567890")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "encodedPassword")).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.login(request)
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void loginShouldReturnTokenAndUserResponse() {
        LoginRequest request = new LoginRequest("1234567890", "password123", false);

        Role userRole = new Role();
        userRole.setName("USER");

        User user = new User();
        user.setUserId(1L);
        user.setPhone("1234567890");
        user.setPassword("encodedPassword");
        user.setEnabled(true);
        user.setAccountNonExpired(true);
        user.setAccountNonLocked(true);
        user.setCredentialsNonExpired(true);
        user.setRoles(Set.of(userRole));

        when(userRepository.findByPhone("1234567890")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "encodedPassword")).thenReturn(true);
        when(jwtService.generateToken(anyString(), any())).thenReturn("jwtToken");
        when(userRepository.findByPhone("1234567890")).thenReturn(Optional.of(user));

        AuthResponse response = userService.login(request);

        assertNotNull(response);
        assertEquals("jwtToken", response.token());
    }

    @Test
    void getCurrentUserShouldThrowNotFoundWhenUserNotExists() {
        when(userRepository.findByPhone("1234567890")).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.getCurrentUser("1234567890")
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("User not found", exception.getReason());
    }

    @Test
    void findUserByPhoneNumberShouldReturnAuthUser() {
        Role userRole = new Role();
        userRole.setName("USER");

        User user = new User();
        user.setPhone("1234567890");
        user.setPassword("password");
        user.setEnabled(true);
        user.setAccountNonExpired(true);
        user.setAccountNonLocked(true);
        user.setCredentialsNonExpired(true);
        user.setRoles(Set.of(userRole));

        when(userRepository.findByPhone("1234567890")).thenReturn(Optional.of(user));

        Optional<AuthUser> authUser = userService.findUserByPhoneNumber("1234567890");

        assertNotNull(authUser);
        assertEquals("1234567890", authUser.get().getUsername());
    }
}
