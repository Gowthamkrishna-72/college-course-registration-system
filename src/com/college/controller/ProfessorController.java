package com.college.controller;

import com.college.enums.Grade;
import com.college.feedback.Feedback;
import com.college.model.Course;
import com.college.model.Professor;
import com.college.model.Student;
import com.college.model.TeachingAssistant;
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
				handleAppointTeachingAssistant();
				break;
			case 8:
				break;
			default:
				System.out.println("Invalid option was chosen");
			}
		} while (choice != 8);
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
		if (course.getRatings().isEmpty()) {
			System.out.println("No ratings available for this course");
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
		if (course.getComments().isEmpty()) {
			System.out.println("No comments available for this course");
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

	private void handleAppointTeachingAssistant() {
		String code = readString("Enter course code : ");
		Course course = db.getCourse(code);
		if (course == null) {
			System.out.println("Course was not found");
			return;
		}
		String email = readEmail();
		TeachingAssistant ta = db.getTeachingAssistant(email);
		if (ta == null) {
			System.out.println("Teaching assistant was not found");
			return;
		}
		professor.appointTeachingAssistant(ta, course);
	}

	public void handleViewAssignedCourses() {
		if (professor.getAssignedCourses().isEmpty()) {
			System.out.println("No courses assigned");
			return;
		}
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
		}
		if (course.getEnrolledStudents().isEmpty()) {
			System.out.println("No students enrolled in this course");
			return;
		}
		for (Student student : course.getEnrolledStudents()) {
			view.displayEnrolledStudent(student.getName(), student.calculateCgpa(), student.getEmail());
		}
	}

	public void handleUpdateCourse(Course course) {
		if (course == null) {
			System.out.println("Course was not found");
			return;
		}
		if (!professor.getAssignedCourses().contains(course)) {
			System.out.println("Course has not been assigned");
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
				batchSize = readBatchSize();
				if (batchSize < course.getEnrolledStudents().size()) {
					System.out.println("Batch size cannot be smaller than current enrollment ("
							+ course.getEnrolledStudents().size() + ")");
				} else {
					course.setBatchSize(batchSize);
				}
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
