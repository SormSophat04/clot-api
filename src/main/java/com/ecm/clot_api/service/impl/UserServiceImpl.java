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
import com.ecm.clot_api.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final String DEFAULT_ROLE_NAME = "USER";
    private static final String ADMIN_ROLE_NAME = "ADMIN";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    public Optional<AuthUser> findUserByPhoneNumber(String phoneNumber) {
        return userRepository.findByPhone(phoneNumber).map(this::toAuthUser);
    }

    @Override
    public AuthResponse register(UserRequest userRequest) {
        if (userRepository.existsByPhone(userRequest.phoneNumber())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number already exists");
        }
        if (userRepository.existsByEmail(userRequest.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }

        Role defaultRole = resolveDefaultUserRole();
        User user = new User();
        user.setUsername(userRequest.username());
        user.setPhone(userRequest.phoneNumber());
        user.setEmail(userRequest.email());
        user.setPassword(passwordEncoder.encode(userRequest.password()));
        user.setEnabled(false);
        user.setAccountNonExpired(true);
        user.setAccountNonLocked(true);
        user.setCredentialsNonExpired(true);
        user.setRoles(Collections.singleton(defaultRole));

        User savedUser = userRepository.save(user);
        AuthUser authUser = toAuthUser(savedUser);

        String token = null;
        UserResponse userResponse = getCurrentUser(authUser.getUsername());
        return new AuthResponse(token, userResponse);
    }

    @Override
    public AuthResponse login(LoginRequest loginRequest) {
        User user = userRepository.findByPhone(loginRequest.phoneNumber())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid phone number or password"));

        if (!passwordEncoder.matches(loginRequest.password(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid phone number or password");
        }

        boolean isAdmin = user.getRoles() != null && user.getRoles().stream()
                .anyMatch(r -> "ADMIN".equalsIgnoreCase(r.getName()));

        if (Boolean.TRUE.equals(loginRequest.isDashboard())) {
            if (!isAdmin) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied: Users cannot access the admin dashboard");
            }
        } else {
            if (isAdmin) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied: Admins cannot access the application");
            }
        }

        if (!user.isEnabled()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account not verified. Please verify your email.");
        }

        AuthUser authUser = toAuthUser(user);
        String token = jwtService.generateToken(authUser.getUsername(), authUser.getAuthorities());
        UserResponse userResponse = getCurrentUser(authUser.getUsername());
        return new AuthResponse(token, userResponse);
    }

    @Override
    public UserResponse getCurrentUser(String username) {
        User user = userRepository.findByPhone(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        Set<String> roleNames = user.getRoles() != null
                ? user.getRoles().stream().map(Role::getName).collect(Collectors.toSet())
                : Set.of();

        return new UserResponse(
                user.getUserId(),
                user.getUsername(),
                user.getPhone(),
                user.getEmail(),
                roleNames
        );
    }

    private AuthUser toAuthUser(User user) {
        return AuthUser.builder()
                .username(user.getPhone())
                .password(user.getPassword())
                .authorities(grantedAuthorities(user.getRoles()))
                .accountNonExpired(user.isAccountNonExpired())
                .accountNonLocked(user.isAccountNonLocked())
                .credentialsNonExpired(user.isCredentialsNonExpired())
                .enabled(user.isEnabled())
                .build();
    }

    private Set<SimpleGrantedAuthority> grantedAuthorities(Set<Role> roles) {
        if (roles == null || roles.isEmpty()) {
            return com.ecm.clot_api.enums.Role.USER.grantedAuthorities();
        }

        Set<SimpleGrantedAuthority> roleAuthorities = roles.stream()
                .filter(role -> role.getName() != null && !role.getName().isBlank())
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName().toUpperCase()))
                .collect(Collectors.toSet());

        Set<SimpleGrantedAuthority> permissionAuthorities = roles.stream()
                .flatMap(this::permissionNamesForRole)
                .filter(name -> name != null && !name.isBlank())
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toSet());

        permissionAuthorities.addAll(roleAuthorities);
        return permissionAuthorities.isEmpty() ? com.ecm.clot_api.enums.Role.USER.grantedAuthorities() : permissionAuthorities;
    }

    private Stream<String> permissionNamesForRole(Role role) {
        if (role == null) {
            return Stream.of();
        }
        if (ADMIN_ROLE_NAME.equalsIgnoreCase(role.getName())) {
            return com.ecm.clot_api.enums.Role.ADMIN.grantedAuthorities().stream()
                    .map(SimpleGrantedAuthority::getAuthority);
        }
        if (DEFAULT_ROLE_NAME.equalsIgnoreCase(role.getName())) {
            return com.ecm.clot_api.enums.Role.USER.grantedAuthorities().stream()
                    .map(SimpleGrantedAuthority::getAuthority);
        }
        if (role.getPermissions() == null) {
            return Stream.of();
        }
        return role.getPermissions().stream()
                .map(Permission::getName);
    }

    private Role resolveDefaultUserRole() {
        Set<Permission> expectedPermissions = defaultUserPermissions();

        return roleRepository.findByNameIgnoreCase(DEFAULT_ROLE_NAME)
                .map(role -> alignRolePermissions(role, expectedPermissions))
                .orElseGet(() -> createDefaultUserRole(expectedPermissions));
    }

    private Role alignRolePermissions(Role role, Set<Permission> expectedPermissions) {
        Set<String> existingPermissionNames = normalizePermissionNames(role.getPermissions());
        Set<String> expectedPermissionNames = normalizePermissionNames(expectedPermissions);

        if (existingPermissionNames.equals(expectedPermissionNames)) {
            return role;
        }

        role.setPermissions(expectedPermissions);
        return roleRepository.save(role);
    }

    private Set<String> normalizePermissionNames(Set<Permission> permissions) {
        if (permissions == null) {
            return Set.of();
        }

        return permissions.stream()
                .map(Permission::getName)
                .filter(name -> name != null && !name.isBlank())
                .map(name -> name.trim().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
    }

    private Role createDefaultUserRole(Set<Permission> permissions) {
        Role role = new Role();
        role.setName(DEFAULT_ROLE_NAME);
        role.setPermissions(permissions);
        return roleRepository.save(role);
    }

    private Set<Permission> defaultUserPermissions() {
        return com.ecm.clot_api.enums.Role.USER.grantedAuthorities().stream()
                .map(SimpleGrantedAuthority::getAuthority)
                .map(this::findOrCreatePermissionByName)
                .collect(Collectors.toSet());
    }

    private Permission findOrCreatePermissionByName(String permissionName) {
        return permissionRepository.findByNameIgnoreCase(permissionName)
                .orElseGet(() -> {
                    Permission permission = new Permission();
                    permission.setName(permissionName);
                    return permissionRepository.save(permission);
                });
    }
}
