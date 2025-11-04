package com.AutoService.SpareParts.Service;

import com.AutoService.SpareParts.Annotation.CurrentUser;
import com.AutoService.SpareParts.Exception.ResourceNotFoundException;
import com.AutoService.SpareParts.Model.CustomUserDetails;
import com.AutoService.SpareParts.Model.DeletedUser;
import com.AutoService.SpareParts.Model.Payload.DashboardStatsResponse;
import com.AutoService.SpareParts.Model.Payload.LogOutRequest;
import com.AutoService.SpareParts.Model.Payload.RegistrationRequest;
import com.AutoService.SpareParts.Dto.UserSummaryDTO;
import com.AutoService.SpareParts.Model.Role;
import com.AutoService.SpareParts.Model.User;
import com.AutoService.SpareParts.Repo.DeletedUserRepository;
import com.AutoService.SpareParts.Repo.PasswordResetTokenRepository;
import com.AutoService.SpareParts.Repo.RefreshTokenRepository;
import com.AutoService.SpareParts.Repo.EmailVerificationTokenRepository;
import com.AutoService.SpareParts.Repo.UserRepository;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class UserService {
    private static final Logger logger = Logger.getLogger(UserService.class);

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final RoleService roleService;
    private final RefreshTokenService refreshTokenService;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final DeletedUserRepository deletedUserRepository;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;

    @Autowired
    public UserService(PasswordEncoder passwordEncoder,
                       UserRepository userRepository,
                       RoleService roleService,
                       RefreshTokenService refreshTokenService,
                       PasswordResetTokenRepository passwordResetTokenRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       DeletedUserRepository deletedUserRepository,
                       EmailVerificationTokenRepository emailVerificationTokenRepository) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.roleService = roleService;
        this.refreshTokenService = refreshTokenService;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.deletedUserRepository = deletedUserRepository;
        this.emailVerificationTokenRepository = emailVerificationTokenRepository;
    }

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Current user not found"));
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Optional<User> findById(Long userId) {
        return userRepository.findById(userId);
    }

    public User save(User user) {
        return userRepository.save(user);
    }

    public Boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public Boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    public User createUser(RegistrationRequest registerRequest) {
        User newUser = new User();
        Boolean isNewUserAsAdmin = registerRequest.getRegisterAsAdmin();
        newUser.setEmail(registerRequest.getEmail());
        newUser.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        newUser.setFullName(registerRequest.getFullName());
        newUser.addRoles(getRolesForNewUser(isNewUserAsAdmin));
        newUser.setActive(true);
        newUser.setEmailVerified(false);
        return userRepository.save(newUser);
    }

    private Set<Role> getRolesForNewUser(Boolean isToBeMadeAdmin) {
        Set<Role> newUserRoles = new HashSet<>(roleService.findAll());
        if (!isToBeMadeAdmin) {
            newUserRoles.removeIf(Role::isAdminRole);
        }
        logger.info("Setting user roles: " + newUserRoles);
        return newUserRoles;
    }

    public void logoutUser(@CurrentUser CustomUserDetails currentUser, LogOutRequest logOutRequest) {
        logger.info("Logging out user with ID: " + currentUser.getUserId());
        refreshTokenService.deleteById(currentUser.getUserId());
        logger.info("User logged out successfully.");
    }

    public Page<User> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    public User updateUser(Long id, User updatedUser) {
        User existingUser = getUserById(id);

        if (updatedUser.getEmail() != null) {
            Optional<User> userWithEmail = userRepository.findByEmail(updatedUser.getEmail());
            if (userWithEmail.isPresent() && !userWithEmail.get().getUserId().equals(id)) {
                throw new RuntimeException("Email already in use");
            }
            existingUser.setEmail(updatedUser.getEmail());
        }

        if (updatedUser.getUsername() != null) {
            existingUser.setUsername(updatedUser.getUsername());
        }

        if (updatedUser.getFullName() != null) {
            existingUser.setFullName(updatedUser.getFullName());
        }

        if (updatedUser.getPhoneNumber() != null) {
            existingUser.setPhoneNumber(updatedUser.getPhoneNumber());
        }

        if (updatedUser.getLastName() != null) {
            existingUser.setLastName(updatedUser.getLastName());
        }

        if (updatedUser.getRoles() != null && !updatedUser.getRoles().isEmpty()) {
            existingUser.setRoles(updatedUser.getRoles());
        }

        existingUser.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(existingUser);
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = getUserById(id);

        archiveUser(user);

        user.getRoles().clear();
        userRepository.save(user);

        passwordResetTokenRepository.deleteByUserId(id);
        refreshTokenRepository.deleteByUserId(id);
        emailVerificationTokenRepository.deleteByUserId(id);

        userRepository.delete(user);
    }

    private void archiveUser(User user) {
        DeletedUser deletedUser = new DeletedUser();
        deletedUser.setOriginalUserId(user.getUserId());
        deletedUser.setEmail(user.getEmail());
        deletedUser.setUsername(user.getUsername());
        deletedUser.setFullName(user.getFullName());
        deletedUser.setPhoneNumber(user.getPhoneNumber());
        deletedUser.setCreatedAt(user.getCreatedAt());
        deletedUser.setDeletedAt(LocalDateTime.now());
        deletedUserRepository.save(deletedUser);
    }

    public User toggleUserStatus(Long id, boolean active) {
        User user = getUserById(id);
        user.setActive(true);
        user.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    public User markUserSuspicious(Long id) {
        User user = getUserById(id);
        user.setSuspicious(true);
        user.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    public User recordLogin(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
        user.setLastLogin(LocalDateTime.now());
        return userRepository.save(user);
    }

    public DashboardStatsResponse getDashboardStats() {
        try {
            long totalUsers = userRepository.count();
            long totalAdmins = userRepository.countAdmins();
            long activeUsers = userRepository.countByActive(true);
            long inactiveUsers = userRepository.countByActive(false);
            long deletedUsers = deletedUserRepository.count(); // Count deleted users

            List<UserSummaryDTO> recentUsers = userRepository.findTop5ByOrderByCreatedAtDesc()
                    .stream()
                    .map(UserSummaryDTO::fromEntity)
                    .filter(Objects::nonNull)
                    .toList();

            return new DashboardStatsResponse(
                    totalUsers,
                    totalAdmins,
                    activeUsers,
                    inactiveUsers,
                    deletedUsers, // Include in response
                    recentUsers
            );
        } catch (Exception e) {
            logger.error("Error fetching dashboard stats: " + e.getMessage());
            return new DashboardStatsResponse(0, 0, 0, 0, 0, List.of());
        }
    }

}
