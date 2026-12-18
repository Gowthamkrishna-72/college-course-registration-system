package com.college.factory;

import com.college.enums.Role;
import com.college.model.Administrator;
import com.college.model.Professor;
import com.college.model.Student;
import com.college.model.TeachingAssistant;
import com.college.model.User;
import com.college.security.PasswordUtil;

public class UserFactory 
{
	public User getUser(Role role, String name, String email, String password) 
	{
		String hashedPassword = PasswordUtil.isHashed(password) ? password : PasswordUtil.hashPassword(password);
		switch (role) 
		{
		case STUDENT:
			return new Student(name, email, hashedPassword);
		case PROFESSOR:
			return new Professor(name, email, hashedPassword);
		case TEACHING_ASSISTANT:
			return new TeachingAssistant(name, email, hashedPassword);
		case ADMINISTRATOR:
			return Administrator.getInstance();
		default:
			return null;
		}
	}
}
