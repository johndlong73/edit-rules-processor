package com.gdit.applications.editrules.rules.java;

import java.util.List;

import org.springframework.core.annotation.Order;

import com.gdit.applications.editrules.domain.ApplicationData;
import com.gdit.applications.editrules.domain.SpouseInfo;
import com.gdit.applications.editrules.domain.Violation;
import com.gdit.applications.editrules.rules.EditRule;
import com.gdit.applications.editrules.rules.JavaEditRule;

@JavaEditRule
@Order(7)
public class MaritalStatusRule implements EditRule {

	public static final String CODE = "E007";

	public static final String STATUS_REQUIRED = "Marital status is required";

	public static final String STATUS_INVALID = "Marital status must be single or married";

	public static final String SPOUSE_REQUIRED = "Spouse information is required when marital status is married";

	public static final String STATUS_FIELD = "maritalStatus";

	public static final String SPOUSE_FIELD = "spouseInfo";

	@Override
	public String code() {
		return CODE;
	}

	@Override
	public List<Violation> evaluate(ApplicationData application) {
		String status = application == null ? null : application.maritalStatus();
		if (status == null || status.isBlank()) {
			return List.of(new Violation(CODE, STATUS_REQUIRED, STATUS_FIELD));
		}
		if (!"single".equals(status) && !"married".equals(status)) {
			return List.of(new Violation(CODE, STATUS_INVALID, STATUS_FIELD));
		}
		if ("single".equals(status)) {
			return List.of();
		}
		SpouseInfo spouse = application.spouseInfo();
		if (spouse == null || isBlank(spouse.firstName()) || isBlank(spouse.ssn())) {
			return List.of(new Violation(CODE, SPOUSE_REQUIRED, SPOUSE_FIELD));
		}
		return List.of();
	}

	private static boolean isBlank(String value) {
		return value == null || value.isBlank();
	}

}
