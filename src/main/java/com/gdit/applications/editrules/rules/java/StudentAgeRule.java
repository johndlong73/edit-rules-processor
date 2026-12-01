package com.gdit.applications.editrules.rules.java;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;

import org.springframework.core.annotation.Order;

import com.gdit.applications.editrules.domain.ApplicationData;
import com.gdit.applications.editrules.domain.StudentInfo;
import com.gdit.applications.editrules.domain.Violation;
import com.gdit.applications.editrules.rules.EditRule;
import com.gdit.applications.editrules.rules.JavaEditRule;

@JavaEditRule
@Order(1)
public class StudentAgeRule implements EditRule {

	public static final String CODE = "E001";

	public static final String DATE_REQUIRED = "Date of birth is required";

	public static final String DATE_INVALID = "Date of birth must be a valid date in YYYY-MM-DD format";

	public static final String TOO_YOUNG = "Student must be at least 14 years old";

	public static final String TOO_OLD = "Student must be no older than 120 years";

	public static final String FIELD = "studentInfo.dateOfBirth";

	static final int MINIMUM_AGE = 14;

	static final int MAXIMUM_AGE = 120;

	private final Clock clock;

	public StudentAgeRule(Clock clock) {
		this.clock = clock;
	}

	@Override
	public String code() {
		return CODE;
	}

	@Override
	public List<Violation> evaluate(ApplicationData application) {
		StudentInfo student = application == null ? null : application.studentInfo();
		String dateOfBirth = student == null ? null : student.dateOfBirth();
		if (dateOfBirth == null || dateOfBirth.isBlank()) {
			return List.of(violation(DATE_REQUIRED));
		}
		LocalDate born;
		try {
			born = LocalDate.parse(dateOfBirth);
		}
		catch (DateTimeException exception) {
			return List.of(violation(DATE_INVALID));
		}
		int age = Period.between(born, LocalDate.now(clock)).getYears();
		if (age < MINIMUM_AGE) {
			return List.of(violation(TOO_YOUNG));
		}
		if (age > MAXIMUM_AGE) {
			return List.of(violation(TOO_OLD));
		}
		return List.of();
	}

	private static Violation violation(String message) {
		return new Violation(CODE, message, FIELD);
	}

}
