
package com.AutoService.SpareParts.Repo;

import com.AutoService.SpareParts.Model.Role;
import com.AutoService.SpareParts.Model.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByRole(RoleName name);

}
