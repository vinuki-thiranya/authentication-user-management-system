 
package com.AutoService.SpareParts.Service;

import com.AutoService.SpareParts.Model.Role;
import com.AutoService.SpareParts.Repo.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;

@Service
public class RoleService {

    private final RoleRepository roleRepository;

    @Autowired
    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }



    public Collection<Role> findAll() {
        return roleRepository.findAll();
    }

}
