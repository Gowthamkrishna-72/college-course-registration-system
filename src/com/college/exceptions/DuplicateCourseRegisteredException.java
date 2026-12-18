package com.college.exceptions;

public class DuplicateCourseRegisteredException extends Exception {
	private static final long serialVersionUID = 1L;

	public DuplicateCourseRegisteredException(String message) {
		super(message);
	}
}
