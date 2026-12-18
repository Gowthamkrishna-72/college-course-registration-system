package com.college.controller;

import com.college.enums.Grade;
import com.college.feedback.Feedback;
import com.college.model.Course;
import com.college.model.Professor;
import com.college.model.Student;
import com.college.view.ProfessorView;

public class ProfessorController extends Controller {
	private Professor professor;
	private ProfessorView view;

	public ProfessorController(Professor professor) {
		super();
		this.professor = professor;
		this.view = new ProfessorView();
	}

	public void run() {
		int choice;
		Course course;
		String code;
		do {
			view.displayMenu();
			choice = readInteger("Enter choice : ");
			switch (choice) {
			case 1:
				handleViewAssignedCourses();
				break;
			case 2:
				code = readString("Enter course code : ");
				course = db.getCourse(code);
				handleUpdateCourse(course);
				break;
			case 3:
				code = readString("Enter course code : ");
				course = db.getCourse(code);
				handleViewEnrolledStudents(course);
				break;
			case 4:
				handleAssignGrade();
				break;
			case 5:
				code = readString("Enter course code : ");
				course = db.getCourse(code);
				handleViewRatings(course);
				break;
			case 6:
				code = readString("Enter course code : ");
				course = db.getCourse(code);
				handleViewComments(course);
				break;
			case 7:
				break;
			default:
				System.out.println("Invalid option was chosen");
			}
		} while (choice != 7);
		db.save();
	}

	private void handleViewRatings(Course course) {
		if (course == null) {
			System.out.println("Course was not found");
			return;
		}
		if (!professor.getAssignedCourses().contains(course)) {
			System.out.println("Course has not been assigned");
			return;
		}
		for (Feedback<Integer> rating : course.getRatings()) {
			System.out.println(rating);
		}
	}

	private void handleViewComments(Course course) {
		if (course == null) {
			System.out.println("Course was not found");
			return;
		}
		if (!professor.getAssignedCourses().contains(course)) {
			System.out.println("Course has not been assigned");
			return;
		}
		for (Feedback<String> comment : course.getComments()) {
			System.out.println(comment);
		}
	}

	private void handleAssignGrade() {
		String code = readString("Enter course code : ");
		String email = readEmail();
		Grade grade = readGrade();
		Student student = db.getStudent(email);
		Course course = db.getCourse(code);
		professor.assignGrade(student, course, grade);
	}

	public void handleViewAssignedCourses() {
		for (Course course : professor.getAssignedCourses()) {
			System.out.println(course);
		}
	}

	public void handleViewEnrolledStudents(Course course) {
		if (course == null) {
			System.out.println("Course was not found");
			return;
		}
		if (!professor.getAssignedCourses().contains(course)) {
			System.out.println("Course has not been assigned");
			return;
		} else {
			for (Student student : course.getEnrolledStudents()) {
				view.displayEnrolledStudent(student.getName(), student.calculateCgpa(), student.getEmail());
			}
		}
	}

	public void handleUpdateCourse(Course course) {
		if (course == null) {
			System.out.println("Course was not found");
			return;
		}
		int choice, batchSize;
		String code;
		Course prerequisite;
		do {
			view.displayUpdateCourseMenu(course);
			choice = readInteger("Enter choice : ");
			switch (choice) {
			case 1:
				course.setDay(readDay());
				break;
			case 2:
				course.setTimings(readTiming());
				break;
			case 3:
				course.setCredits(readCredits());
				break;
			case 4:
				code = readString("Enter prereqisite code : ");
				prerequisite = db.getCourse(code);
				course.addPrerequisite(prerequisite);
				break;
			case 5:
				code = readString("Enter prereqisite code : ");
				prerequisite = db.getCourse(code);
				course.removePrerequisite(db.getCourse(code));
				break;
			case 6:
				batchSize = readInteger("Enter new batch size : ");
				course.setBatchSize(batchSize);
				break;
			case 7:
				String syllabus = readString("Enter new syllabus : ");
				course.setSyllabus(syllabus);
				break;
			case 8:
				break;
			default:
				System.out.println("Invalid option was chosen");
			}
		} while (choice != 8);
		db.save();
	}
}
