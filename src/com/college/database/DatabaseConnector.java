package com.college.database;

import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import com.college.config.AppConfig;
import com.college.model.Complaint;
import com.college.model.Course;
import com.college.model.Professor;
import com.college.model.Student;
import com.college.model.TeachingAssistant;
import com.college.util.AppLogger;

public class DatabaseConnector implements Serializable {
	private static final long serialVersionUID = 1L;
	private static DatabaseConnector instance;
	private static String databasePathOverride = null;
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
		if (email == null) {
			return null;
		}
		Student direct = students.get(email);
		if (direct != null) {
			return direct;
		}
		for (Map.Entry<String, Student> entry : students.entrySet()) {
			if (entry.getKey().equalsIgnoreCase(email)) {
				return entry.getValue();
			}
		}
		return null;
	}

	public Map<String, TeachingAssistant> getTeachingAssistants() {
		return teachingAssistants;
	}

	public TeachingAssistant getTeachingAssistant(String email) {
		if (email == null) {
			return null;
		}
		TeachingAssistant direct = teachingAssistants.get(email);
		if (direct != null) {
			return direct;
		}
		for (Map.Entry<String, TeachingAssistant> entry : teachingAssistants.entrySet()) {
			if (entry.getKey().equalsIgnoreCase(email)) {
				return entry.getValue();
			}
		}
		return null;
	}

	public void addTeachingAssistant(TeachingAssistant ta) {
		teachingAssistants.put(ta.getEmail(), ta);
	}

	public Map<String, Professor> getProfessors() {
		return professors;
	}

	public Professor getProfessor(String email) {
		if (email == null) {
			return null;
		}
		Professor direct = professors.get(email);
		if (direct != null) {
			return direct;
		}
		for (Map.Entry<String, Professor> entry : professors.entrySet()) {
			if (entry.getKey().equalsIgnoreCase(email)) {
				return entry.getValue();
			}
		}
		return null;
	}

	public boolean isEmailRegistered(String email) {
		return getStudent(email) != null || getProfessor(email) != null || getTeachingAssistant(email) != null;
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

	private static String resolveDatabasePath() {
		if (databasePathOverride != null && !databasePathOverride.isBlank()) {
			return databasePathOverride;
		}
		return AppConfig.getDatabasePath();
	}

	public static synchronized void setDatabasePathForTesting(String path) {
		databasePathOverride = path;
		instance = null;
	}

	public static synchronized void resetForTesting() {
		instance = null;
		databasePathOverride = null;
	}

	public static void load() {
		File f = new File(resolveDatabasePath());
		if (!f.exists()) {
			return;
		}
		try (FileInputStream fis = new FileInputStream(f);
				ObjectInputStream ois = new ObjectInputStream(fis)) {
			instance = (DatabaseConnector) ois.readObject();
		} catch (EOFException e) {
			AppLogger.warn("Database file is empty or truncated; starting with fresh state.");
		} catch (IOException | ClassNotFoundException e) {
			AppLogger.error("Failed to load database from " + f.getPath(), e);
			System.out.println("Warning: Could not load existing database. Starting with a fresh session.");
		}
	}

	public void save() {
		Path target = Paths.get(resolveDatabasePath()).toAbsolutePath();
		Path parent = target.getParent();
		try {
			if (parent != null && !Files.exists(parent)) {
				Files.createDirectories(parent);
			}
			Path tempFile = Files.createTempFile(parent != null ? parent : Paths.get("."), "db-", ".tmp");
			try (FileOutputStream fos = new FileOutputStream(tempFile.toFile());
					ObjectOutputStream oos = new ObjectOutputStream(fos)) {
				oos.writeObject(instance);
				oos.flush();
			}
			try {
				Files.move(tempFile, target, StandardCopyOption.REPLACE_EXISTING,
						StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(tempFile, target, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException e) {
			AppLogger.error("Failed to save database to " + target, e);
			System.out.println("Error: Could not save data. Please check file permissions.");
		}
	}
}
