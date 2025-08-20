package com.join.tab.dto.form;

public class LoginFormDto {

	private String email;
	private String password;

	public LoginFormDto() {
	}

	public LoginFormDto(String email, String password) {
		this.email = email;
		this.password = password;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	
}
