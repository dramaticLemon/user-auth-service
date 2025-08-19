package com.join.tab.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.join.tab.domain.Role;
import com.join.tab.enums.RoleName;

public interface RoleRepository extends JpaRepository<Role, Long> {
	
	Optional<Role> findByName(RoleName name);	
}
