package com.college.model;

import java.util.Map;
import java.util.Set;

import com.college.config.AppConfig;
import com.college.database.DatabaseConnector;
import com.college.enums.Grade;
import com.college.enums.Status;

public class Administrator extends User {
	private static final long serialVersionUID = 1L;

	private static Administrator instance;

	private Administrator() {
		super("admin", AppConfig.getAdminEmail(), AppConfig.getAdminPasswordHash());
	}

	public static Administrator getInstance() {
		if (instance == null) {
			instance = new Administrator();
		}
		return instance;
	}

	public void addCourse(Course course) {
		if (course == null) {
			System.out.println("Invalid course was provided");
			return;
		}
		DatabaseConnector.getInstance().addCourse(course);
		System.out.println("Course has been successfully added");
	}

	public void deleteCourse(Course course) {
		if (course == null) {
			System.out.println("Course was not found");
			return;
		}
		DatabaseConnector.getInstance().removeCourse(course);
		System.out.println("Course has been successfully deleted");
	}

	public void assignProfessor(Professor professor, Course course) {
		if (professor == null || course == null) {
			System.out.println("Invalid course or professor was provided");
			return;
		}
		course.setProfessor(professor);
		if (!professor.getAssignedCourses().contains(course)) {
			professor.getAssignedCourses().add(course);
		}
		System.out.println("Professor has been successfully assigned to this course");
	}

	public void resolveComplaint(Complaint complaint, String resolution) {
		if (complaint == null) {
			System.out.println("Complaint was not found");
			return;
		}
		if (complaint.getStatus() == Status.PENDING) {
			complaint.setResolution(resolution);
			complaint.setStatus(Status.RESOLVED);
			DatabaseConnector.getInstance().resolveComplaint(complaint);
			System.out.println("Complaint has been successfully resolved");
		}
	}

	public void upgradeSemester(Student student) {
		if (student == null) {
			System.out.println("Student was not found");
			return;
		}
		if (student.getRegisteredCourses().isEmpty()) {
			System.out.println("Student has not registered for this semester");
			return;
		}
		int semester = student.getCurrentSemester();
		Map<Course, Grade> currentGrades = student.getGrades().get(semester);
		if (currentGrades == null) {
			System.out.println("Grades have not been assigned for this semester");
			return;
		}
		Set<Course> registeredCourses = student.getRegisteredCourses();
		if (!currentGrades.keySet().containsAll(registeredCourses)) {
			System.out.println("Grades have not been assigned for all the registered courses");
			return;
		}
		registeredCourses.clear();
		int upgradedSemester = semester + 1;
		student.setCurrentSemester(upgradedSemester);
		if (!student.getGrades().containsKey(upgradedSemester)) {
			student.addSemester(upgradedSemester);
		}
		System.out.println("Student has been successfully upgraded to the next semester");
	}
}
