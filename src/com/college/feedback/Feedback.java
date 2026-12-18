package com.college.feedback;

import java.io.Serializable;

import com.college.model.Student;

public class Feedback<T> implements Serializable {
	private static final long serialVersionUID = 1L;
	private Student student;
	private T feedback;

	public Feedback(Student student, T feedback) {
		this.student = student;
		this.feedback = feedback;
	}

	public Student getStudent() {
		return student;
	}

	public void setStudent(Student student) {
		this.student = student;
	}

	public T getFeedback() {
		return feedback;
	}

	public void setFeedback(T feedback) {
		this.feedback = feedback;
	}

	@Override
	public String toString() {
		String studentName = (student != null) ? student.getName() : "NA";
		String feedbackString = (feedback != null) ? feedback.toString() : "NA";
		return studentName + "|" + feedbackString;
	}
}
