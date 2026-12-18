package com.college;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.Set;
import java.util.TreeSet;

import com.college.config.AppConfig;
import com.college.database.DatabaseConnector;
import com.college.enums.Day;
import com.college.enums.Grade;
import com.college.enums.Role;
import com.college.exceptions.CourseFullException;
import com.college.exceptions.CreditLimitExceededException;
import com.college.exceptions.DuplicateCourseRegisteredException;
import com.college.exceptions.PrerequisitesNotFulfilledException;
import com.college.factory.CourseFactory;
import com.college.factory.UserFactory;
import com.college.model.Administrator;
import com.college.model.CgpaComparator;
import com.college.model.Complaint;
import com.college.model.Course;
import com.college.model.Professor;
import com.college.model.Student;
import com.college.model.TeachingAssistant;
import com.college.security.PasswordUtil;

/**
 * Standalone unit and integration test runner for the College Course Registration System.
 */
public class TestRunner {
	private static int passed = 0;
	private static int failed = 0;

	public static void main(String[] args) {
		runTest("PasswordUtil hashing & verification", TestRunner::testPasswordUtil);
		runTest("PasswordUtil strength validation", TestRunner::testPasswordStrength);
		runTest("Course TreeSet tie-breaking", TestRunner::testCourseCompareTo);
		runTest("CgpaComparator TreeSet tie-breaking", TestRunner::testCgpaComparator);
		runTest("Student registration, credit limit & prerequisites", TestRunner::testStudentRegistration);
		runTest("Student dropCourse null-safe semester grades", TestRunner::testDropCourseNullSafe);
		runTest("Professor grading & Administrator semester upgrade", TestRunner::testGradingAndSemesterUpgrade);
		runTest("DatabaseConnector isolated save & load round-trip", TestRunner::testDatabasePersistence);
		runTest("AppConfig defaults & bounds", TestRunner::testAppConfig);
		runTest("TeachingAssistant appointment & grading", TestRunner::testTeachingAssistantWorkflow);
		runTest("DatabaseConnector case-insensitive email lookup", TestRunner::testCaseInsensitiveEmailLookup);

		System.out.println("\n=== Test Summary ===");
		System.out.println("Passed: " + passed);
		System.out.println("Failed: " + failed);
		if (failed > 0) {
			System.exit(1);
		}
	}

	private static void runTest(String name, ThrowingRunnable test) {
		try {
			test.run();
			passed++;
			System.out.println("[PASS] " + name);
		} catch (Throwable t) {
			failed++;
			System.out.println("[FAIL] " + name + " -> " + t.getMessage());
		}
	}

	private static void assertTrue(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}

	private static void assertEquals(Object expected, Object actual, String message) {
		if (expected == null ? actual != null : !expected.equals(actual)) {
			throw new AssertionError(message + " (expected=" + expected + ", actual=" + actual + ")");
		}
	}

	private static void testPasswordUtil() {
		String hash1 = PasswordUtil.hashPassword("SecurePass1");
		String hash2 = PasswordUtil.hashPassword("SecurePass1");
		assertTrue(PasswordUtil.isHashed(hash1), "Hash should have PBKDF2 prefix");
		assertTrue(!hash1.equals(hash2), "Unique salts must produce different hashes");
		assertTrue(PasswordUtil.verifyPassword("SecurePass1", hash1), "Correct password must verify");
		assertTrue(!PasswordUtil.verifyPassword("WrongPass1", hash1), "Wrong password must fail");
		assertTrue(PasswordUtil.verifyPassword("legacy123", "legacy123"), "Legacy plaintext fallback should verify");
	}

	private static void testPasswordStrength() {
		assertTrue(PasswordUtil.validatePasswordStrength("short1") != null, "Under 8 chars should fail");
		assertTrue(PasswordUtil.validatePasswordStrength("onlyletters") != null, "Missing digit should fail");
		assertTrue(PasswordUtil.validatePasswordStrength("12345678") != null, "Missing letter should fail");
		assertTrue(PasswordUtil.validatePasswordStrength("ValidPass1") == null, "Valid password should pass");
	}

	private static void testCourseCompareTo() {
		Course c1 = new Course(1, "CS101", "Intro to CS", 4, Day.MONDAY, LocalTime.of(9, 0), "L1", 30);
		Course c2 = new Course(1, "MA101", "Calculus", 4, Day.MONDAY, LocalTime.of(9, 0), "L2", 30);
		Set<Course> set = new TreeSet<>();
		set.add(c1);
		set.add(c2);
		assertEquals(2, set.size(), "Two courses at same day/time with different codes must both fit in TreeSet");
	}

