package com.join.tab.event;

import org.springframework.context.ApplicationEvent;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class RefreshTokenRequestEvent extends ApplicationEvent{

	private final HttpServletRequest request;
	private final HttpServletResponse response;

	public RefreshTokenRequestEvent(Object source, HttpServletRequest request, HttpServletResponse response) {
		super(source);
		this.request = request;
		this.response = response;
	}

	public HttpServletRequest getRequest() {
		return request;
	}

	public HttpServletResponse getResponse() {
		return response;
	}

}
