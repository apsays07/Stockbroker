package com.riseup.backend.auth.repository;

import com.riseup.backend.auth.domain.Role;
import com.riseup.backend.core.constants.enums.RoleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleType name);
}
