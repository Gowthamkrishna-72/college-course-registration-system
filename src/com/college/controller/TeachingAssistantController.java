package com.college.controller;

import com.college.enums.Grade;
import com.college.model.Course;
import com.college.model.Student;
import com.college.model.TeachingAssistant;
import com.college.view.TeachingAssistantView;

public class TeachingAssistantController extends Controller {
	private TeachingAssistant ta;
	private TeachingAssistantView view;

	public TeachingAssistantController(TeachingAssistant ta) {
		super();
		this.ta = ta;
		this.view = new TeachingAssistantView();
	}

	public void run() {
		int choice;
		do {
			view.showMenu();
			choice = readInteger("Enter choice : ");
			switch (choice) {
			case 1:
				handleViewAssignedCourses();
				break;
			case 2:
				handleViewStudentGrade();
				break;
			case 3:
				handleAssignGrade();
				break;
			case 4:
				handleViewEnrolledStudents();
				break;
			case 5:
				break;
			default:
				System.out.println("Invalid option was chosen");
			}
		} while (choice != 5);
		db.save();
	}

	private void handleViewAssignedCourses() {
		boolean found = false;
		for (Course course : db.getCourses().values()) {
			if (course.isTeachingAssistant(ta) || ta.getRegisteredCourses().contains(course)) {
				System.out.println(course);
				found = true;
			}
		}
		if (!found) {
			System.out.println("No courses assigned");
		}
	}

	private void handleViewStudentGrade() {
		String email = readEmail();
		String code = readString("Enter course code : ");
		Course course = db.getCourse(code);
		Student student = db.getStudent(email);
		ta.viewGrade(student, course);
	}

	private void handleAssignGrade() {
		String code = readString("Enter course code : ");
		String email = readEmail();
		Grade grade = readGrade();
		Course course = db.getCourse(code);
		Student student = db.getStudent(email);
		ta.assignGrade(student, course, grade);
	}

	private void handleViewEnrolledStudents() {
		String code = readString("Enter course code : ");
		Course course = db.getCourse(code);
		ta.viewEnrolledStudents(course);
	}
}
