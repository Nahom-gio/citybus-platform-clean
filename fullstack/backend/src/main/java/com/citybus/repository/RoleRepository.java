package com.citybus.repository;

import com.citybus.entity.Role;
import com.citybus.entity.RoleType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByCode(RoleType code);
}
