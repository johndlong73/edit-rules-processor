package com.gdit.applications.editrules.rules.java;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.gdit.applications.editrules.domain.ApplicationData;
import com.gdit.applications.editrules.domain.SpouseInfo;
import com.gdit.applications.editrules.domain.StudentInfo;
import com.gdit.applications.editrules.domain.Violation;

class SsnFormatRuleTest {

	private final SsnFormatRule rule = new SsnFormatRule();

	@Test
	void codeIsE002() {
		assertEquals("E002", rule.code());
	}

	@Test
	void acceptsNineDigitsAndOptionalDashes() {
		assertTrue(rule.evaluate(application("123456789", null)).isEmpty());
		assertTrue(rule.evaluate(application("123-45-6789", "987-65-4321")).isEmpty());
		assertTrue(rule.evaluate(application("12345-6789", null)).isEmpty());
		assertTrue(rule.evaluate(application("123-456789", null)).isEmpty());
		assertTrue(rule.evaluate(application("12-345-6789", "123--45--6789")).isEmpty());
		assertTrue(rule.evaluate(application("-123456789-", null)).isEmpty());
	}

	@Test
	void rejectsAMissingStudentSsn() {
		assertStudent(rule.evaluate(null), SsnFormatRule.REQUIRED);
		assertStudent(rule.evaluate(application(null, null)), SsnFormatRule.REQUIRED);
		assertStudent(rule.evaluate(application("   ", null)), SsnFormatRule.REQUIRED);
		assertStudent(rule.evaluate(new ApplicationData(null, null, null, null, null, null, null)), SsnFormatRule.REQUIRED);
	}

	@Test
	void rejectsAnInvalidStudentSsnWithoutEchoingIt() {
		java.util.List<Violation> violations = rule.evaluate(application("12345678", null));
		assertStudent(violations, SsnFormatRule.INVALID);
		assertTrue(violations.stream().noneMatch(violation -> violation.message().contains("12345678")));
		assertStudent(rule.evaluate(application("123-456-7890", null)), SsnFormatRule.INVALID);
		assertStudent(rule.evaluate(application("---", null)), SsnFormatRule.INVALID);
	}

	@Test
	void rejectsOnlyAPresentInvalidSpouseSsn() {
		assertTrue(rule.evaluate(application("123456789", null)).isEmpty());
		assertTrue(rule.evaluate(application("123456789", "   ")).isEmpty());
		java.util.List<Violation> violations = rule.evaluate(application("123456789", "not-a-ssn"));
		assertEquals(1, violations.size());
		assertEquals(SsnFormatRule.SPOUSE_FIELD, violations.get(0).fieldPath());
		assertEquals(SsnFormatRule.INVALID, violations.get(0).message());
		assertTrue(violations.get(0).message().indexOf("not-a-ssn") < 0);
	}

	@Test
	void reportsStudentAndSpouseFailuresSeparately() {
		java.util.List<Violation> violations = rule.evaluate(application("bad", "worse"));
		assertEquals(2, violations.size());
		assertEquals(SsnFormatRule.STUDENT_FIELD, violations.get(0).fieldPath());
		assertEquals(SsnFormatRule.SPOUSE_FIELD, violations.get(1).fieldPath());
	}

	private static void assertStudent(java.util.List<Violation> violations, String message) {
		assertEquals(1, violations.size());
		assertEquals(SsnFormatRule.CODE, violations.get(0).ruleCode());
		assertEquals(message, violations.get(0).message());
		assertEquals(SsnFormatRule.STUDENT_FIELD, violations.get(0).fieldPath());
	}

	private static ApplicationData application(String studentSsn, String spouseSsn) {
		SpouseInfo spouse = spouseSsn == null ? null : new SpouseInfo("Pat", spouseSsn);
		return new ApplicationData(new StudentInfo("Jane", "Smith", studentSsn, "2003-05-15"), null, null, spouse, null, null, null);
	}

}