	private static void testCgpaComparator() {
		Student s1 = new Student("Alice", "alice1@svnit.ac.in", "hash");
		Student s2 = new Student("Alice", "alice2@svnit.ac.in", "hash");
		Set<Student> enrolled = new TreeSet<>(new CgpaComparator());
		enrolled.add(s1);
		enrolled.add(s2);
		assertEquals(2, enrolled.size(), "Two students with same CGPA and name must both fit in TreeSet");
	}

	private static void testStudentRegistration() throws Exception {
		UserFactory uf = new UserFactory();
		CourseFactory cf = new CourseFactory();
		Student s = (Student) uf.getUser(Role.STUDENT, "Bob", "bob@svnit.ac.in", "Password123");
		assertTrue(PasswordUtil.isHashed(s.getPassword()), "UserFactory must store hashed passwords");

		Course prereq = cf.createCourse(1, "CS100", "Basics", 4, Day.MONDAY, LocalTime.of(8, 0), "R1", 1);
		Course advanced = cf.createCourse(1, "CS200", "Advanced", 4, Day.TUESDAY, LocalTime.of(10, 0), "R2", 5);
		advanced.addPrerequisite(prereq);

		boolean prereqFailed = false;
		try {
			s.registerCourse(advanced);
		} catch (PrerequisitesNotFulfilledException e) {
			prereqFailed = true;
		}
		assertTrue(prereqFailed, "Should reject registration when prerequisites are missing");

		s.registerCourse(prereq);
		boolean dupFailed = false;
		try {
			s.registerCourse(prereq);
		} catch (DuplicateCourseRegisteredException e) {
			dupFailed = true;
		}
		assertTrue(dupFailed, "Should reject duplicate course registration");

		Student s2 = (Student) uf.getUser(Role.STUDENT, "Carol", "carol@svnit.ac.in", "Password123");
		boolean fullFailed = false;
		try {
			s2.registerCourse(prereq);
		} catch (CourseFullException e) {
			fullFailed = true;
		}
		assertTrue(fullFailed, "Should reject registration when batch is full");

		// Credit limit test (limit = 20)
		for (int i = 1; i <= 4; i++) {
			s.registerCourse(cf.createCourse(1, "CR" + i, "Course " + i, 4, Day.WEDNESDAY, LocalTime.of(8 + i, 0), "R", 10));
		}
		boolean creditFailed = false;
		try {
			s.registerCourse(cf.createCourse(1, "CR5", "Course 5", 4, Day.THURSDAY, LocalTime.of(9, 0), "R", 10));
		} catch (CreditLimitExceededException e) {
			creditFailed = true;
		}
		assertTrue(creditFailed, "Should enforce 20-credit limit");
	}

	private static void testDropCourseNullSafe() throws Exception {
		Student s = new Student("Dave", "dave@svnit.ac.in", PasswordUtil.hashPassword("Password123"));
		Course c = new Course(1, "CS101", "Intro", 4, Day.FRIDAY, LocalTime.of(11, 0), "L1", 10);
		s.registerCourse(c);
		s.getGrades().remove(1); // Simulate missing semester grade map
		s.dropCourse(c);
		assertEquals(0, s.getRegisteredCourses().size(), "Drop course must succeed safely even if grade map is absent");
	}

	private static void testGradingAndSemesterUpgrade() throws Exception {
		Professor prof = new Professor("Dr. Rao", "rao@svnit.ac.in", PasswordUtil.hashPassword("Password123"));
		Student s = new Student("Eve", "eve@svnit.ac.in", PasswordUtil.hashPassword("Password123"));
		Course c = new Course(1, "CS301", "Algorithms", 4, Day.MONDAY, LocalTime.of(14, 0), "L3", 30);

		Administrator admin = Administrator.getInstance();
		admin.assignProfessor(prof, c);
		s.registerCourse(c);

		// Upgrade before grades should not crash with NPE
		s.getGrades().remove(1);
		admin.upgradeSemester(s);
		assertEquals(1, s.getCurrentSemester(), "Semester must not upgrade when grades are missing");

		prof.assignGrade(s, c, Grade.AA);
		assertEquals(10.0, s.calculateCgpa(), "AA grade should yield 10.0 CGPA");
		assertTrue(s.getCompletedCourses().contains(c), "Passing grade should mark course completed");

		// Re-registering completed course must be blocked
		boolean alreadyCompleted = false;
		try {
			s.registerCourse(c);
		} catch (DuplicateCourseRegisteredException e) {
			alreadyCompleted = true;
		}
		assertTrue(alreadyCompleted, "Completed course cannot be registered again");

		Complaint comp = new Complaint("Schedule clash", s);
		s.submitComplaint(comp);
		assertEquals(1, s.getComplaints().size(), "Complaint should be recorded");
	}

