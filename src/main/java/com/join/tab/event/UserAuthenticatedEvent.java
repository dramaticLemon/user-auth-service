package com.join.tab.event;

import org.springframework.context.ApplicationEvent;

import com.join.tab.domain.User;

public class UserAuthenticatedEvent extends ApplicationEvent {

    private final User user;
	private String accessToken;
	private String refreshToken;

    public UserAuthenticatedEvent(Object source, User user) {
        super(source);
        this.user = user;
    }
	
    public User getUser() { return user; }

	public String getAccessToken() {
		return accessToken;
	}

	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}

	public String getRefreshToken() {
		return refreshToken;
	}

	public void setRefreshToken(String refreshToken) {
		this.refreshToken = refreshToken;
	}
}
