package com.gdit.applications.editrules.rules.java;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.gdit.applications.editrules.domain.ApplicationData;
import com.gdit.applications.editrules.domain.Income;
import com.gdit.applications.editrules.domain.Violation;

class IncomeNonNegativeRuleTest {

	private final IncomeNonNegativeRule rule = new IncomeNonNegativeRule();

	@Test
	void codeIsE004() {
		assertEquals("E004", rule.code());
	}

	@Test
	void requiresStudentIncome() {
		assertStudent(rule.evaluate(null), IncomeNonNegativeRule.STUDENT_REQUIRED);
		assertStudent(rule.evaluate(income(null)), IncomeNonNegativeRule.STUDENT_REQUIRED);
		assertStudent(rule.evaluate(income(new Income(null, null))), IncomeNonNegativeRule.STUDENT_REQUIRED);
	}

	@Test
	void acceptsZeroAndPositiveIncome() {
		assertTrue(rule.evaluate(income(new Income(BigDecimal.ZERO, null))).isEmpty());
		assertTrue(rule.evaluate(income(new Income(new BigDecimal("5000"), BigDecimal.ZERO))).isEmpty());
	}

	@Test
	void rejectsEachNegativeIncome() {
		assertStudent(rule.evaluate(income(new Income(new BigDecimal("-1"), null))), IncomeNonNegativeRule.NEGATIVE);
		List<Violation> parentOnly = rule.evaluate(income(new Income(BigDecimal.ONE, new BigDecimal("-0.01"))));
		assertEquals(1, parentOnly.size());
		assertEquals(IncomeNonNegativeRule.PARENT_FIELD, parentOnly.get(0).fieldPath());
		assertEquals(IncomeNonNegativeRule.NEGATIVE, parentOnly.get(0).message());

		List<Violation> both = rule.evaluate(income(new Income(new BigDecimal("-1"), new BigDecimal("-2"))));
		assertEquals(List.of(IncomeNonNegativeRule.STUDENT_FIELD, IncomeNonNegativeRule.PARENT_FIELD),
				both.stream().map(Violation::fieldPath).toList());
	}

	private static void assertStudent(List<Violation> violations, String message) {
		assertEquals(1, violations.size());
		assertEquals(IncomeNonNegativeRule.CODE, violations.get(0).ruleCode());
		assertEquals(message, violations.get(0).message());
		assertEquals(IncomeNonNegativeRule.STUDENT_FIELD, violations.get(0).fieldPath());
	}

	private static ApplicationData income(Income income) {
		return new ApplicationData(null, null, null, null, null, income, null);
	}

}
