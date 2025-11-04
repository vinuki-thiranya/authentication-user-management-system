package com.AutoService.SpareParts.Repo;

import com.AutoService.SpareParts.Model.DeletedUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeletedUserRepository extends JpaRepository<DeletedUser, Long> {
}
