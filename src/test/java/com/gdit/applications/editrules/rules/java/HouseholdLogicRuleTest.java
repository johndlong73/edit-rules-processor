package com.gdit.applications.editrules.rules.java;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.gdit.applications.editrules.domain.ApplicationData;
import com.gdit.applications.editrules.domain.Household;
import com.gdit.applications.editrules.domain.Violation;

class HouseholdLogicRuleTest {

	private final HouseholdLogicRule rule = new HouseholdLogicRule();

	@Test
	void codeIsE005() {
		assertEquals("E005", rule.code());
	}

	@Test
	void requiresHousehold() {
		assertOnly(rule.evaluate(null), HouseholdLogicRule.HOUSEHOLD_REQUIRED, HouseholdLogicRule.HOUSEHOLD_FIELD);
		assertOnly(rule.evaluate(household(null)), HouseholdLogicRule.HOUSEHOLD_REQUIRED, HouseholdLogicRule.HOUSEHOLD_FIELD);
	}

	@Test
	void requiresBothCounts() {
		List<Violation> violations = rule.evaluate(household(new Household(null, null)));
		assertEquals(List.of(HouseholdLogicRule.HOUSEHOLD_COUNT_FIELD, HouseholdLogicRule.COLLEGE_FIELD),
				violations.stream().map(Violation::fieldPath).toList());
		assertEquals(HouseholdLogicRule.HOUSEHOLD_COUNT_REQUIRED, violations.get(0).message());
		assertEquals(HouseholdLogicRule.COLLEGE_COUNT_REQUIRED, violations.get(1).message());
	}

	@Test
	void rejectsCountsOutsideRange() {
		assertOnly(rule.evaluate(household(new Household(0, 0))), HouseholdLogicRule.HOUSEHOLD_TOO_SMALL,
				HouseholdLogicRule.HOUSEHOLD_COUNT_FIELD);
		assertOnly(rule.evaluate(household(new Household(1, -1))), HouseholdLogicRule.COLLEGE_NEGATIVE,
				HouseholdLogicRule.COLLEGE_FIELD);
	}

	@Test
	void rejectsCollegeGreaterThanHousehold() {
		assertOnly(rule.evaluate(household(new Household(2, 5))), HouseholdLogicRule.COLLEGE_EXCEEDS_HOUSEHOLD,
				HouseholdLogicRule.COLLEGE_FIELD);
		List<Violation> both = rule.evaluate(household(new Household(0, 5)));
		assertEquals(2, both.size());
		assertEquals(HouseholdLogicRule.HOUSEHOLD_TOO_SMALL, both.get(0).message());
		assertEquals(HouseholdLogicRule.COLLEGE_EXCEEDS_HOUSEHOLD, both.get(1).message());
		List<Violation> zeroCollege = rule.evaluate(household(new Household(-1, 0)));
		assertEquals(2, zeroCollege.size());
		assertEquals(HouseholdLogicRule.HOUSEHOLD_TOO_SMALL, zeroCollege.get(0).message());
		assertEquals(HouseholdLogicRule.COLLEGE_EXCEEDS_HOUSEHOLD, zeroCollege.get(1).message());
	}

	@Test
	void reportsEachMissingCountWithoutComparingThem() {
		assertOnly(rule.evaluate(household(new Household(4, null))), HouseholdLogicRule.COLLEGE_COUNT_REQUIRED,
				HouseholdLogicRule.COLLEGE_FIELD);
		assertOnly(rule.evaluate(household(new Household(null, 1))), HouseholdLogicRule.HOUSEHOLD_COUNT_REQUIRED,
				HouseholdLogicRule.HOUSEHOLD_COUNT_FIELD);

		List<Violation> missingCollege = rule.evaluate(household(new Household(0, null)));
		assertEquals(List.of(HouseholdLogicRule.HOUSEHOLD_TOO_SMALL, HouseholdLogicRule.COLLEGE_COUNT_REQUIRED),
				missingCollege.stream().map(Violation::message).toList());

		List<Violation> negativeCollege = rule.evaluate(household(new Household(null, -1)));
		assertEquals(List.of(HouseholdLogicRule.HOUSEHOLD_COUNT_REQUIRED, HouseholdLogicRule.COLLEGE_NEGATIVE),
				negativeCollege.stream().map(Violation::message).toList());
	}

	@Test
	void acceptsCollegeWithinTheHousehold() {
		assertTrue(rule.evaluate(household(new Household(1, 0))).isEmpty());
		assertTrue(rule.evaluate(household(new Household(4, 4))).isEmpty());
	}

	private static void assertOnly(List<Violation> violations, String message, String field) {
		assertEquals(1, violations.size());
		assertEquals(HouseholdLogicRule.CODE, violations.get(0).ruleCode());
		assertEquals(message, violations.get(0).message());
		assertEquals(field, violations.get(0).fieldPath());
	}

	private static ApplicationData household(Household household) {
		return new ApplicationData(null, null, null, null, household, null, null);
	}

}
