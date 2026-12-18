package com.college.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import com.college.enums.Grade;
import com.college.exceptions.CourseFullException;
import com.college.exceptions.CreditLimitExceededException;
import com.college.exceptions.DuplicateCourseRegisteredException;
import com.college.exceptions.PrerequisitesNotFulfilledException;
import com.college.feedback.Feedback;

public class Student extends User implements Comparable<Student> {
	private static final long serialVersionUID = 1L;
	private int currentSemester;
	private Set<Course> registeredCourses, completedCourses;
	private Map<Integer, Map<Course, Grade>> grades;
	private List<Complaint> complaints;
	private static final int CREDIT_LIMIT = 20;

	public Student(String name, String email, String password) {
		super(name, email, password);
		currentSemester = 1;
		registeredCourses = new TreeSet<Course>();
		completedCourses = new HashSet<Course>();
		grades = new HashMap<Integer, Map<Course, Grade>>();
		grades.put(currentSemester, new HashMap<Course, Grade>());
		complaints = new ArrayList<Complaint>();
	}

	public int getCurrentSemester() {
		return currentSemester;
	}

	public void setCurrentSemester(int currentSemester) {
		this.currentSemester = currentSemester;
	}

	public Set<Course> getRegisteredCourses() {
		return registeredCourses;
	}

	public void registerCourse(Course course) throws CourseFullException, DuplicateCourseRegisteredException,
			PrerequisitesNotFulfilledException, CreditLimitExceededException {
		if (course == null) {
			System.out.println("Course was not found");
			return;
		}
		if (completedCourses.contains(course)) {
			throw new DuplicateCourseRegisteredException("Course has already been completed");
		}
		if (registeredCourses.contains(course)) {
			throw new DuplicateCourseRegisteredException("Student has already registered for this course");
		}
		if (course.getSemester() != currentSemester) {
			System.out.println("Course is not offered in the current semester");
			return;
		}
		if (!completedCourses.containsAll(course.getPrerequisites())) {
			throw new PrerequisitesNotFulfilledException("Student has not completed prerequisites");
		}
		if (getRegisteredCredits() + course.getCredits() > CREDIT_LIMIT) {
			throw new CreditLimitExceededException(
					"Student will exceed the credit limit by registering for this course");
		}
		if (course.getEnrolledStudents().size() >= course.getBatchSize()) {
			throw new CourseFullException("Course batch is full");
		}
		course.enrollStudent(this);
		registeredCourses.add(course);
	}

	public void dropCourse(Course course) {
		if (course == null) {
			System.out.println("Course was not found");
			return;
		}
		if (registeredCourses.contains(course)) {
			Map<Course, Grade> semesterGrades = grades.get(currentSemester);
			if (semesterGrades == null || !semesterGrades.containsKey(course)) {
				registeredCourses.remove(course);
				course.unenrollStudent(this);
			} else {
				System.out.println("Course cannot be dropped as grades have already been assigned");
			}
		} else {
			System.out.println("Student has not registered for this course");
		}
	}

	public Set<Course> getCompletedCourses() {
		return completedCourses;
	}

	public void completeCourse(Course course) {
		completedCourses.add(course);
		registeredCourses.remove(course);
		course.unenrollStudent(this);
	}

	public Map<Integer, Map<Course, Grade>> getGrades() {
		return grades;
	}

	public void addSemester(int semester) {
		grades.put(semester, new HashMap<Course, Grade>());
	}

	public void setGrade(int semester, Course course, Grade grade) {
		grades.computeIfAbsent(semester, k -> new HashMap<Course, Grade>()).put(course, grade);
	}

	public List<Complaint> getComplaints() {
		return complaints;
	}

	public int getRegisteredCredits() {
		int credits = 0;

		for (Course course : registeredCourses) {
			credits += course.getCredits();
		}
		return credits;
	}

	public double calculateSgpa(int semester) {

		Map<Course, Grade> courseGrades = grades.get(semester);
		if (courseGrades == null || courseGrades.isEmpty()) {
			return 0;
		}
		double totalPoints = 0;
		int totalCredits = 0;
		for (Map.Entry<Course, Grade> entry : courseGrades.entrySet()) {
			int credits = entry.getKey().getCredits();
			totalPoints += entry.getValue().getValue() * credits;
			totalCredits += credits;
		}
		if (totalCredits == 0) {
			return 0;
		}
		return totalPoints / (double) totalCredits;
	}

	public double calculateCgpa() {
		double totalPoints = 0;
		int totalCredits = 0;
		for (Map<Course, Grade> courseGrades : grades.values()) {
			for (Map.Entry<Course, Grade> entry : courseGrades.entrySet()) {
				int credits = entry.getKey().getCredits();
				totalPoints += entry.getValue().getValue() * credits;
				totalCredits += credits;
			}
		}
		if (totalCredits == 0) {
			return 0;
		}
		return totalPoints / (double) totalCredits;
	}

	public void submitComplaint(Complaint complaint) {
		if (complaint == null) {
			System.out.println("Invalid complaint was provided");
			return;
		}
		complaints.add(complaint);
	}

	public void submitRating(Course course, int rating) {
		if (course == null) {
			System.out.println("Course was not found");
			return;
		}
		if (!completedCourses.contains(course)) {
			System.out.println("Student has not completed this course");
			return;
		}
		if (rating >= 1 && rating <= 5) {
			course.addRating(new Feedback<Integer>(this, rating));
			System.out.println("Rating submitted successfully");
		} else {
			System.out.println("Rating can be only allowed on the scale of 1 to 5");
		}
	}

	public void submitComment(Course course, String comment) {
		if (course == null) {
			System.out.println("Course was not found");
			return;
		}
		if (!completedCourses.contains(course)) {
			System.out.println("Student has not completed this course");
			return;
		}
		if (comment != null && !comment.isBlank()) {
			course.addComment(new Feedback<String>(this, comment));
			System.out.println("Comment submitted successfully");
		}
	}

	@Override
	public String toString() {
		return "Name : " + getName() + " | Email : " + getEmail() + " | Semester : " + currentSemester
				+ " | Registered credits : " + getRegisteredCredits();
	}

	@Override
	public boolean equals(Object obj) {
		if (!(obj instanceof Student)) {
			return false;
		}
		Student student = (Student) obj;
		return getEmail().equals(student.getEmail());
	}

	@Override
	public int hashCode() {
		return getEmail().hashCode();
	}

	@Override
	public int compareTo(Student student) {
		return getName().compareTo(student.getName());
	}
}
