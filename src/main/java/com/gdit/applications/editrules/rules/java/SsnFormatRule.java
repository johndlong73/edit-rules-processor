package com.gdit.applications.editrules.rules.java;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import org.springframework.core.annotation.Order;

import com.gdit.applications.editrules.domain.ApplicationData;
import com.gdit.applications.editrules.domain.Violation;
import com.gdit.applications.editrules.rules.EditRule;
import com.gdit.applications.editrules.rules.JavaEditRule;

@JavaEditRule
@Order(2)
public class SsnFormatRule implements EditRule {

	public static final String CODE = "E002";

	public static final String REQUIRED = "SSN is required";

	public static final String INVALID = "SSN format is invalid. Must be 9 digits (optionally separated by dashes)";

	public static final String STUDENT_FIELD = "studentInfo.ssn";

	public static final String SPOUSE_FIELD = "spouseInfo.ssn";

	private static final Pattern NINE_DIGITS = Pattern.compile("^\\d{9}$");

	@Override
	public String code() {
		return CODE;
	}

	@Override
	public List<Violation> evaluate(ApplicationData application) {
		List<Violation> violations = new ArrayList<>();
		String studentSsn = application == null || application.studentInfo() == null
				? null
				: application.studentInfo().ssn();
		if (studentSsn == null || studentSsn.isBlank()) {
			violations.add(new Violation(CODE, REQUIRED, STUDENT_FIELD));
		}
		else if (!isNineDigits(studentSsn)) {
			violations.add(new Violation(CODE, INVALID, STUDENT_FIELD));
		}
		String spouseSsn = application == null || application.spouseInfo() == null
				? null
				: application.spouseInfo().ssn();
		if (spouseSsn != null && !spouseSsn.isBlank() && !isNineDigits(spouseSsn)) {
			violations.add(new Violation(CODE, INVALID, SPOUSE_FIELD));
		}
		return List.copyOf(violations);
	}

	private static boolean isNineDigits(String ssn) {
		return NINE_DIGITS.matcher(ssn.replace("-", "")).matches();
	}

}
