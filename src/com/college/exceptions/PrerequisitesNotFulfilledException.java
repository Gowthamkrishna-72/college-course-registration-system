package com.college.exceptions;

public class PrerequisitesNotFulfilledException extends Exception {
	private static final long serialVersionUID = 1L;

	public PrerequisitesNotFulfilledException(String message) {
		super(message);
	}
}
