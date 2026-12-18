package com.college.model;

import java.io.Serializable;

import com.college.enums.Status;

public class Complaint implements Serializable {
	private static final long serialVersionUID = 1L;
	private String description, resolution;
	private Status status;
	private Student student;

	public Complaint(String description, Student student) {
		this.description = description;
		this.student = student;
		this.resolution = null;
		this.status = Status.PENDING;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getResolution() {
		return resolution;
	}

	public void setResolution(String resolution) {
		this.resolution = resolution;
	}

	public Status getStatus() {
		return status;
	}

	public void setStatus(Status status) {
		this.status = status;
	}

	public Student getStudent() {
		return student;
	}

	public void setStudent(Student student) {
		this.student = student;
	}

	@Override
	public String toString() {
		return ("Student : " + student.getName() + " | Description : " + description + " | Status : " + status
				+ " | Resolution : " + (resolution != null ? resolution : "NA"));
	}
}
