package com.join.tab.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.join.tab.dto.UserDto;
import com.join.tab.service.UserService;

/**
 * Administration users accounts
 */
@RequestMapping("/admin")
@RestController
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
	
	private final UserService userService;

	public AdminController(UserService userService) {
		this.userService = userService;
	}

	/**
	 * Get inforamtin about all users with pagination
	 * GET /admin/users?page=0&size=10&sort=username,asc
	 * @return
	 */
	@GetMapping("/users")
	public Page<UserDto> getAllUsers(Pageable pageable) {
		return userService.allUsers(pageable);
	}
	
	/**
     * Get concrete user by id
     */
    @GetMapping("/users/{id}")
    public UserDto fetchUser(@PathVariable("id") Long id) {
        return userService.getUserById(id);
    }
	
	/**
	 * Delete user account by id
	 * @return
	 */
	@DeleteMapping("/users/{id}")
	public ResponseEntity<String> deleteUser(@PathVariable("id") Long id) {
		userService.deleteUser(id);
		return ResponseEntity.ok("User with id: " + id + "was deleted succesfully");
	}
	
	/**
	 * Update user role (user -> admin)
	 * @return
	 */
	@PutMapping("/users/{id}/roles")
	public String updateRole() {
		return null;
	}
	
	/**
	 * unfrize account
	 * activate user account | User.enable = true
	 */
	@PutMapping("/users/{id}/enable")
	public UserDto enableUserAccount(@PathVariable("id") Long id) {
		return userService.enableUser(id);
	}


	/**
	 * frize account
	 * deactivate user account | User.disable = false
	 *
	 */
	@PutMapping("/users/{id}/disable")
	public UserDto disableUserAccount(@PathVariable("id") Long id) {
		return userService.disableUser(id);
	}
	
	/**
	 * set user passwotd to defoult
	 */
	@PutMapping("/users/{id}/password-reset")
	public UserDto resetUserPassword(@PathVariable("id") Long id) {
		return userService.passwordToDefault(id);
	}
	
	
}
