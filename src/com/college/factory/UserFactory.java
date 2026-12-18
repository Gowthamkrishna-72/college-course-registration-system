package com.college.factory;

import com.college.enums.Role;
import com.college.model.Administrator;
import com.college.model.Professor;
import com.college.model.Student;
import com.college.model.TeachingAssistant;
import com.college.model.User;

public class UserFactory 
{
	public User getUser(Role role, String name, String email, String password) 
	{
		switch (role) 
		{
		case STUDENT:
			return new Student(name, email, password);
		case PROFESSOR:
			return new Professor(name, email, password);
		case TEACHING_ASSISTANT:
			return new TeachingAssistant(name, email, password);
		case ADMINISTRATOR:
			return Administrator.getInstance();
		default:
			return null;
		}
	}
}
