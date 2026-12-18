package com.college.model;

import java.util.ArrayList;
import java.util.List;

import com.college.enums.Grade;

public class Professor extends User 
{
	private static final long serialVersionUID = 1L;
	private List<Course> assignedCourses;

	public Professor(String name, String email, String password) {
		super(name, email, password);
		assignedCourses = new ArrayList<Course>();
	}

	public List<Course> getAssignedCourses() {
		return assignedCourses;
	}

	public void assignGrade(Student student, Course course, Grade grade) {
		if (student == null || course == null || grade == null) {
			System.out.println("Invalid student or course or grade was provided");
			return;
		}
		if (!assignedCourses.contains(course)) {
			System.out.println("Professor has not been assigned this course");
			return;
		}
		if (!course.getEnrolledStudents().contains(student)) {
			System.out.println("Student has not registered for this course");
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
		System.out.println("Professor has successfully assigned grade");
	}

	public void appointTeachingAssistant(TeachingAssistant ta, Course course) {
		if (ta == null || course == null) {
			System.out.println("Invalid teaching assistant or course was provided");
			return;
		}
		if (!assignedCourses.contains(course)) {
			System.out.println("Professor has not been assigned this course");
			return;
		}
		course.appointTeachingAssistant(ta);
		ta.setSupervisor(this);
		System.out.println("Teaching assistant has been successfully appointed to " + course.getCode());
	}
}
