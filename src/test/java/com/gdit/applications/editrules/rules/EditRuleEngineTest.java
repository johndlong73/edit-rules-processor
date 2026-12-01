package com.gdit.applications.editrules.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.gdit.applications.editrules.domain.ApplicationData;
import com.gdit.applications.editrules.domain.ValidationResult;
import com.gdit.applications.editrules.domain.Violation;
import com.gdit.applications.editrules.rules.java.DependentParentIncomeRule;
import com.gdit.applications.editrules.rules.java.HouseholdLogicRule;
import com.gdit.applications.editrules.rules.java.IncomeNonNegativeRule;
import com.gdit.applications.editrules.rules.java.JavaRuleProvider;
import com.gdit.applications.editrules.rules.java.MaritalStatusRule;
import com.gdit.applications.editrules.rules.java.SsnFormatRule;
import com.gdit.applications.editrules.rules.java.StateCodeRule;
import com.gdit.applications.editrules.rules.java.StudentAgeRule;
import com.gdit.applications.editrules.support.Applications;

import io.micrometer.observation.ObservationRegistry;

class EditRuleEngineTest {

	@Test
	void collectsFailuresFromEveryRuleInProviderOrder() {
		EditRuleEngine engine = engine(rule("E001", "age"), rule("E002", "ssn"));
		ValidationResult result = engine.validate(Applications.valid());
		assertEquals(List.of("E001", "E002"), result.violations().stream().map(Violation::ruleCode).toList());
	}

	@Test
	void reportsValidWhenEveryRulePasses() {
		EditRule passing = new EditRule() {
			@Override
			public String code() {
				return "E001";
			}

			@Override
			public List<Violation> evaluate(ApplicationData application) {
				return List.of();
			}
		};
		ValidationResult result = engine(passing).validate(Applications.valid());
		assertTrue(result.valid());
		assertTrue(result.violations().isEmpty());
	}

	@Test
	void propagatesAnUnexpectedRuleFailure() {
		EditRule failing = new EditRule() {
			@Override
			public String code() {
				return "E001";
			}

			@Override
			public List<Violation> evaluate(ApplicationData application) {
				throw new IllegalStateException("boom");
			}
		};
		assertThrows(IllegalStateException.class, () -> engine(failing).validate(Applications.valid()));
	}

	@Test
	void appliesTheAssignmentSamples() {
		EditRuleEngine engine = new EditRuleEngine(new JavaRuleProvider(List.of(
				new MaritalStatusRule(),
				new StateCodeRule(),
				new HouseholdLogicRule(),
				new IncomeNonNegativeRule(),
				new DependentParentIncomeRule(),
				new SsnFormatRule(),
				new StudentAgeRule(Applications.CLOCK))), ObservationRegistry.NOOP);

		ValidationResult valid = engine.validate(Applications.valid());
		assertTrue(valid.valid());

		ValidationResult invalid = engine.validate(Applications.invalidSample());
		assertEquals(List.of("E001", "E002", "E003", "E004", "E005", "E006", "E007"),
				invalid.violations().stream().map(Violation::ruleCode).toList());
	}

	private static EditRuleEngine engine(EditRule... rules) {
		List<EditRule> ordered = List.of(rules);
		return new EditRuleEngine(() -> ordered, ObservationRegistry.NOOP);
	}

	private static EditRule rule(String code, String message) {
		return new EditRule() {
			@Override
			public String code() {
				return code;
			}

			@Override
			public List<Violation> evaluate(ApplicationData application) {
				return List.of(new Violation(code, message, "field"));
			}
		};
	}

}
