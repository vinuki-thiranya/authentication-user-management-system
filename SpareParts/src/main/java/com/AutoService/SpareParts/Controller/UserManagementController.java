package com.AutoService.SpareParts.Controller;

import com.AutoService.SpareParts.Annotation.CurrentUser;
import com.AutoService.SpareParts.Event.OnUserAccountChangeEvent;
import com.AutoService.SpareParts.Event.OnUserLogoutSuccessEvent;
import com.AutoService.SpareParts.Exception.UpdatePasswordException;
import com.AutoService.SpareParts.Model.CustomUserDetails;
import com.AutoService.SpareParts.Model.Payload.ApiResponse;
import com.AutoService.SpareParts.Model.Payload.LogOutRequest;
import com.AutoService.SpareParts.Model.Payload.RegistrationRequest;
import com.AutoService.SpareParts.Model.Payload.UpdatePasswordRequest;
import com.AutoService.SpareParts.Model.User;
import com.AutoService.SpareParts.Service.AuthService;
import com.AutoService.SpareParts.Service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/api/user")
@Tag(name = "User Rest API", description = "Defines endpoints for the logged in user. It's secured by default")
@CrossOrigin(origins = "*")
public class UserManagementController {
    private static final Logger logger = Logger.getLogger(UserManagementController.class);

    private final AuthService authService;
    private final UserService userService;
    private final ApplicationEventPublisher applicationEventPublisher;

    @Autowired
    public UserManagementController(AuthService authService, UserService userService, ApplicationEventPublisher applicationEventPublisher) {
        this.authService = authService;
        this.userService = userService;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    // ========================= AUTHENTICATED USER ACTIONS =========================

    @GetMapping("/me")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Returns the current user profile")
    public ResponseEntity<?> getUserProfile(@CurrentUser CustomUserDetails currentUser) {
        logger.info(currentUser.getEmail() + " has role: " + currentUser.getRoles());

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("UserId", currentUser.getUserId());
        userInfo.put("username", currentUser.getUsernamePlain());
        userInfo.put("phoneNumber", currentUser.getPhoneNumber());
        userInfo.put("email", currentUser.getEmail());
        userInfo.put("fullName", currentUser.getFullName());
        userInfo.put("lastName", currentUser.getLastName());
        userInfo.put("is_active", currentUser.getIsActive());
        userInfo.put("is_email_verified", currentUser.getIsEmailVerified());
        userInfo.put("created_at", currentUser.getCreatedAt());
        userInfo.put("updated_at", currentUser.getUpdatedAt());
        userInfo.put("roles", currentUser.getRoles()
                .stream()
                .map(role -> {
                    Map<String, String> roleMap = new HashMap<>();
                    roleMap.put("name", role.getRole().name());
                    return roleMap;
                })
                .collect(Collectors.toList())
        );

        return ResponseEntity.ok(userInfo);
    }

    @PostMapping("/password/update")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Allows the user to change their password after login")
    public ResponseEntity<?> updateUserPassword(@CurrentUser CustomUserDetails customUserDetails,
                                                @Valid @RequestBody UpdatePasswordRequest updatePasswordRequest) {

        return authService.updatePassword(customUserDetails, updatePasswordRequest)
                .map(updatedUser -> {
                    OnUserAccountChangeEvent onUserPasswordChangeEvent = new OnUserAccountChangeEvent(
                            updatedUser, "Update Password", "Change successful");
                    applicationEventPublisher.publishEvent(onUserPasswordChangeEvent);
                    return ResponseEntity.ok(new ApiResponse(true, "Password changed successfully"));
                })
                .orElseThrow(() -> new UpdatePasswordException("--Empty--", "No such user present."));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logs the user out and clears refresh tokens")
    public ResponseEntity<?> logoutUser(@CurrentUser CustomUserDetails customUserDetails,
                                        @Valid @RequestBody LogOutRequest logOutRequest) {
        userService.logoutUser(customUserDetails, logOutRequest);
        Object credentials = SecurityContextHolder.getContext().getAuthentication().getCredentials();

        OnUserLogoutSuccessEvent logoutSuccessEvent = new OnUserLogoutSuccessEvent(
                customUserDetails.getEmail(), credentials.toString(), logOutRequest);
        applicationEventPublisher.publishEvent(logoutSuccessEvent);
        return ResponseEntity.ok(new ApiResponse(true, "Log out successful"));
    }

    // ========================= ADMIN & USER MANAGEMENT =========================

    @GetMapping("/admins")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Returns the list of configured admins (ADMIN only)")
    public ResponseEntity<?> getAllAdmins() {
        logger.info("Inside secured resource with admin");
        return ResponseEntity.ok("Hello. This is about admins");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<Page<User>> getAllUsers(Pageable pageable) {
        return ResponseEntity.ok(userService.getAllUsers(pageable));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody RegistrationRequest registrationRequest) {
        return new ResponseEntity<>(userService.createUser(registrationRequest), HttpStatus.CREATED);
    }


    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User user) {
        return ResponseEntity.ok(userService.updateUser(id, user));
    }




    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/status")
    public ResponseEntity<User> toggleUserStatus(@PathVariable Long id, @RequestBody StatusRequest request) {
        return ResponseEntity.ok(userService.toggleUserStatus(id, request.isActive()));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/suspicious")
    public ResponseEntity<User> markUserSuspicious(@PathVariable Long id) {
        return ResponseEntity.ok(userService.markUserSuspicious(id));
    }

    // Inner class for toggle status requests
    public static class StatusRequest {
        private boolean active;

        public boolean isActive() {
            return active;
        }

        public void setActive(boolean active) {
            this.active = active;
        }
    }

    // Add this to UserManagementController.java
    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteCurrentUser(
            @CurrentUser CustomUserDetails currentUser,
            @RequestBody EmailConfirmRequest request) {

        if (!request.getEmail().equals(currentUser.getEmail())) {
            throw new IllegalArgumentException("Email confirmation failed");
        }

        userService.deleteUser(currentUser.getUserId());
        return ResponseEntity.noContent().build();
    }

    public static class EmailConfirmRequest {
        private String email;
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }

}
