package com.gdit.applications.editrules.rules.java;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.gdit.applications.editrules.domain.ApplicationData;
import com.gdit.applications.editrules.domain.Income;
import com.gdit.applications.editrules.domain.Violation;

class DependentParentIncomeRuleTest {

	private final DependentParentIncomeRule rule = new DependentParentIncomeRule();

	@Test
	void codeIsE003() {
		assertEquals("E003", rule.code());
	}

	@Test
	void requiresARecognizedStatus() {
		assertStatus(rule.evaluate(null), DependentParentIncomeRule.STATUS_REQUIRED);
		assertStatus(rule.evaluate(application("  ", null)), DependentParentIncomeRule.STATUS_REQUIRED);
		assertStatus(rule.evaluate(application("divorced", null)), DependentParentIncomeRule.STATUS_INVALID);
	}

	@Test
	void skipsIndependentStudents() {
		assertTrue(rule.evaluate(application("independent", null)).isEmpty());
		assertTrue(rule.evaluate(application("independent", new Income(BigDecimal.ONE, null))).isEmpty());
	}

	@Test
	void requiresParentIncomeForDependents() {
		assertParent(rule.evaluate(application("dependent", null)), DependentParentIncomeRule.PARENT_INCOME_REQUIRED);
		assertParent(rule.evaluate(application("dependent", new Income(BigDecimal.TEN, null))),
				DependentParentIncomeRule.PARENT_INCOME_REQUIRED);
	}

	@Test
	void acceptsZeroParentIncome() {
		assertTrue(rule.evaluate(application("dependent", new Income(BigDecimal.ZERO, BigDecimal.ZERO))).isEmpty());
		assertTrue(rule.evaluate(application("dependent", new Income(null, new BigDecimal("65000")))).isEmpty());
	}

	private static void assertStatus(java.util.List<Violation> violations, String message) {
		assertEquals(DependentParentIncomeRule.STATUS_FIELD, only(violations).fieldPath());
		assertEquals(message, only(violations).message());
	}

	private static void assertParent(java.util.List<Violation> violations, String message) {
		assertEquals(DependentParentIncomeRule.PARENT_INCOME_FIELD, only(violations).fieldPath());
		assertEquals(message, only(violations).message());
	}

	private static Violation only(java.util.List<Violation> violations) {
		assertEquals(1, violations.size());
		assertEquals(DependentParentIncomeRule.CODE, violations.get(0).ruleCode());
		return violations.get(0);
	}

	private static ApplicationData application(String status, Income income) {
		return new ApplicationData(null, status, null, null, null, income, null);
	}

}
