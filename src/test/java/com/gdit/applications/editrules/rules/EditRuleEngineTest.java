package com.gdit.applications.editrules.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.gdit.applications.editrules.domain.ApplicationData;
import com.gdit.applications.editrules.domain.Household;
import com.gdit.applications.editrules.domain.Income;
import com.gdit.applications.editrules.domain.MaritalStatus;
import com.gdit.applications.editrules.domain.SpouseInfo;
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

class EditRuleEngineTest {

	private static final EditRuleEngine JAVA_RULES = new EditRuleEngine(new JavaRuleProvider(List.of(
			new MaritalStatusRule(),
			new StateCodeRule(),
			new HouseholdLogicRule(),
			new IncomeNonNegativeRule(),
			new DependentParentIncomeRule(),
			new SsnFormatRule(),
			new StudentAgeRule(Applications.CLOCK))));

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

	@ParameterizedTest(name = "{0}")
	@MethodSource("permutations")
	void appliesEachPermutation(String name, ApplicationData application, List<Violation> expected) {
		ValidationResult result = JAVA_RULES.validate(application);
		assertEquals(expected.isEmpty(), result.valid(), name);
		assertEquals(expected, result.violations(), name);
	}

	private static Stream<Arguments> permutations() {
		return Stream.of(
				permutation("dependent single passes", Applications.valid()),
				permutation("independent married student on their 14th birthday passes",
						Applications.builder()
								.dateOfBirth("2012-12-01")
								.ssn("123-45-6789")
								.dependencyStatus("independent")
								.maritalStatus(MaritalStatus.MARRIED)
								.spouse(new SpouseInfo("Pat", "987-65-4321"))
								.household(new Household(1, 0))
								.income(new Income(BigDecimal.ZERO, null))
								.state("DC")
								.build()),
				permutation("dependent at age 120 with zero income and equal college count passes",
						Applications.builder()
								.dateOfBirth("1906-12-01")
								.household(new Household(4, 4))
								.income(new Income(BigDecimal.ZERO, BigDecimal.ZERO))
								.build()),
				permutation("single student may include a spouse",
						Applications.builder().spouse(new SpouseInfo("Pat", "123456789")).build()),
				permutation("the day before the 14th birthday fails only age",
						Applications.builder().dateOfBirth("2012-12-02").build(),
						violation(StudentAgeRule.CODE, StudentAgeRule.TOO_YOUNG, StudentAgeRule.FIELD)),
				permutation("age 121 fails only age",
						Applications.builder().dateOfBirth("1905-12-01").build(),
						violation(StudentAgeRule.CODE, StudentAgeRule.TOO_OLD, StudentAgeRule.FIELD)),
				permutation("an unparseable date of birth fails only age",
						Applications.builder().dateOfBirth("2003-02-31").build(),
						violation(StudentAgeRule.CODE, StudentAgeRule.DATE_INVALID, StudentAgeRule.FIELD)),
				permutation("a missing student ssn fails only ssn",
						Applications.builder().ssn(null).build(),
						violation(SsnFormatRule.CODE, SsnFormatRule.REQUIRED, SsnFormatRule.STUDENT_FIELD)),
				permutation("a missing student fails age and ssn",
						Applications.builder().student(null).build(),
						violation(StudentAgeRule.CODE, StudentAgeRule.DATE_REQUIRED, StudentAgeRule.FIELD),
						violation(SsnFormatRule.CODE, SsnFormatRule.REQUIRED, SsnFormatRule.STUDENT_FIELD)),
				permutation("a dependent without parent income fails only that rule",
						Applications.builder().income(new Income(new BigDecimal("5000"), null)).build(),
						violation(DependentParentIncomeRule.CODE, DependentParentIncomeRule.PARENT_INCOME_REQUIRED,
								DependentParentIncomeRule.PARENT_INCOME_FIELD)),
				permutation("an unrecognized dependency status fails only that rule",
						Applications.builder().dependencyStatus("unknown").build(),
						violation(DependentParentIncomeRule.CODE, DependentParentIncomeRule.STATUS_INVALID,
								DependentParentIncomeRule.STATUS_FIELD)),
				permutation("a blank dependency status fails only that rule",
						Applications.builder().dependencyStatus("  ").build(),
						violation(DependentParentIncomeRule.CODE, DependentParentIncomeRule.STATUS_REQUIRED,
								DependentParentIncomeRule.STATUS_FIELD)),
				permutation("a negative parent income fails only income",
						Applications.builder().income(new Income(new BigDecimal("5000"), new BigDecimal("-1"))).build(),
						violation(IncomeNonNegativeRule.CODE, IncomeNonNegativeRule.NEGATIVE,
								IncomeNonNegativeRule.PARENT_FIELD)),
				permutation("a missing income fails parent income and student income",
						Applications.builder().income(null).build(),
						violation(DependentParentIncomeRule.CODE, DependentParentIncomeRule.PARENT_INCOME_REQUIRED,
								DependentParentIncomeRule.PARENT_INCOME_FIELD),
						violation(IncomeNonNegativeRule.CODE, IncomeNonNegativeRule.STUDENT_REQUIRED,
								IncomeNonNegativeRule.STUDENT_FIELD)),
				permutation("an omitted college count fails only household",
						Applications.builder().household(new Household(4, null)).build(),
						violation(HouseholdLogicRule.CODE, HouseholdLogicRule.COLLEGE_COUNT_REQUIRED,
								HouseholdLogicRule.COLLEGE_FIELD)),
				permutation("an omitted household count fails only household",
						Applications.builder().household(new Household(null, 1)).build(),
						violation(HouseholdLogicRule.CODE, HouseholdLogicRule.HOUSEHOLD_COUNT_REQUIRED,
								HouseholdLogicRule.HOUSEHOLD_COUNT_FIELD)),
				permutation("a negative college count fails only household",
						Applications.builder().household(new Household(1, -1)).build(),
						violation(HouseholdLogicRule.CODE, HouseholdLogicRule.COLLEGE_NEGATIVE,
								HouseholdLogicRule.COLLEGE_FIELD)),
				permutation("college greater than the household fails only household",
						Applications.builder().household(new Household(2, 5)).build(),
						violation(HouseholdLogicRule.CODE, HouseholdLogicRule.COLLEGE_EXCEEDS_HOUSEHOLD,
								HouseholdLogicRule.COLLEGE_FIELD)),
				permutation("a household of zero with college above it reports both household violations",
						Applications.builder().household(new Household(0, 5)).build(),
						violation(HouseholdLogicRule.CODE, HouseholdLogicRule.HOUSEHOLD_TOO_SMALL,
								HouseholdLogicRule.HOUSEHOLD_COUNT_FIELD),
						violation(HouseholdLogicRule.CODE, HouseholdLogicRule.COLLEGE_EXCEEDS_HOUSEHOLD,
								HouseholdLogicRule.COLLEGE_FIELD)),
				permutation("a lowercase state fails only the state rule",
						Applications.builder().state("ca").build(),
						violation(StateCodeRule.CODE, StateCodeRule.INVALID, StateCodeRule.FIELD)),
				permutation("a married student without a spouse fails only marital status",
						Applications.builder().maritalStatus(MaritalStatus.MARRIED).build(),
						violation(MaritalStatusRule.CODE, MaritalStatusRule.SPOUSE_REQUIRED,
								MaritalStatusRule.SPOUSE_FIELD)),
				permutation("a blank spouse ssn is a marital-status failure and not an ssn failure",
						Applications.builder()
								.maritalStatus(MaritalStatus.MARRIED)
								.spouse(new SpouseInfo("Pat", "  "))
								.build(),
						violation(MaritalStatusRule.CODE, MaritalStatusRule.SPOUSE_REQUIRED,
								MaritalStatusRule.SPOUSE_FIELD)),
				permutation("an unrecognized marital status fails only that rule",
						Applications.builder().maritalStatus("divorced").build(),
						violation(MaritalStatusRule.CODE, MaritalStatusRule.STATUS_INVALID,
								MaritalStatusRule.STATUS_FIELD)),
				permutation("a married student with an invalid spouse ssn fails only ssn",
						Applications.builder()
								.maritalStatus(MaritalStatus.MARRIED)
								.spouse(new SpouseInfo("Pat", "not-a-ssn"))
								.build(),
						violation(SsnFormatRule.CODE, SsnFormatRule.INVALID, SsnFormatRule.SPOUSE_FIELD)),
				permutation("two invalid ssns stay on the ssn rule when the spouse name is present",
						Applications.builder()
								.ssn("bad")
								.maritalStatus(MaritalStatus.MARRIED)
								.spouse(new SpouseInfo("Pat", "worse"))
								.build(),
						violation(SsnFormatRule.CODE, SsnFormatRule.INVALID, SsnFormatRule.STUDENT_FIELD),
						violation(SsnFormatRule.CODE, SsnFormatRule.INVALID, SsnFormatRule.SPOUSE_FIELD)),
				permutation("two negative incomes on an independent student skip parent-income required",
						Applications.builder()
								.dependencyStatus("independent")
								.income(new Income(new BigDecimal("-1"), new BigDecimal("-2")))
								.build(),
						violation(IncomeNonNegativeRule.CODE, IncomeNonNegativeRule.NEGATIVE,
								IncomeNonNegativeRule.STUDENT_FIELD),
						violation(IncomeNonNegativeRule.CODE, IncomeNonNegativeRule.NEGATIVE,
								IncomeNonNegativeRule.PARENT_FIELD)),
				permutation("the assignment sample fails every rule once",
						Applications.invalidSample(),
						violation(StudentAgeRule.CODE, StudentAgeRule.TOO_YOUNG, StudentAgeRule.FIELD),
						violation(SsnFormatRule.CODE, SsnFormatRule.INVALID, SsnFormatRule.STUDENT_FIELD),
						violation(DependentParentIncomeRule.CODE, DependentParentIncomeRule.PARENT_INCOME_REQUIRED,
								DependentParentIncomeRule.PARENT_INCOME_FIELD),
						violation(IncomeNonNegativeRule.CODE, IncomeNonNegativeRule.NEGATIVE,
								IncomeNonNegativeRule.STUDENT_FIELD),
						violation(HouseholdLogicRule.CODE, HouseholdLogicRule.COLLEGE_EXCEEDS_HOUSEHOLD,
								HouseholdLogicRule.COLLEGE_FIELD),
						violation(StateCodeRule.CODE, StateCodeRule.INVALID, StateCodeRule.FIELD),
						violation(MaritalStatusRule.CODE, MaritalStatusRule.SPOUSE_REQUIRED,
								MaritalStatusRule.SPOUSE_FIELD)),
				permutation("a missing application fails each rule's required field",
						null,
						violation(StudentAgeRule.CODE, StudentAgeRule.DATE_REQUIRED, StudentAgeRule.FIELD),
						violation(SsnFormatRule.CODE, SsnFormatRule.REQUIRED, SsnFormatRule.STUDENT_FIELD),
						violation(DependentParentIncomeRule.CODE, DependentParentIncomeRule.STATUS_REQUIRED,
								DependentParentIncomeRule.STATUS_FIELD),
						violation(IncomeNonNegativeRule.CODE, IncomeNonNegativeRule.STUDENT_REQUIRED,
								IncomeNonNegativeRule.STUDENT_FIELD),
						violation(HouseholdLogicRule.CODE, HouseholdLogicRule.HOUSEHOLD_REQUIRED,
								HouseholdLogicRule.HOUSEHOLD_FIELD),
						violation(StateCodeRule.CODE, StateCodeRule.INVALID, StateCodeRule.FIELD),
						violation(MaritalStatusRule.CODE, MaritalStatusRule.STATUS_REQUIRED,
								MaritalStatusRule.STATUS_FIELD)),
				permutation("each rule can fail on a different clause than the assignment sample",
						Applications.builder()
								.dateOfBirth("1905-12-01")
								.ssn("bad")
								.dependencyStatus("unknown")
								.maritalStatus("  ")
								.household(null)
								.income(null)
								.state("  ")
								.build(),
						violation(StudentAgeRule.CODE, StudentAgeRule.TOO_OLD, StudentAgeRule.FIELD),
						violation(SsnFormatRule.CODE, SsnFormatRule.INVALID, SsnFormatRule.STUDENT_FIELD),
						violation(DependentParentIncomeRule.CODE, DependentParentIncomeRule.STATUS_INVALID,
								DependentParentIncomeRule.STATUS_FIELD),
						violation(IncomeNonNegativeRule.CODE, IncomeNonNegativeRule.STUDENT_REQUIRED,
								IncomeNonNegativeRule.STUDENT_FIELD),
						violation(HouseholdLogicRule.CODE, HouseholdLogicRule.HOUSEHOLD_REQUIRED,
								HouseholdLogicRule.HOUSEHOLD_FIELD),
						violation(StateCodeRule.CODE, StateCodeRule.INVALID, StateCodeRule.FIELD),
						violation(MaritalStatusRule.CODE, MaritalStatusRule.STATUS_REQUIRED,
								MaritalStatusRule.STATUS_FIELD)));
	}

	private static Arguments permutation(String name, ApplicationData application, Violation... violations) {
		return Arguments.of(name, application, List.of(violations));
	}

	private static Violation violation(String code, String message, String field) {
		return new Violation(code, message, field);
	}

	private static EditRuleEngine engine(EditRule... rules) {
		List<EditRule> ordered = List.of(rules);
		return new EditRuleEngine(() -> ordered);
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
