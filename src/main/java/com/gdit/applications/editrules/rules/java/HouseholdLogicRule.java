package com.gdit.applications.editrules.rules.java;

import java.util.ArrayList;
import java.util.List;

import org.springframework.core.annotation.Order;

import com.gdit.applications.editrules.domain.ApplicationData;
import com.gdit.applications.editrules.domain.Household;
import com.gdit.applications.editrules.domain.Violation;
import com.gdit.applications.editrules.rules.EditRule;
import com.gdit.applications.editrules.rules.JavaEditRule;

@JavaEditRule
@Order(5)
public class HouseholdLogicRule implements EditRule {

	public static final String CODE = "E005";

	public static final String HOUSEHOLD_REQUIRED = "Household is required";

	public static final String HOUSEHOLD_COUNT_REQUIRED = "Number in household is required";

	public static final String COLLEGE_COUNT_REQUIRED = "Number in college is required";

	public static final String HOUSEHOLD_TOO_SMALL = "Number in household must be at least 1";

	public static final String COLLEGE_NEGATIVE = "Number in college cannot be negative";

	public static final String COLLEGE_EXCEEDS_HOUSEHOLD = "Number in college cannot exceed number in household";

	public static final String HOUSEHOLD_FIELD = "household";

	public static final String HOUSEHOLD_COUNT_FIELD = "household.numberInHousehold";

	public static final String COLLEGE_FIELD = "household.numberInCollege";

	@Override
	public String code() {
		return CODE;
	}

	@Override
	public List<Violation> evaluate(ApplicationData application) {
		Household household = application == null ? null : application.household();
		if (household == null) {
			return List.of(new Violation(CODE, HOUSEHOLD_REQUIRED, HOUSEHOLD_FIELD));
		}
		List<Violation> violations = new ArrayList<>();
		Integer inHousehold = household.numberInHousehold();
		Integer inCollege = household.numberInCollege();
		if (inHousehold == null) {
			violations.add(new Violation(CODE, HOUSEHOLD_COUNT_REQUIRED, HOUSEHOLD_COUNT_FIELD));
		}
		else if (inHousehold < 1) {
			violations.add(new Violation(CODE, HOUSEHOLD_TOO_SMALL, HOUSEHOLD_COUNT_FIELD));
		}
		if (inCollege == null) {
			violations.add(new Violation(CODE, COLLEGE_COUNT_REQUIRED, COLLEGE_FIELD));
		}
		else if (inCollege < 0) {
			violations.add(new Violation(CODE, COLLEGE_NEGATIVE, COLLEGE_FIELD));
		}
		if (inHousehold != null && inCollege != null && inCollege >= 0 && inCollege > inHousehold) {
			violations.add(new Violation(CODE, COLLEGE_EXCEEDS_HOUSEHOLD, COLLEGE_FIELD));
		}
		return List.copyOf(violations);
	}

}
