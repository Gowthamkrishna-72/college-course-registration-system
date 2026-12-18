package com.college.model;

import java.io.Serializable;

import com.college.security.PasswordUtil;

public abstract class User implements Serializable 
{
	private static final long serialVersionUID = 1L;
	private String name, email, password;

	public User(String name, String email, String password) {
		this.name = name;
		this.email = email;
		this.password = password;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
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

	public boolean verifyPassword(String plainPassword) {
		return PasswordUtil.verifyPassword(plainPassword, this.password);
	}

	public void setPlainPassword(String plainPassword) {
		this.password = PasswordUtil.hashPassword(plainPassword);
	}

	@Override
	public String toString() {
		return getName() + " | " + getEmail();
	}

	@Override
	public boolean equals(Object o) {
		if (!(o instanceof User)) {
			return false;
		}
		User user = (User) o;
		return email.equals(user.email);
	}

	@Override
	public int hashCode() {
		return email.hashCode();
	}
}
