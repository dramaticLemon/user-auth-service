package com.join.tab.domain;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(name = "username", nullable = false)
    @NotBlank(message = "Name cannot be blank")
    @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters long")
    private String username;

    @NotBlank(message = "Email cannot be blank")
    @Email(message = "Email should by valid")
    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "hash_password", nullable = false)
    @NotBlank(message = "Password cannot be blank")
    private String hashPassword;

    @Column(name = "first_name")
    @Size(max = 50)
    private String firstName;

    @Column(name = "last_name")
    @Size(max = 50)
    private String lastName;

    @ManyToMany(fetch=FetchType.EAGER)
    @JoinTable(
       name="user_roles",
       joinColumns = @JoinColumn(name="user_id"),
       inverseJoinColumns = @JoinColumn(name="role_id")
    )
    private Set<Role> roles = new HashSet<>();
    
    @Column(name = "created_at", updatable = false, nullable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime lastLogin;

    @Column(name="enabled")
    private boolean enabled = true;

    @Column(name="account_non_expired")
    private boolean accountNonExpired = true;

    @Column(name="account_non_locked")
    private boolean accountNonLocked = true;

    @Column(name="credentials_non_expired")
    private boolean credentialsNonExpired = true;
    
    @Column(name="verification_code")
    private String verificationCode;

    @Column(name="verification_expiration")
    private LocalDateTime verificationExpirationCode;
    
    // токен выпущен после
    @Column(name="token_issued_after")
    private LocalDateTime tokenIssuedAfter = LocalDateTime.now();

    public User () {
    }

    public User (
        String username, String email, String hashPassword,
        String firstName, String lastName, Set<Role> roles) {
        this.username = username;
        this.email = email;
        this.hashPassword = hashPassword;
        this.firstName = firstName;
        this.lastName = lastName;
        this.roles = roles;
    }

    public User(String username, String email, String hashPassword) {
        this.username = username;
        this.email = email;
        this.hashPassword = hashPassword;
    }


    public Long getId () {
        return id;
    }

    public void setId(Long id) {
       this.id = id;
    }
    public String getUsername () {
        return username;
    }

    public void setUsername (String username) {
        this.username = username;
    }

    public String getEmail () {
        return email;
    }

    public void setEmail (String email) {
        this.email = email;
    }

    public String getHashPassword () {
        return hashPassword;
    }

    public void setHashPassword (String hashPassword) {
        this.hashPassword = hashPassword;
    }

    public String getFirstName () {
        return firstName;
    }

    public void setFirstName (String firstName) {
        this.firstName = firstName;
    }

    public String getLastName () {
        return lastName;
    }

    public void setLastName (String lastName) {
        this.lastName = lastName;
    }

    public LocalDateTime getCreatedAt () {
        return createdAt;
    }

    public void setCreatedAt (LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getLastLogin () {
        return lastLogin;
    }

    public void setLastLogin (LocalDateTime lastLogin) {
        this.lastLogin = lastLogin;
    }

    public Set<Role> getRoles() {
    return roles;
    }

    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User user)) return false;
        return email != null && email.equals(user.email);
    }

    @Override
    public int hashCode() {
        return email != null ? email.hashCode() : 0;
    }

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public boolean isAccountNonExpired() {
		return accountNonExpired;
	}

	public void setAccountNonExpired(boolean accountNonExpired) {
		this.accountNonExpired = accountNonExpired;
	}

	public boolean isAccountNonLocked() {
		return accountNonLocked;
	}

	public void setAccountNonLocked(boolean accountNonLocked) {
		this.accountNonLocked = accountNonLocked;
	}

	public boolean isCredentialsNonExpired() {
		return credentialsNonExpired;
	}

	public void setCredentialsNonExpired(boolean credentialsNonExpired) {
		this.credentialsNonExpired = credentialsNonExpired;
	}

	public String getVerificationCode() {
		return verificationCode;
	}

	public void setVerificationCode(String verificationCode) {
		this.verificationCode = verificationCode;
	}

	public LocalDateTime getVerificationCodeExpiresAt() {
		return verificationExpirationCode;
	}

	public void setVerificationCodeExpiresAt(LocalDateTime verificationExpirationCode) {
		this.verificationExpirationCode = verificationExpirationCode;
	}

    public LocalDateTime getVerificationExpirationCode() {
        return verificationExpirationCode;
    }

    public void setVerificationExpirationCode(LocalDateTime verificationExpirationCode) {
        this.verificationExpirationCode = verificationExpirationCode;
    }

	public LocalDateTime getTokenIssuedAfter() {
		return tokenIssuedAfter;
	}

	public void setTokenIssuedAfter(LocalDateTime tokenIssuedAfter) {
		this.tokenIssuedAfter = tokenIssuedAfter;
	}

    

}
