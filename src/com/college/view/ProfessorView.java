package com.college.view;

import com.college.model.Course;

public class ProfessorView {
	public void displayMenu() {
		System.out.println("------------Professor------------");
		System.out.println("| (1) View assigned courses     |");
		System.out.println("| (2) Update course             |");
		System.out.println("| (3) View enrolled students    |");
		System.out.println("| (4) Assign grade              |");
		System.out.println("| (5) View ratings              |");
		System.out.println("| (6) View comments             |");
		System.out.println("| (7) Appoint teaching assistant|");
		System.out.println("| (8) Log out                   |");
		System.out.println("---------------------------------");
	}

	public void displayUpdateCourseMenu(Course course) {
		System.out.println("---------------------------------Update-Course---------------------------------");
		System.out.println("| (1) Update day                                                              |");
		System.out.println("| (2) Update timings                                                          |");
		System.out.println("| (3) Update credits                                                          |");
		System.out.println("| (4) Add prerequisite                                                        |");
		System.out.println("| (5) Remove prerequisite                                                     |");
		System.out.println("| (6) Update batch size                                                       |");
		System.out.println("| (7) Update syllabus                                                         |");
		System.out.println("| (8) Back to menu                                                            |");
		System.out.println("-------------------------------------------------------------------------------");
	}

	public void displayEnrolledStudent(String name, double cgpa, String email) {
		System.out.println(String.format("Name : %s | CGPA : %.2f | Email : %s", name, cgpa, email));
	}
}
