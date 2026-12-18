package com.college.enums;

public enum Grade {
	AA(10), AB(9), BB(8), BC(7), CC(6), CD(5), DD(4), FF(0);

	private int value;

	private Grade(int value) {
		this.value = value;
	}

	public int getValue() {
		return value;
	}
}
