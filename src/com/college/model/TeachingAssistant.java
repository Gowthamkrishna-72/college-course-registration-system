package com.college.model;

import java.util.Iterator;

import com.college.enums.Grade;

public class TeachingAssistant extends Student {
	private static final long serialVersionUID = 1L;
	private Professor supervisor;

	public TeachingAssistant(String name, String email, String password) {
		super(name, email, password);
	}

	public Professor getSupervisor() {
		return supervisor;
	}

	public void setSupervisor(Professor supervisor) {
		this.supervisor = supervisor;
	}

	public void viewGrade(Student student, Course course) {
		if (student == null || course == null) {
			System.out.println("Invalid student or course was provided");
			return;
		}
		if (!course.isTeachingAssistant(this) && !course.getEnrolledStudents().contains(this)) {
			System.out.println("Teaching assistant has not been appointed for this course by the supervisor");
			return;
		}
		if (!course.getEnrolledStudents().contains(student)) {
			System.out.println("Student has not registered for this course");
			return;
		}
		java.util.Map<Course, Grade> semGrades = student.getGrades().get(student.getCurrentSemester());
		Grade grade = (semGrades != null) ? semGrades.get(course) : null;
		System.out.println("Student : " + student.getName() + " | Course : " + course.getCode() + " | Grade : "
				+ ((grade != null) ? grade : "NA"));
	}

	public void viewEnrolledStudents(Course course) {
		if (course == null) {
			System.out.println("Course was not found");
			return;
		}
		if (!course.isTeachingAssistant(this) && !course.getEnrolledStudents().contains(this)) {
			System.out.println("Teaching assistant has not been appointed for this course by the supervisor");
			return;
		}
		Iterator<Student> students = course.getEnrolledStudents().iterator();
		while (students.hasNext()) {
			System.out.println(students.next());
		}
	}

	public void assignGrade(Student student, Course course, Grade grade) {
		if (student == null || course == null || grade == null) {
			System.out.println("Invalid student or course or grade was provided");
			return;
		}
		if (!course.getEnrolledStudents().contains(student)) {
			System.out.println("Student has not registered for this course");
			return;
		}
		if (!course.isTeachingAssistant(this) && !course.getEnrolledStudents().contains(this)) {
			System.out.println("Teaching assistant has not been assigned this course");
			return;
		}
		int semester = student.getCurrentSemester();
		if (!student.getGrades().containsKey(semester)) {
			student.addSemester(semester);
		}
		student.setGrade(semester, course, grade);
		if (grade != Grade.FF) {
			if (!student.getCompletedCourses().contains(course)) {
				student.completeCourse(course);
			}
		}
		System.out.println("Teaching assistant has successfully assigned grade");
	}
}
