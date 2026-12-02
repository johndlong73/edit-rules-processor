package com.gdit.applications.editrules.rules.java;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.gdit.applications.editrules.domain.ApplicationData;
import com.gdit.applications.editrules.domain.MaritalStatus;
import com.gdit.applications.editrules.domain.SpouseInfo;
import com.gdit.applications.editrules.domain.Violation;

class MaritalStatusRuleTest {

	private final MaritalStatusRule rule = new MaritalStatusRule();

	@Test
	void codeIsE007() {
		assertEquals("E007", rule.code());
	}

	@Test
	void requiresARecognizedStatus() {
		assertStatus(rule.evaluate(null), MaritalStatusRule.STATUS_REQUIRED);
		assertStatus(rule.evaluate(status("  ", null)), MaritalStatusRule.STATUS_REQUIRED);
		assertStatus(rule.evaluate(status("divorced", null)), MaritalStatusRule.STATUS_INVALID);
	}

	@Test
	void ignoresSpouseInfoWhenSingle() {
		assertTrue(rule.evaluate(status(MaritalStatus.SINGLE, null)).isEmpty());
		assertTrue(rule.evaluate(status(MaritalStatus.SINGLE, new SpouseInfo("Pat", "123456789"))).isEmpty());
	}

	@Test
	void requiresSpouseNameAndSsnWhenMarried() {
		assertSpouse(rule.evaluate(status(MaritalStatus.MARRIED, null)));
		assertSpouse(rule.evaluate(status(MaritalStatus.MARRIED, new SpouseInfo("  ", "123456789"))));
		assertSpouse(rule.evaluate(status(MaritalStatus.MARRIED, new SpouseInfo("Pat", null))));
		assertSpouse(rule.evaluate(status(MaritalStatus.MARRIED, new SpouseInfo("Pat", "  "))));
		assertSpouse(rule.evaluate(status(MaritalStatus.MARRIED, new SpouseInfo(null, null))));
	}

	@Test
	void acceptsACompleteSpouse() {
		assertTrue(rule.evaluate(status(MaritalStatus.MARRIED, new SpouseInfo("Pat", "123456789"))).isEmpty());
	}

	private static void assertStatus(java.util.List<Violation> violations, String message) {
		assertEquals(1, violations.size());
		assertEquals(MaritalStatusRule.STATUS_FIELD, violations.get(0).fieldPath());
		assertEquals(message, violations.get(0).message());
	}

	private static void assertSpouse(java.util.List<Violation> violations) {
		assertEquals(1, violations.size());
		assertEquals(MaritalStatusRule.CODE, violations.get(0).ruleCode());
		assertEquals(MaritalStatusRule.SPOUSE_REQUIRED, violations.get(0).message());
		assertEquals(MaritalStatusRule.SPOUSE_FIELD, violations.get(0).fieldPath());
	}

	private static ApplicationData status(String status, SpouseInfo spouse) {
		return new ApplicationData(null, null, status, spouse, null, null, null);
	}

	private static ApplicationData status(MaritalStatus status, SpouseInfo spouse) {
		return status(status.value(), spouse);
	}

}
