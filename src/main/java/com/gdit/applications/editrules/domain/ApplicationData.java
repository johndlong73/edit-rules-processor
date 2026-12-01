package com.gdit.applications.editrules.domain;

public record ApplicationData(
		StudentInfo studentInfo,
		String dependencyStatus,
		String maritalStatus,
		SpouseInfo spouseInfo,
		Household household,
		Income income,
		String stateOfResidence) {
}
