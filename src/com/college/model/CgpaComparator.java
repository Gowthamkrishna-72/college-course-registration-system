package com.college.model;

import java.io.Serializable;
import java.util.Comparator;

public class CgpaComparator implements Comparator<Student>, Serializable {
	private static final long serialVersionUID = 1L;

	@Override
	public int compare(Student s1, Student s2) {
		int compare = Double.compare(s2.calculateCgpa(), s1.calculateCgpa());
		if (compare == 0) {
			compare = s1.getName().compareTo(s2.getName());
		}
		if (compare == 0) {
			return s1.getEmail().compareTo(s2.getEmail());
		}
		return compare;
	}
}
