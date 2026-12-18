package com.college.database;

import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import com.college.model.Complaint;
import com.college.model.Course;
import com.college.model.Professor;
import com.college.model.Student;
import com.college.model.TeachingAssistant;

public class DatabaseConnector implements Serializable {
	private static final long serialVersionUID = 1L;
	private static DatabaseConnector instance;
	private Map<String, Student> students;
	private Map<String, Professor> professors;
	private Map<String, TeachingAssistant> teachingAssistants;
	private Map<String, Course> courses;
	private List<Complaint> pendingComplaints;
	private List<Complaint> resolvedComplaints;

	private DatabaseConnector() {
		students = new HashMap<String, Student>();
		professors = new HashMap<String, Professor>();
		teachingAssistants = new HashMap<String, TeachingAssistant>();
		courses = new HashMap<String, Course>();
		pendingComplaints = new LinkedList<Complaint>();
		resolvedComplaints = new LinkedList<Complaint>();
	}

	public static DatabaseConnector getInstance() {
		if (instance == null) {
			load();
			if (instance == null) {
				instance = new DatabaseConnector();
			}
		}
		return instance;
	}

	public List<Complaint> getResolvedComplaints() {
		return resolvedComplaints;
	}

	public void resolveComplaint(Complaint complaint) {
		if (complaint == null) {
			return;
		}
		if (pendingComplaints.contains(complaint)) {
			pendingComplaints.remove(complaint);
			resolvedComplaints.add(complaint);
		}
	}

	public Map<String, Student> getStudents() {
		return students;
	}

	public void addStudent(Student student) {
		students.put(student.getEmail(), student);
	}

	public Student getStudent(String email) {
		return students.get(email);
	}

	public Map<String, TeachingAssistant> getTeachingAssistants() {
		return teachingAssistants;
	}

	public TeachingAssistant getTeachingAssistant(String email) {
		return teachingAssistants.get(email);
	}

	public void addTeachingAssistant(TeachingAssistant ta) {
		teachingAssistants.put(ta.getEmail(), ta);
	}

	public Map<String, Professor> getProfessors() {
		return professors;
	}

	public Professor getProfessor(String email) {
		return professors.get(email);
	}

	public void addProfessor(Professor professor) {
		professors.put(professor.getEmail(), professor);
	}

	public Map<String, Course> getCourses() {
		return courses;
	}

	public void addCourse(Course course) {
		courses.put(course.getCode(), course);
	}

	public void removeCourse(Course course) {
		courses.remove(course.getCode());
	}

	public Course getCourse(String code) {
		return courses.get(code);
	}

	public List<Complaint> getPendingComplaints() {
		return pendingComplaints;
	}

	public Complaint getPendingComplaint() {
		if (pendingComplaints.isEmpty()) {
			return null;
		}
		return pendingComplaints.getFirst();
	}

	public void addComplaint(Complaint complaint) {
		if (complaint == null) {
			System.out.println("Invalid complaint was provided");
			return;
		}
		pendingComplaints.add(complaint);
	}

	public static void load() {
		File f = null;
		FileInputStream fis = null;
		ObjectInputStream ois = null;
		try {
			f = new File("database.ser");
			if (!f.exists()) {
				return;
			}
			fis = new FileInputStream(f);
			ois = new ObjectInputStream(fis);
			instance = (DatabaseConnector) ois.readObject();
		} catch (EOFException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		} finally {
			try {
				if (ois != null) {
					ois.close();
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	public void save() {
		File f = null;
		FileOutputStream fos = null;
		ObjectOutputStream oos = null;
		try {
			f = new File("database.ser");
			fos = new FileOutputStream(f);
			oos = new ObjectOutputStream(fos);
			oos.writeObject(instance);
			oos.flush();
		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			try {
				if (oos != null) {
					oos.close();
				}
				if (fos != null) {
					fos.close();
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
}
