package com.join.tab.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.join.tab.domain.Role;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
	
	Optional<Role> findByName(String name);	
}
