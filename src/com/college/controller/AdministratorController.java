package com.college.controller;

import java.time.LocalTime;
import java.util.List;
import java.util.ListIterator;

import com.college.enums.Day;
import com.college.enums.Status;
import com.college.factory.CourseFactory;
import com.college.model.Administrator;
import com.college.model.Complaint;
import com.college.model.Course;
import com.college.model.Professor;
import com.college.model.Student;
import com.college.view.AdministratorView;

public class AdministratorController extends Controller {
	private Administrator admin;
	private AdministratorView view;
	private CourseFactory factory;

	public AdministratorController() {
		super();
		admin = Administrator.getInstance();
		view = new AdministratorView();
		factory = new CourseFactory();
	}

	public void run() {
		int choice;
		do {
			view.displayMenu();
			choice = readInteger("Enter choice : ");
			switch (choice) {
			case 1:
				handleViewCourses();
				break;
			case 2:
				handleAddCourse();
				break;
			case 3:
				handleDeleteCourse();
				break;
			case 4:
				handleViewStudents();
				break;
			case 5:
				handleViewProfessors();
				break;
			case 6:
				handleAssignProfessor();
				break;
			case 7:
				handleFilterComplaints(Status.PENDING);
				break;
			case 8:
				handleResolveComplaint();
				break;
			case 9:
				handleUpgradeSemester();
				break;
			case 10:
				break;
			default:
				System.out.println("Invalid option was chosen");
			}
		} while (choice != 10);
		db.save();
	}

	private void handleAddCourse() {
		int semester = readInteger("Enter semester : ");
		String code = null;
		while (code == null) {
			code = readString("Enter code : ");
			if (db.getCourses().containsKey(code)) {
				System.out.println("Course code must be unique");
				code = null;
			}
		}
		String title = readString("Enter title : ");
		int credits = readCredits();
		Day day = readDay();
		String location = readString("Enter location : ");
		int batchSize = readInteger("Enter batch size : ");
		LocalTime timing = readTiming();
		Course course = factory.createCourse(semester, code, title, credits, day, timing, location, batchSize);
		admin.addCourse(course);
	}

	private void handleDeleteCourse() {
		String code = readString("Enter code : ");
		Course course = db.getCourse(code);
		admin.deleteCourse(course);
		for (Professor professor : db.getProfessors().values()) {
			if (professor.getAssignedCourses().contains(course)) {
				professor.getAssignedCourses().remove(course);
			}
		}
		for (Student student : db.getStudents().values()) {
			if (student.getRegisteredCourses().contains(course)) {
				student.getRegisteredCourses().remove(course);
			}
			if (student.getCompletedCourses().contains(course)) {
				student.getCompletedCourses().remove(course);
			}
		}
	}

	private void handleAssignProfessor() {
		String code = readString("Enter course code : ");
		String email = readEmail();
		Course course = db.getCourse(code);
		Professor professor = db.getProfessor(email);
		admin.assignProfessor(professor, course);
	}

	private void handleResolveComplaint() {
		Complaint complaint = db.getPendingComplaint();
		String resolution = readString("Enter resolution : ");
		admin.resolveComplaint(complaint, resolution);
	}

	private void handleUpgradeSemester() {
		String email = readEmail();
		Student student = db.getStudent(email);
		admin.upgradeSemester(student);
	}

	public void handleViewCourses() {
		for (Course course : db.getCourses().values()) {
			System.out.println(course);
		}
	}

	public void handleViewStudents() {
		for (Student student : db.getStudents().values()) {
			System.out.println(student);
		}
	}

	public void handleViewProfessors() {
		for (Professor professor : db.getProfessors().values()) {
			System.out.println(professor);
		}
	}

	public void handleFilterComplaints(Status status) {
		if (status == Status.PENDING) {
			List<Complaint> complaints = db.getPendingComplaints();
			if (complaints.isEmpty()) {
				System.out.println("No pending complaints were found");
			}
			ListIterator<Complaint> iterator = complaints.listIterator(complaints.size());
			while (iterator.hasPrevious()) {
				System.out.println(iterator.previous());
			}
		} else if (status == Status.RESOLVED) {
			List<Complaint> complaints = db.getResolvedComplaints();
			if (complaints.isEmpty()) {
				System.out.println("No resolved complaints were found");
			}
			ListIterator<Complaint> iterator = complaints.listIterator(complaints.size());
			while (iterator.hasPrevious()) {
				System.out.println(iterator.previous());
			}
		}
	}
}
