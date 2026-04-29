package com.foodapp.backend.service;

import com.foodapp.backend.dtos.AuthResponse;
import com.foodapp.backend.dtos.LoginRequest;
import com.foodapp.backend.dtos.SignupRequest;
import com.foodapp.backend.entity.Otp;
import com.foodapp.backend.entity.OtpType;
import com.foodapp.backend.entity.Role;
import com.foodapp.backend.entity.User;
import com.foodapp.backend.exception.BadRequestException;
import com.foodapp.backend.exception.ResourceNotFoundException;
import com.foodapp.backend.exception.UnauthorizedException;
import com.foodapp.backend.repository.OtpRepository;
import com.foodapp.backend.repository.UserRepository;
import com.foodapp.backend.security.CustomUserPrincipal;
import com.foodapp.backend.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final EmailService emailService;
    private final OtpRepository otpRepository;

    // --------------------------------------------------
    // SIGNUP (CUSTOMER ONLY)
    // --------------------------------------------------
    public String signup(SignupRequest request) {

        String email = normalizeEmail(request.getEmail());

        if (userRepository.existsByEmail(email)) {
            throw new BadRequestException("Email already exists");
        }

        if (!request.getPassword()
                .equals(request.getConfirmPassword())) {
            throw new BadRequestException(
                    "Passwords do not match"
            );
        }

        User user = User.builder()
                .username(request.getUsername().trim())
                .email(email)
                .password(
                        passwordEncoder.encode(
                                request.getPassword()
                        )
                )
                .role(Role.CUSTOMER)
                .isActive(true)
                .build();

        userRepository.save(user);

        return "User registered successfully";
    }

    // --------------------------------------------------
    // LOGIN
    // --------------------------------------------------
    public AuthResponse login(LoginRequest request) {

        String email = normalizeEmail(request.getEmail());

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                email,
                                request.getPassword()
                        )
                );

        CustomUserPrincipal principal =
                (CustomUserPrincipal)
                        authentication.getPrincipal();

        User user = userRepository.findById(
                        principal.getUserId()
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        ));

        if (!user.isActive()) {
            throw new UnauthorizedException(
                    "Account is disabled"
            );
        }

        String token = jwtUtil.generateToken(user);

        return buildAuthResponse(user, token);
    }

    // --------------------------------------------------
    // SEND LOGIN OTP
    // --------------------------------------------------
    public String sendLoginOtp(String rawEmail) {

        String email = normalizeEmail(rawEmail);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        ));

        if (!user.isActive()) {
            throw new UnauthorizedException(
                    "Account is disabled"
            );
        }

        String otp = emailService.generateOtp();

        Otp otpEntity = Otp.builder()
                .email(email)
                .otp(otp)
                .type(OtpType.LOGIN)
                .used(false)
                .expiryTime(
                        LocalDateTime.now().plusMinutes(5)
                )
                .build();

        otpRepository.save(otpEntity);

        emailService.sendOtp(email, otp);

        return "OTP sent to your email";
    }

    // --------------------------------------------------
    // VERIFY LOGIN OTP
    // --------------------------------------------------
    public AuthResponse verifyLoginOtp(
            String rawEmail,
            String otp
    ) {
        String email = normalizeEmail(rawEmail);

        Otp otpEntity = otpRepository
                .findTopByEmailAndTypeOrderByExpiryTimeDesc(
                        email,
                        OtpType.LOGIN
                )
                .orElseThrow(() ->
                        new UnauthorizedException(
                                "OTP not found"
                        ));

        validateOtp(otpEntity, otp);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        ));

        if (!user.isActive()) {
            throw new UnauthorizedException(
                    "Account is disabled"
            );
        }

        otpEntity.setUsed(true);
        otpRepository.save(otpEntity);

        String token = jwtUtil.generateToken(user);

        return buildAuthResponse(user, token);
    }

    // --------------------------------------------------
    // FORGOT PASSWORD OTP
    // --------------------------------------------------
    public String sendForgotPasswordOtp(
            String rawEmail
    ) {
        String email = normalizeEmail(rawEmail);

        userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        ));

        String otp = emailService.generateOtp();

        Otp otpEntity = Otp.builder()
                .email(email)
                .otp(otp)
                .type(OtpType.RESET_PASSWORD)
                .used(false)
                .expiryTime(
                        LocalDateTime.now().plusMinutes(5)
                )
                .build();

        otpRepository.save(otpEntity);

        emailService.sendOtp(email, otp);

        return "OTP sent to email";
    }

    // --------------------------------------------------
    // RESET PASSWORD
    // --------------------------------------------------
    public String resetPassword(
            String rawEmail,
            String otp,
            String newPassword
    ) {
        String email = normalizeEmail(rawEmail);

        Otp otpEntity = otpRepository
                .findTopByEmailAndTypeOrderByExpiryTimeDesc(
                        email,
                        OtpType.RESET_PASSWORD
                )
                .orElseThrow(() ->
                        new UnauthorizedException(
                                "OTP not found"
                        ));

        validateOtp(otpEntity, otp);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        ));

        user.setPassword(
                passwordEncoder.encode(newPassword)
        );

        userRepository.save(user);

        otpEntity.setUsed(true);
        otpRepository.save(otpEntity);

        return "Password reset successful";
    }

    // --------------------------------------------------
    // OPTIONAL LOGOUT (JWT stateless)
    // --------------------------------------------------
    public void logout(UUID userId) {
        userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        ));
    }

    // --------------------------------------------------
    // HELPERS
    // --------------------------------------------------
    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private void validateOtp(
            Otp otpEntity,
            String inputOtp
    ) {
        if (otpEntity.isUsed()) {
            throw new UnauthorizedException(
                    "OTP already used"
            );
        }

        if (otpEntity.getExpiryTime()
                .isBefore(LocalDateTime.now())) {
            throw new UnauthorizedException(
                    "OTP expired"
            );
        }

        if (!otpEntity.getOtp().equals(inputOtp)) {
            throw new UnauthorizedException(
                    "Invalid OTP"
            );
        }
    }

    private AuthResponse buildAuthResponse(
            User user,
            String token
    ) {
        return AuthResponse.builder()
                .token(token)
                .role(user.getRole().name())
                .username(user.getUsername())
                .email(user.getEmail())
                .build();
    }
}