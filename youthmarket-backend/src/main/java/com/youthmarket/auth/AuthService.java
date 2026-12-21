package com.youthmarket.auth;

import com.youthmarket.common.AppException;
import com.youthmarket.security.CustomUserDetails;
import com.youthmarket.security.JwtService;
import com.youthmarket.security.UserDetailsServiceImpl;
import com.youthmarket.user.Role;
import com.youthmarket.user.RoleRepository;
import com.youthmarket.user.User;
import com.youthmarket.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsServiceImpl userDetailsService;

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager,
            UserDetailsServiceImpl userDetailsService
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
    }

    @Transactional
    public AuthDtos.AuthResponse registerCustomer(AuthDtos.RegisterRequest request) {
        User user = createUserWithRole(
                request.fullName(),
                request.email(),
                request.phone(),
                request.password(),
                "CUSTOMER"
        );
        return buildAuthResponse(user, null);
    }

    @Transactional
    public User createUserWithRole(String fullName, String email, String phone, String password, String roleName) {
        if ("ADMIN".equalsIgnoreCase(roleName)) {
            throw new AppException("Public administrator registration is not allowed", HttpStatus.FORBIDDEN);
        }
        String normalizedEmail = email.toLowerCase().trim();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new AppException("An account with this email already exists", HttpStatus.CONFLICT);
        }
        if (phone != null && !phone.isBlank() && userRepository.existsByPhone(phone.trim())) {
            throw new AppException("An account with this phone number already exists", HttpStatus.CONFLICT);
        }

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new AppException("Role not found: " + roleName, HttpStatus.INTERNAL_SERVER_ERROR));

        User user = new User();
        user.setFullName(fullName.trim());
        user.setEmail(normalizedEmail);
        user.setPhone(phone != null && !phone.isBlank() ? phone.trim() : null);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRoles(Set.of(role));
        return userRepository.save(user);
    }

    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        String normalizedEmail = request.email().toLowerCase().trim();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
        );
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));

        if (!user.isActive()) {
            throw new AppException("Your account has been suspended. Contact support.", HttpStatus.FORBIDDEN);
        }

        return buildAuthResponse(user, null);
    }

    public AuthDtos.AuthResponse refreshToken(AuthDtos.RefreshTokenRequest request) {
        String email = jwtService.extractUsername(request.refreshToken());
        CustomUserDetails userDetails = (CustomUserDetails) userDetailsService.loadUserByUsername(email);
        if (!jwtService.isTokenValid(request.refreshToken(), userDetails)) {
            throw new AppException("Invalid or expired refresh token", HttpStatus.UNAUTHORIZED);
        }
        return buildAuthResponse(userDetails.getUser(), null);
    }

    public AuthDtos.AuthResponse buildAuthResponse(User user, String sellerApprovalStatus) {
        CustomUserDetails userDetails = new CustomUserDetails(user);
        String accessToken = jwtService.generateToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);
        List<String> roles = user.getRoles().stream().map(Role::getName).toList();

        AuthDtos.UserSummaryDto summary = new AuthDtos.UserSummaryDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getAvatarUrl(),
                roles,
                sellerApprovalStatus
        );
        return new AuthDtos.AuthResponse(accessToken, refreshToken, summary);
    }
}
