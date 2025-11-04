package com.AutoService.SpareParts.Repo;

import com.AutoService.SpareParts.Model.User;
import com.AutoService.SpareParts.Model.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // User retrieval methods
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);

    // Existence checks
    Boolean existsByEmail(String email);
    Boolean existsByUsername(String username);

    // Count methods
    @Query("SELECT COUNT(u) FROM User u WHERE u.active = :status")
    long countByActive(@Param("status") boolean status);

    // Custom query for admin count (using your RoleName enum)
    @Query("SELECT COUNT(DISTINCT u) FROM User u JOIN u.roles r WHERE r.role = com.AutoService.SpareParts.Model.RoleName.ROLE_ADMIN")
    long countAdmins();

    // Count all users with a specific role
    @Query("SELECT COUNT(DISTINCT u) FROM User u JOIN u.roles r WHERE r.role = :roleName")
    long countByRoleName(@Param("roleName") RoleName roleName);

    // Recent users
    List<User> findTop5ByOrderByCreatedAtDesc();

    // Additional useful queries
    List<User> findByActiveTrue();
    List<User> findByEmailVerifiedTrue();
    List<User> findByRoles_Role(RoleName role);
}