package com.college.controller;

import java.time.Instant;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;

import com.college.config.AppConfig;
import com.college.database.DatabaseConnector;
import com.college.enums.Day;
import com.college.enums.Grade;
import com.college.enums.Role;
import com.college.exceptions.InvalidLogInException;
import com.college.exceptions.UserAlreadyExistsException;
import com.college.factory.UserFactory;
import com.college.model.Administrator;
import com.college.model.Professor;
import com.college.model.Student;
import com.college.model.TeachingAssistant;
import com.college.model.User;
import com.college.security.PasswordUtil;
import com.college.util.AppLogger;

public class Controller 
{
	private static final Scanner SHARED_INPUT = new Scanner(System.in);
	private static final Map<String, Integer> FAILED_ATTEMPTS = new HashMap<>();
	private static final Map<String, Instant> LOCKOUT_UNTIL = new HashMap<>();

	protected Scanner input;
	protected DatabaseConnector db;

	public Controller() 
	{
		input = SHARED_INPUT;
		db = DatabaseConnector.getInstance();
	}

	protected int readInteger(String prompt) 
	{
		while (true) 
		{
			try 
			{
				System.out.println(prompt);
				return Integer.parseInt(input.nextLine().trim());
			} 
			catch (NumberFormatException e) 
			{
				System.out.println("Invalid number was provided. Please enter an integer.");
			}
			catch (NoSuchElementException e)
			{
				throw new IllegalStateException("Input stream closed.", e);
			}
		}
	}

	public String readString(String prompt) 
	{
		String s = null;
		while (s == null) 
		{
			System.out.println(prompt);
			s = input.nextLine();
			if (s.isBlank()) 
			{
				// !s.trim().isEmpty() // !s.trim().length() == 0
				System.out.println("Input is required");
				s = null;
			}
		}
		return s;
	}

