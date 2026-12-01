package com.gdit.applications.editrules.rules.java;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.gdit.applications.editrules.domain.ApplicationData;

class StateCodeRuleTest {

	private final StateCodeRule rule = new StateCodeRule();

	@Test
	void codeIsE006() {
		assertEquals("E006", rule.code());
	}

	@Test
	void acceptsTheFiftyStatesAndTheDistrictOfColumbia() {
		assertEquals(51, StateCodeRule.STATES.size());
		for (String state : StateCodeRule.STATES) {
			assertTrue(rule.evaluate(state(state)).isEmpty(), state);
		}
	}

	@Test
	void rejectsMissingLowercaseAndNonStateCodes() {
		assertInvalid(rule.evaluate(null));
		assertInvalid(rule.evaluate(state(null)));
		assertInvalid(rule.evaluate(state("  ")));
		assertInvalid(rule.evaluate(state("ca")));
		assertInvalid(rule.evaluate(state("XX")));
		assertInvalid(rule.evaluate(state("PR")));
	}

	private static void assertInvalid(java.util.List<com.gdit.applications.editrules.domain.Violation> violations) {
		assertEquals(1, violations.size());
		assertEquals(StateCodeRule.CODE, violations.get(0).ruleCode());
		assertEquals(StateCodeRule.INVALID, violations.get(0).message());
		assertEquals(StateCodeRule.FIELD, violations.get(0).fieldPath());
	}

	private static ApplicationData state(String state) {
		return new ApplicationData(null, null, null, null, null, null, state);
	}

}
