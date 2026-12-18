package com.college.exceptions;

public class InvalidLogInException extends Exception {
	private static final long serialVersionUID = 1L;

	public InvalidLogInException(String message) {
		super(message);
	}
}
