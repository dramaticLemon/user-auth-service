package com.join.tab;

import java.util.Collection;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.join.tab.domain.User;

/**
 * User dateilt like secutity ticket
 * CustomUserDetails as ticket. Get infirmation from User object
 * and fill field from Spring Security (user-email, and varificatoin password)
 */
public class CustomUserDetails implements UserDetails{
	
	private final User user;

	public CustomUserDetails(User user) {
		this.user = user;
	}
	
    /**
     * Ключевой метод интерфейса
     * Spring Security при авторизации-аунтетификации должен знать
     * какие права и роли есть у пользователя
     * На основании этого решается, может ли пользователь получить 
     * доступ к разрешенному эндпоинту 
     */
	@Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.getName().name()))
                .collect(Collectors.toList());
    }

	@Override
    public String getPassword() {
        return user.getHashPassword();
    }

    /**
     * return user email     
     */
    @Override
    public String getUsername() {
        return user.getEmail(); // or user.getName()
    }

    @Override
    public boolean isAccountNonExpired() {
        return user.isAccountNonExpired();
    }

    @Override
    public boolean isAccountNonLocked() {
        return user.isAccountNonLocked();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return user.isCredentialsNonExpired();
    }

    @Override
    public boolean isEnabled() {
        return user.isEnabled();
    }

    public User getUser() {
        return user;
    }

}

