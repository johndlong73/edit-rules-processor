package com.gdit.applications.editrules.rules.java;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import com.gdit.applications.editrules.domain.ApplicationData;
import com.gdit.applications.editrules.domain.StudentInfo;
import com.gdit.applications.editrules.domain.Violation;

class StudentAgeRuleTest {

	private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-06-15T12:00:00Z"), ZoneOffset.UTC);

	private final StudentAgeRule rule = new StudentAgeRule(CLOCK);

	@Test
	void codeIsE001() {
		assertEquals("E001", rule.code());
	}

	@Test
	void acceptsFourteenthBirthday() {
		assertTrue(rule.evaluate(born("2012-06-15")).isEmpty());
	}

	@Test
	void acceptsAge120() {
		assertTrue(rule.evaluate(born("1906-06-15")).isEmpty());
	}

	@Test
	void rejectsTheDayBeforeTheFourteenthBirthday() {
		assertViolation(rule.evaluate(born("2012-06-16")), StudentAgeRule.TOO_YOUNG);
	}

	@Test
	void rejectsAge121() {
		assertViolation(rule.evaluate(born("1905-06-15")), StudentAgeRule.TOO_OLD);
	}

	@Test
	void rejectsAFutureDateOfBirth() {
		assertViolation(rule.evaluate(born("2027-01-01")), StudentAgeRule.TOO_YOUNG);
	}

	@Test
	void rejectsAMissingDateOfBirth() {
		assertViolation(rule.evaluate(null), StudentAgeRule.DATE_REQUIRED);
		assertViolation(rule.evaluate(born(null)), StudentAgeRule.DATE_REQUIRED);
		ApplicationData blankDate = new ApplicationData(
				new StudentInfo("Jane", "Smith", "123456789", "  "),
				null,
				null,
				null,
				null,
				null,
				null);
		assertViolation(rule.evaluate(blankDate), StudentAgeRule.DATE_REQUIRED);
	}

	@Test
	void rejectsAnUnparseableDateOfBirth() {
		assertViolation(rule.evaluate(born("05/15/2003")), StudentAgeRule.DATE_INVALID);
		assertViolation(rule.evaluate(born("2003-02-31")), StudentAgeRule.DATE_INVALID);
	}

	private static ApplicationData born(String dateOfBirth) {
		return new ApplicationData(new StudentInfo("Jane", "Smith", "123456789", dateOfBirth), null, null, null, null, null, null);
	}

	private static void assertViolation(java.util.List<Violation> violations, String message) {
		assertEquals(1, violations.size());
		assertEquals(StudentAgeRule.CODE, violations.get(0).ruleCode());
		assertEquals(message, violations.get(0).message());
		assertEquals(StudentAgeRule.FIELD, violations.get(0).fieldPath());
	}

}