	public String readEmail() 
	{
		String email = null;
		while (email == null) 
		{
			email = readString("Enter email : ").trim().toLowerCase();
			if (!email.matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")) 
			{
				System.out.println("Invalid email was provided");
				email = null;
			}
		}
		return email;
	}

	public Day readDay() 
	{
		while (true) 
		{
			System.out.println("(1) Monday, (2) Tuesday, (3) Wednesday, (4) Thursday, (5) Friday, (6) Saturday");
			int timings = readInteger("Choose a day : ");
			switch (timings) 
			{
			case 1:
				return Day.MONDAY;
			case 2:
				return Day.TUESDAY;
			case 3:
				return Day.WEDNESDAY;
			case 4:
				return Day.THURSDAY;
			case 5:
				return Day.FRIDAY;
			case 6:
				return Day.SATURDAY;
			default:
				System.out.println("Invalid day was chosen");
			}
		}
	}

	public LocalTime readTiming() {

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
		LocalTime time = null;
		while (time == null) {
			String timings = readString("Enter time (hh:mm) (24 hour format) : ");
			try {
				time = LocalTime.parse(timings, formatter);
			} catch (DateTimeParseException e) {
				System.out.println("Invalid time format. Please use HH:mm (e.g., 09:30).");
			}
		}
		return time;
	}

	public Grade readGrade() {
		Grade grade = null;
		while (grade == null) {
			String courseGrade = readString("Enter grade (AA, AB, BB, BC, CC, CD, DD, FF) : ");
			try {
				grade = Grade.valueOf(courseGrade.trim().toUpperCase());
			} catch (IllegalArgumentException ex) {
				System.out.println("Invalid grade. Allowed values: AA, AB, BB, BC, CC, CD, DD, FF.");
			}
		}
		return grade;
	}

	public int readCredits() {
		int credits;
		while (true) {
			credits = readInteger("Enter credits (2 or 4) : ");
			if (credits == 2 || credits == 4) {
				return credits;
			}
			System.out.println("Credits must be either 2 or 4.");
		}
	}

	public int readBatchSize() {
		int batchSize;
		while (true) {
			batchSize = readInteger("Enter batch size : ");
			if (batchSize > 0) {
				return batchSize;
			} else {
				System.out.println("Invalid batch size was provided");
			}
		}
	}

	private int displayMainMenu() {

		System.out.println("------------------------------------");
		System.out.println("| College Course Registration System |");
		System.out.println("------------------------------------");
		System.out.println("----------------");
		System.out.println("| (1) Log In   |");
		System.out.println("| (2) Sign Up  |");
		System.out.println("| (3) Exit     |");
		System.out.println("----------------");
		int choice = readInteger("Enter choice : ");
		return choice;
	}

	private int displayLogInMenu() {
		System.out.println("------------Log-In------------");
		System.out.println("| (1) Student                |");
		System.out.println("| (2) Professor              |");
		System.out.println("| (3) Administrator          |");
		System.out.println("| (4) Teaching assistant     |");
		System.out.println("------------------------------");
		int choice = readInteger("Enter choice : ");
		return choice;
	}

	private int displaySignUpMenu() {
		System.out.println("------------Sign-Up------------");
		System.out.println("| (1) Student                 |");
		System.out.println("| (2) Professor               |");
		System.out.println("| (3) Teaching assistant      |");
		System.out.println("-------------------------------");
		int choice = readInteger("Enter choice : ");
		return choice;
	}

	public void runProgram() {
		int choice = 0;
		do {
			try {
				choice = displayMainMenu();
			} catch (IllegalStateException e) {
				AppLogger.info("Input stream ended; exiting application.");
				break;
			}
			if (choice == 1) 
			{
				int role = displayLogInMenu();
				if (role < 1 || role > 4) {
					System.out.println("Invalid role was chosen");
					continue;
				}
				String email;
				if (role == 3) {
					email = Administrator.getInstance().getEmail();
				} else {
					email = readEmail();
				}
				String password = readString("Enter password : ");
				try {
					logIn(role, email, password);
				} catch (InvalidLogInException e) {
					System.out.println(e.getMessage());
				}
			} else if (choice == 2) {
				int role = displaySignUpMenu();
				if (role < 1 || role > 3) {
					System.out.println("Invalid role was chosen");
					continue;
				}
				String name = readString("Enter name : ");
				String email = readEmail();
				String password = readValidPassword();
				try {
					signUp(role, name, email, password);
				} catch (UserAlreadyExistsException e) {
					System.out.println(e.getMessage());
				}
			} else if (choice != 3) {
				System.out.println("Invalid option was chosen");
			}
			db.save();
		} while (choice != 3);
	}

	private String readValidPassword() {
		while (true) {
			String password = readString("Enter password (min 8 chars, include a letter and a number) : ");
			String error = PasswordUtil.validatePasswordStrength(password);
			if (error == null) {
				return password;
			}
			System.out.println(error);
		}
	}

	private void signUp(int role, String name, String email, String password) throws UserAlreadyExistsException 
	{
		if (db.isEmailRegistered(email)) {
			throw new UserAlreadyExistsException("Email has already been registered");
		}
		UserFactory factory = new UserFactory();
		if (role == 1) 
		{
			Student student = (Student) factory.getUser(Role.STUDENT, name, email, password);
			db.addStudent(student);
			AppLogger.info("Registered new student account: " + email);
			System.out.println("Student has been successfully registered");
		} 
		else if (role == 2) 
		{
			Professor professor = (Professor) factory.getUser(Role.PROFESSOR, name, email, password);
			db.addProfessor(professor);
			AppLogger.info("Registered new professor account: " + email);
			System.out.println("Professor has been successfully registered");
		} 
		else if (role == 3) 
		{
			TeachingAssistant ta = (TeachingAssistant) factory.getUser(Role.TEACHING_ASSISTANT, name, email, password);
			db.addTeachingAssistant(ta);
			AppLogger.info("Registered new teaching assistant account: " + email);
			System.out.println("Teaching assistant has been successfully registered");
		} 
		else 
		{
			System.out.println("Invalid role was chosen");
		}
	}

	private void checkLockout(String key) throws InvalidLogInException {
		Instant until = LOCKOUT_UNTIL.get(key);
		if (until != null) {
			if (Instant.now().isBefore(until)) {
				long remaining = java.time.Duration.between(Instant.now(), until).getSeconds() + 1;
				throw new InvalidLogInException("Too many failed login attempts. Try again in " + remaining + " seconds.");
			}
			LOCKOUT_UNTIL.remove(key);
			FAILED_ATTEMPTS.remove(key);
		}
	}

	private void recordFailedAttempt(String key) {
		int attempts = FAILED_ATTEMPTS.getOrDefault(key, 0) + 1;
		FAILED_ATTEMPTS.put(key, attempts);
		if (attempts >= AppConfig.getMaxLoginAttempts()) {
			LOCKOUT_UNTIL.put(key, Instant.now().plusSeconds(AppConfig.getLockoutSeconds()));
			AppLogger.warn("Account temporarily locked due to repeated failed logins: " + key);
		}
	}

	private void clearFailedAttempts(String key) {
		FAILED_ATTEMPTS.remove(key);
		LOCKOUT_UNTIL.remove(key);
	}

	private void upgradeLegacyHashIfNeeded(User user, String plainPassword) {
		if (!PasswordUtil.isHashed(user.getPassword())) {
			user.setPlainPassword(plainPassword);
			db.save();
		}
	}

	private void logIn(int role, String email, String password) throws InvalidLogInException 
	{
		String attemptKey = role + ":" + email.toLowerCase();
		checkLockout(attemptKey);

		switch (role) 
		{
		case 1: {
			Student student = db.getStudent(email);
			if (student != null && student.verifyPassword(password)) {
				clearFailedAttempts(attemptKey);
				upgradeLegacyHashIfNeeded(student, password);
				System.out.println("Welcome, " + student.getName());
				new StudentController(student).run();
			} else {
				recordFailedAttempt(attemptKey);
				throw new InvalidLogInException("Invalid email or password");
			}
			break;
		}
		case 2: {
			Professor professor = db.getProfessor(email);
			if (professor != null && professor.verifyPassword(password)) {
				clearFailedAttempts(attemptKey);
				upgradeLegacyHashIfNeeded(professor, password);
				System.out.println("Welcome, " + professor.getName());
				new ProfessorController(professor).run();
			} else {
				recordFailedAttempt(attemptKey);
				throw new InvalidLogInException("Invalid email or password");
			}
			break;
		}
		case 3: {
			Administrator admin = Administrator.getInstance();
			if (admin.verifyPassword(password)) {
				clearFailedAttempts(attemptKey);
				new AdministratorController().run();
			} else {
				recordFailedAttempt(attemptKey);
				throw new InvalidLogInException("Invalid email or password");
			}
			break;
		}
		case 4: {
			TeachingAssistant ta = db.getTeachingAssistant(email);
			if (ta != null && ta.verifyPassword(password)) {
				clearFailedAttempts(attemptKey);
				upgradeLegacyHashIfNeeded(ta, password);
				System.out.println("Welcome, " + ta.getName());
				new TeachingAssistantController(ta).run();
			} else {
				recordFailedAttempt(attemptKey);
				throw new InvalidLogInException("Invalid email or password");
			}
			break;
		}
		default:
			System.out.println("Invalid role was chosen");
		}
	}
}
