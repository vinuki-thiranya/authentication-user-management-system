package com.AutoService.SpareParts.Service;

import com.AutoService.SpareParts.Exception.*;
import com.AutoService.SpareParts.Model.CustomUserDetails;
import com.AutoService.SpareParts.Model.PasswordResetToken;
import com.AutoService.SpareParts.Model.Payload.*;
import com.AutoService.SpareParts.Model.Token.EmailVerificationToken;
import com.AutoService.SpareParts.Model.Token.RefreshToken;
import com.AutoService.SpareParts.Model.User;
import com.AutoService.SpareParts.Security.JwtTokenProvider;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private static final Logger logger = Logger.getLogger(AuthService.class);
    private final UserService userService;
    private final JwtTokenProvider tokenProvider;
    private final RefreshTokenService refreshTokenService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final EmailVerificationTokenService emailVerificationTokenService;
    private final PasswordResetTokenService passwordResetService;

    @Autowired
    public AuthService(UserService userService, JwtTokenProvider tokenProvider,
                       RefreshTokenService refreshTokenService, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       EmailVerificationTokenService emailVerificationTokenService,
                       PasswordResetTokenService passwordResetService) {
        this.userService = userService;
        this.tokenProvider = tokenProvider;
        this.refreshTokenService = refreshTokenService;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.emailVerificationTokenService = emailVerificationTokenService;
        this.passwordResetService = passwordResetService;
    }

    public Optional<User> registerUser(RegistrationRequest newRegistrationRequest) {
        String email = newRegistrationRequest.getEmail();
        if (emailAlreadyExists(email)) {
            logger.error("Email already exists: " + email);
            throw new ResourceAlreadyInUseException("Email", "Address", email);
        }
        logger.info("Trying to register new user [" + email + "]");
        User newUser = userService.createUser(newRegistrationRequest);
        return Optional.ofNullable(userService.save(newUser));
    }

    public Boolean emailAlreadyExists(String email) {
        return userService.existsByEmail(email);
    }

    public Boolean usernameAlreadyExists(String username) {
        return userService.existsByUsername(username);
    }

    public Optional<Authentication> authenticateUser(LoginRequest loginRequest) {
        return Optional.ofNullable(authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(), loginRequest.getPassword())));
    }

    public Optional<User> confirmEmailRegistration(String emailToken) {
        EmailVerificationToken token = emailVerificationTokenService.findByToken(emailToken)
                .orElseThrow(() -> new ResourceNotFoundException("Token", "Email verification", emailToken));

        User user = token.getUser();
        if (user.isEmailVerified()) {
            logger.info("User [" + emailToken + "] already registered.");
            return Optional.of(user);
        }

        emailVerificationTokenService.verifyExpiration(token);
        token.setConfirmedStatus();
        emailVerificationTokenService.save(token);

        user.markVerificationConfirmed();
        userService.save(user);
        return Optional.of(user);
    }

    public Optional<EmailVerificationToken> recreateRegistrationToken(String existingToken) {
        EmailVerificationToken token = emailVerificationTokenService.findByToken(existingToken)
                .orElseThrow(() -> new ResourceNotFoundException("Token", "Existing email verification", existingToken));

        if (token.getUser().isEmailVerified()) {
            return Optional.empty();
        }

        return Optional.ofNullable(
                emailVerificationTokenService.updateExistingTokenWithNameAndExpiry(token));
    }

    private Boolean currentPasswordMatches(User currentUser, String password) {
        return passwordEncoder.matches(password, currentUser.getPassword());
    }

    public Optional<User> updatePassword(CustomUserDetails customUserDetails,
                                         UpdatePasswordRequest updatePasswordRequest) {
        String email = customUserDetails.getEmail();
        User user = userService.findByEmail(email)
                .orElseThrow(() -> new UpdatePasswordException(email, "No matching user found"));

        if (!currentPasswordMatches(user, updatePasswordRequest.getOldPassword())) {
            logger.info("Current password is invalid for [" + user.getPassword() + "]");
            throw new UpdatePasswordException(user.getEmail(), "Invalid current password");
        }

        user.setPassword(passwordEncoder.encode(updatePasswordRequest.getNewPassword()));
        return Optional.of(userService.save(user));
    }

    public String generateToken(CustomUserDetails customUserDetails) {
        return tokenProvider.generateToken(customUserDetails);
    }

    private String generateTokenFromUserId(Long userId) {
        return tokenProvider.generateTokenFromUserId(userId);
    }

    public Optional<RefreshToken> createAndPersistRefreshToken(Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        RefreshToken refreshToken = refreshTokenService.createRefreshToken();
        refreshToken.setUser(currentUser);
        return Optional.of(refreshTokenService.save(refreshToken));
    }

    public Optional<String> refreshJwtToken(TokenRefreshRequest tokenRefreshRequest) {
        String requestRefreshToken = tokenRefreshRequest.getRefreshToken();

        return Optional.of(refreshTokenService.findByToken(requestRefreshToken)
                        .map(refreshToken -> {
                            refreshTokenService.verifyExpiration(refreshToken);
                            refreshTokenService.increaseCount(refreshToken);
                            return refreshToken.getUser();
                        })
                        .map(CustomUserDetails::new)
                        .map(this::generateToken))
                .orElseThrow(() -> new TokenRefreshException(
                        requestRefreshToken, "Missing refresh token in database. Please login again"));
    }

    public Optional<PasswordResetToken> generatePasswordResetToken(PasswordResetLinkRequest passwordResetLinkRequest) {
        String email = passwordResetLinkRequest.getEmail();
        return userService.findByEmail(email)
                .map(passwordResetService::createToken)
                .orElseThrow(() -> new PasswordResetLinkException(email, "No matching user found"));
    }

    public Optional<User> resetPassword(PasswordResetRequest request) {
        PasswordResetToken token = passwordResetService.getValidToken(request);
        String encodedPassword = passwordEncoder.encode(request.getConfirmPassword());

        return Optional.of(token)
                .map(passwordResetService::claimToken)
                .map(PasswordResetToken::getUser)
                .map(user -> {
                    user.setPassword(encodedPassword);
                    return userService.save(user);
                });
    }
}
