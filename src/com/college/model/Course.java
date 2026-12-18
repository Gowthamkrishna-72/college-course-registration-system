package com.college.model;

import java.io.Serializable;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import com.college.enums.Day;
import com.college.feedback.Feedback;

public class Course implements Serializable, Comparable<Course> {
	private static final long serialVersionUID = 1L;
	private String code, title, location, syllabus;
	private Professor professor;
	private int credits, semester, batchSize;
	private List<Course> prerequisites;
	private Day day;
	private Set<Student> enrolledStudents;
	private Set<TeachingAssistant> teachingAssistants;
	private LocalTime timings;
	private List<Feedback<Integer>> ratings;
	private List<Feedback<String>> comments;

	public Course(int semester, String code, String title, int credits, Day day, LocalTime timings, String location,
			int batchSize) {
		this.semester = semester;
		this.code = code;
		this.title = title;
		this.credits = credits;
		this.day = day;
		this.timings = timings;
		this.location = location;
		this.batchSize = batchSize;
		this.professor = null;
		this.prerequisites = new ArrayList<Course>();
		this.enrolledStudents = new TreeSet<Student>(new CgpaComparator());
		this.teachingAssistants = new HashSet<TeachingAssistant>();
		this.syllabus = "NA";
		this.ratings = new ArrayList<Feedback<Integer>>();
		this.comments = new ArrayList<Feedback<String>>();
	}

	public List<Feedback<Integer>> getRatings() {
		return ratings;
	}

	public List<Feedback<String>> getComments() {
		return comments;
	}

	public void addRating(Feedback<Integer> rating) {
		if (rating != null) {
			ratings.add(rating);
		}
	}

	public void addComment(Feedback<String> comment) {
		if (comment != null) {
			comments.add(comment);
		}
	}

	public LocalTime getTimings() {
		return timings;
	}

	public void setTimings(LocalTime timings) {
		this.timings = timings;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public Professor getProfessor() {
		return professor;
	}

	public void setProfessor(Professor professor) {
		this.professor = professor;
	}

	public int getCredits() {
		return credits;
	}

	public void setCredits(int credits) {
		this.credits = credits;
	}

	public int getSemester() {
		return semester;
	}

	public void setSemester(int semester) {
		this.semester = semester;
	}

	public int getBatchSize() {
		return batchSize;
	}

	public void setBatchSize(int batchSize) {
		this.batchSize = batchSize;
	}

	public List<Course> getPrerequisites() {
		return prerequisites;
	}

	public void addPrerequisite(Course prerequisite) {
		if (prerequisite == null || prerequisite == this) {
			System.out.println("Invalid prerequisite was provided");
			return;
		}
		if (prerequisites.contains(prerequisite)) {
			System.out.println("Prerequisite has already been added to this course");
			return;
		}
		prerequisites.add(prerequisite);
	}

	public void removePrerequisite(Course prerequisite) {
		if (prerequisite == null) {
			System.out.println("Course was not found");
			return;
		}
		prerequisites.remove(prerequisite);
	}

	public Day getDay() {
		return day;
	}

	public void setDay(Day day) {
		this.day = day;
	}

	public String getSyllabus() {
		return syllabus;
	}

	public void setSyllabus(String syllabus) {
		this.syllabus = syllabus;
	}

	public Set<Student> getEnrolledStudents() {
		return enrolledStudents;
	}

	public void enrollStudent(Student student) {
		if (student == null) {
			return;
		}
		enrolledStudents.add(student);
	}

	public void unenrollStudent(Student student) {
		if (student == null) {
			return;
		}
		enrolledStudents.remove(student);
	}

	public Set<TeachingAssistant> getTeachingAssistants() {
		if (teachingAssistants == null) {
			teachingAssistants = new HashSet<TeachingAssistant>();
		}
		return teachingAssistants;
	}

	public void appointTeachingAssistant(TeachingAssistant ta) {
		if (ta == null) {
			return;
		}
		getTeachingAssistants().add(ta);
	}

	public boolean isTeachingAssistant(TeachingAssistant ta) {
		return ta != null && getTeachingAssistants().contains(ta);
	}

	@Override
	public String toString() {
		String professorName = professor != null ? professor.getName() : "NA";
		return "Code : " + code + " | Title : " + title + " | Credits : " + credits + " | Day : " + day
				+ " | Timings : " + timings + " | Location : " + location + " | Professor : " + professorName
				+ " | Semester : " + semester + " | Enrolled students : " + enrolledStudents.size() + "/" + batchSize
				+ " | Syllabus : " + syllabus;
	}

	@Override
	public int hashCode() {
		return code.hashCode();
	}

	@Override
	public boolean equals(Object obj) {
		if (!(obj instanceof Course)) {
			return false;
		}
		Course course = (Course) obj;
		return code.equals(course.code);
	}

	@Override
	public int compareTo(Course course) {
		int compare = day.getValue() - course.getDay().getValue();
		if (compare == 0) {
			compare = timings.compareTo(course.getTimings());
		}
		if (compare == 0) {
			return code.compareTo(course.getCode());
		}
		return compare;
	}
}
