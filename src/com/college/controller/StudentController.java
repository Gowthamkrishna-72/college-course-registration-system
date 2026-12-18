package com.college.controller;

import java.util.List;
import java.util.ListIterator;
import java.util.Set;

import com.college.exceptions.CourseFullException;
import com.college.exceptions.CreditLimitExceededException;
import com.college.exceptions.DuplicateCourseRegisteredException;
import com.college.exceptions.PrerequisitesNotFulfilledException;
import com.college.model.Complaint;
import com.college.model.Course;
import com.college.model.Professor;
import com.college.model.Student;
import com.college.view.StudentView;

public class StudentController extends Controller 
{
	private Student student;
	private StudentView view;

	public StudentController(Student student) 
	{
		super();
		this.student = student;
		this.view = new StudentView();
	}

	public void run() 
	{
		int choice;
		do {
			view.displayMenu();
			choice = readInteger("Enter choice : ");
			switch (choice) 
			{
			case 1:
				handleViewAvailableCourses();
				break;
			case 2:
				handleRegisterCourse();
				break;
			case 3:
				handleViewSchedule();
				break;
			case 4:
				handleCheckCgpa();
				break;
			case 5:
				handleCheckSgpa();
				break;
			case 6:
				handleDropCourse();
				break;
			case 7:
				handleSubmitComplaint();
				break;
			case 8:
				handleViewComplaints();
				break;
			case 9:
				handleSubmitRating();
				break;
			case 10:
				handleSubmitComment();
				break;
			case 11:
				handleViewPrerequisites();
				break;
			case 12:
				break;
			default:
				System.out.println("Invalid option was chosen");
			}
		} while (choice != 12);
		db.save();
	}

	private void handleViewPrerequisites() 
	{
		String code = readString("Enter course code : ");
		Course course = db.getCourse(code);
		viewPrerequisites(course);
	}

	private void handleSubmitRating() {
		String code = readString("Enter course code : ");
		Course course = db.getCourse(code);
		if (course == null) {
			System.out.println("Course was not found");
			return;
		}
		int rating = readInteger("Enter rating (1 to 5) : ");
		if (rating >= 1 && rating <= 5) {
			student.submitRating(course, rating);
		} else {
			System.out.println("Invalid rating was provided");
		}
	}

	private void handleSubmitComment() {
		String code = readString("Enter course code : ");
		Course course = db.getCourse(code);
		if (course == null) {
			System.out.println("Course was not found");
			return;
		}
		String comment = readString("Enter comment : ");
		student.submitComment(course, comment);
	}

	private void handleRegisterCourse() 
	{
		String code = readString("Enter course code : ");
		Course course = db.getCourse(code);
		try {
			student.registerCourse(course);
		} catch (CourseFullException e) {
			System.out.println(e.getMessage());
		} catch (DuplicateCourseRegisteredException e) {
			System.out.println(e.getMessage());
		} catch (PrerequisitesNotFulfilledException e) {
			System.out.println(e.getMessage());
		} catch (CreditLimitExceededException e) {
			System.out.println(e.getMessage());
		}
	}

	private void handleDropCourse() {
		String code = readString("Enter course code : ");
		Course course = db.getCourse(code);
		student.dropCourse(course);
	}

	private void handleSubmitComplaint() {
		String description = readString("Enter description : ");
		Complaint complaint = new Complaint(description, student);
		student.submitComplaint(complaint);
		db.addComplaint(complaint);
		System.out.println("Complaint has been successfully submitted");
	}

	private void handleCheckSgpa() {
		int semester = readInteger("Enter semester : ");
		System.out.printf("SGPA: %.2f%n", student.calculateSgpa(semester));
	}

	private void handleCheckCgpa() {
		System.out.printf("CGPA: %.2f%n", student.calculateCgpa());
	}

	public void handleViewAvailableCourses() {
		boolean found = false;
		for (Course course : db.getCourses().values()) {
			if (course.getSemester() == student.getCurrentSemester()) {
				System.out.println(course);
				found = true;
			}
		}
		if (!found) {
			System.out.println("No courses available for semester " + student.getCurrentSemester());
		}
	}

	public void handleViewSchedule() {
		Set<Course> courses = student.getRegisteredCourses();
		if (courses.isEmpty()) {
			System.out.println("Student has not registered for any course in this semester");
			return;
		}
		System.out.printf("%-12s | %-10s | %-8s | %-20s | %-25s\n", "Day", "Timing", "Code", "Title", "Professor");
		for (Course course : courses) {
			Professor professor = course.getProfessor();
			String professorName = (professor != null) ? professor.getName() : "NA";
			System.out.println(String.format("%-12s | %-10s | %-8s | %-20s | %-25s", course.getDay(),
					course.getTimings(), course.getCode(), course.getTitle(), professorName));
		}
	}

	public void viewPrerequisites(Course course) {
		if (course == null) {
			System.out.println("Course was not found");
			return;
		}
		if (course.getPrerequisites().isEmpty()) {
			System.out.println("No prerequisites for " + course.getCode());
			return;
		}
		for (Course prerequisite : course.getPrerequisites()) {
			System.out.println(prerequisite);
		}
	}

	public void handleViewComplaints() {
		List<Complaint> complaints = student.getComplaints();
		if (complaints.isEmpty()) {
			System.out.println("No complaints have been submitted");
			return;
		}
		ListIterator<Complaint> iterator = complaints.listIterator(complaints.size());
		while (iterator.hasPrevious()) {
			System.out.println(iterator.previous());
		}
	}
}
