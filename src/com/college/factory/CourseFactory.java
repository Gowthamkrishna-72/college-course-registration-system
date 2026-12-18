package com.college.factory;

import java.time.LocalTime;

import com.college.enums.Day;
import com.college.model.Course;

public class CourseFactory 
{
	public Course createCourse(int semester, String code, String title, int credits, Day day, LocalTime timings,
			String location, int batchSize) 
	{
		return new Course(semester, code, title, credits, day, timings, location, batchSize);
	}
}
