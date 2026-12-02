package com.gdit.applications.editrules.support;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import com.gdit.applications.editrules.domain.ApplicationData;
import com.gdit.applications.editrules.domain.Household;
import com.gdit.applications.editrules.domain.Income;
import com.gdit.applications.editrules.domain.MaritalStatus;
import com.gdit.applications.editrules.domain.SpouseInfo;
import com.gdit.applications.editrules.domain.StudentInfo;

public final class Applications {

	public static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-01T15:00:00Z"), ZoneOffset.UTC);

	private Applications() {
	}

	public static ApplicationData valid() {
		return builder().build();
	}

	public static Builder builder() {
		return new Builder();
	}

	public static ApplicationData invalidSample() {
		return new ApplicationData(
				new StudentInfo("John", "Doe", "invalid", "2015-01-01"),
				"dependent",
				MaritalStatus.MARRIED.value(),
				null,
				new Household(2, 5),
				new Income(new BigDecimal("-1000"), null),
				"XX");
	}

	public static final class Builder {

		private StudentInfo studentInfo = new StudentInfo("Jane", "Smith", "123456789", "2003-05-15");

		private String dependencyStatus = "dependent";

		private String maritalStatus = MaritalStatus.SINGLE.value();

		private SpouseInfo spouseInfo;

		private Household household = new Household(4, 1);

		private Income income = new Income(new BigDecimal("5000"), new BigDecimal("65000"));

		private String stateOfResidence = "CA";

		private Builder() {
		}

		public Builder student(StudentInfo studentInfo) {
			this.studentInfo = studentInfo;
			return this;
		}

		public Builder ssn(String ssn) {
			studentInfo = new StudentInfo(studentInfo.firstName(), studentInfo.lastName(), ssn, studentInfo.dateOfBirth());
			return this;
		}

		public Builder dateOfBirth(String dateOfBirth) {
			studentInfo = new StudentInfo(studentInfo.firstName(), studentInfo.lastName(), studentInfo.ssn(), dateOfBirth);
			return this;
		}

		public Builder dependencyStatus(String dependencyStatus) {
			this.dependencyStatus = dependencyStatus;
			return this;
		}

		public Builder maritalStatus(String maritalStatus) {
			this.maritalStatus = maritalStatus;
			return this;
		}

		public Builder maritalStatus(MaritalStatus maritalStatus) {
			this.maritalStatus = maritalStatus.value();
			return this;
		}

		public Builder spouse(SpouseInfo spouseInfo) {
			this.spouseInfo = spouseInfo;
			return this;
		}

		public Builder household(Household household) {
			this.household = household;
			return this;
		}

		public Builder income(Income income) {
			this.income = income;
			return this;
		}

		public Builder state(String stateOfResidence) {
			this.stateOfResidence = stateOfResidence;
			return this;
		}

		public ApplicationData build() {
			return new ApplicationData(studentInfo, dependencyStatus, maritalStatus, spouseInfo, household, income,
					stateOfResidence);
		}

	}

}
