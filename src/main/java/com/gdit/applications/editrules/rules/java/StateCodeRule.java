package com.gdit.applications.editrules.rules.java;

import java.util.List;
import java.util.Set;

import org.springframework.core.annotation.Order;

import com.gdit.applications.editrules.domain.ApplicationData;
import com.gdit.applications.editrules.domain.Violation;
import com.gdit.applications.editrules.rules.EditRule;
import com.gdit.applications.editrules.rules.JavaEditRule;

@JavaEditRule
@Order(6)
public class StateCodeRule implements EditRule {

	public static final String CODE = "E006";

	public static final String INVALID = "State code must be a valid US state abbreviation";

	public static final String FIELD = "stateOfResidence";

	static final Set<String> STATES = Set.of(
			"AL", "AK", "AZ", "AR", "CA", "CO", "CT", "DE", "DC", "FL",
			"GA", "HI", "ID", "IL", "IN", "IA", "KS", "KY", "LA", "ME",
			"MD", "MA", "MI", "MN", "MS", "MO", "MT", "NE", "NV", "NH",
			"NJ", "NM", "NY", "NC", "ND", "OH", "OK", "OR", "PA", "RI",
			"SC", "SD", "TN", "TX", "UT", "VT", "VA", "WA", "WV", "WI", "WY");

	@Override
	public String code() {
		return CODE;
	}

	@Override
	public List<Violation> evaluate(ApplicationData application) {
		String state = application == null ? null : application.stateOfResidence();
		if (state == null || state.isBlank() || !STATES.contains(state)) {
			return List.of(new Violation(CODE, INVALID, FIELD));
		}
		return List.of();
	}

}
