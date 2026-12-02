package com.gdit.applications.editrules.domain;

public enum MaritalStatus {

	SINGLE("single"),
	MARRIED("married");

	private final String value;

	MaritalStatus(String value) {
		this.value = value;
	}

	public String value() {
		return value;
	}

	public static MaritalStatus fromValue(String value) {
		for (MaritalStatus status : values()) {
			if (status.value.equals(value)) {
				return status;
			}
		}
		return null;
	}

}