	private static void testDatabasePersistence() throws Exception {
		Path tempDir = Files.createTempDirectory("oops-test-db-");
		Path dbFile = tempDir.resolve("test-database.ser");
		try {
			DatabaseConnector.setDatabasePathForTesting(dbFile.toString());
			DatabaseConnector db = DatabaseConnector.getInstance();
			Student s = new Student("Test User", "test@svnit.ac.in", PasswordUtil.hashPassword("Password123"));
			db.addStudent(s);
			db.save();
			assertTrue(Files.exists(dbFile), "Database file must be created in temp test path");

			DatabaseConnector.setDatabasePathForTesting(dbFile.toString());
			DatabaseConnector reloaded = DatabaseConnector.getInstance();
			assertTrue(reloaded.getStudent("test@svnit.ac.in") != null, "Reloaded DB must contain saved student");
		} finally {
			DatabaseConnector.resetForTesting();
			Files.deleteIfExists(dbFile);
			Files.deleteIfExists(tempDir);
		}
	}

	private static void testAppConfig() {
		assertTrue(AppConfig.getMaxLoginAttempts() > 0, "Max login attempts must be positive");
		assertTrue(AppConfig.getLockoutSeconds() > 0, "Lockout seconds must be positive");
	}

	private static void testTeachingAssistantWorkflow() throws Exception {
		Professor prof = new Professor("Dr. Mehta", "mehta@svnit.ac.in", PasswordUtil.hashPassword("Password123"));
		TeachingAssistant ta = new TeachingAssistant("TA Raj", "raj@svnit.ac.in", PasswordUtil.hashPassword("Password123"));
		Student student = new Student("Stu Neha", "neha@svnit.ac.in", PasswordUtil.hashPassword("Password123"));
		Course course = new Course(1, "CS205", "Data Structures", 4, Day.TUESDAY, LocalTime.of(10, 0), "L2", 30);

		Administrator.getInstance().assignProfessor(prof, course);
		student.registerCourse(course);

		// Unappointed TA cannot assign grade
		ta.assignGrade(student, course, Grade.AB);
		assertTrue(!student.getCompletedCourses().contains(course), "Unappointed TA must not be able to grade");

		// Appoint TA and assign grade
		prof.appointTeachingAssistant(ta, course);
		assertTrue(course.isTeachingAssistant(ta), "TA should be recorded on course");
		ta.assignGrade(student, course, Grade.AB);
		assertTrue(student.getCompletedCourses().contains(course), "Appointed TA should be able to assign passing grade");
		assertEquals(9.0, student.calculateCgpa(), "AB grade should yield 9.0 CGPA");
	}

	private static void testCaseInsensitiveEmailLookup() throws Exception {
		Path tempDir = Files.createTempDirectory("oops-test-ci-");
		Path dbFile = tempDir.resolve("test-ci.ser");
		try {
			DatabaseConnector.setDatabasePathForTesting(dbFile.toString());
			DatabaseConnector db = DatabaseConnector.getInstance();
			Student s = new Student("Mixed Case", "Mixed.User@svnit.ac.in", PasswordUtil.hashPassword("Password123"));
			db.addStudent(s);
			assertTrue(db.getStudent("mixed.user@svnit.ac.in") != null, "Lookup must be case-insensitive");
			assertTrue(db.isEmailRegistered("MIXED.USER@SVNIT.AC.IN"), "isEmailRegistered must be case-insensitive");
		} finally {
			DatabaseConnector.resetForTesting();
			Files.deleteIfExists(dbFile);
			Files.deleteIfExists(tempDir);
		}
	}

	@FunctionalInterface
	private interface ThrowingRunnable {
		void run() throws Exception;
	}
}
