package com.join.tab.dto.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class SignupFormDto {
	
	@NotBlank(message = "Имя пользователя не может быть пустым")
    @Size(min = 2, max = 50, message = "Имя пользователя должно быть от 2 до 50 символов")
    private String username;

	@NotBlank(message = "Email не может быть пустым")
    @Email(message = "Введите корректный email")
    private String email;

    @NotBlank(message = "Пароль не может быть пустым")
    @Size(min = 6, message = "Пароль должен быть не менее 6 символов")
    private String password;

    @Size(max = 50, message = "Имя должно быть не более 50 символов")
    private String firstName;

    @Size(max = 50, message = "Фамилия должна быть не более 50 символов")
    private String lastName;

	public SignupFormDto() {
	}

	public SignupFormDto(
			@NotBlank(message = "Имя пользователя не может быть пустым") @Size(min = 2, max = 50, message = "Имя пользователя должно быть от 2 до 50 символов") String username,
			@NotBlank(message = "Email не может быть пустым") @Email(message = "Введите корректный email") String email,
			@NotBlank(message = "Пароль не может быть пустым") @Size(min = 6, message = "Пароль должен быть не менее 6 символов") String password,
			@Size(max = 50, message = "Имя должно быть не более 50 символов") String firstName,
			@Size(max = 50, message = "Фамилия должна быть не более 50 символов") String lastName) {
		this.username = username;
		this.email = email;
		this.password = password;
		this.firstName = firstName;
		this.lastName = lastName;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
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

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	
}
