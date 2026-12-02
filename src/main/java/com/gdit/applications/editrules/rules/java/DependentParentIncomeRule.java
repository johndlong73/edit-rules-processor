package com.gdit.applications.editrules.rules.java;

import java.util.List;

import org.springframework.core.annotation.Order;

import com.gdit.applications.editrules.domain.ApplicationData;
import com.gdit.applications.editrules.domain.Income;
import com.gdit.applications.editrules.domain.Violation;
import com.gdit.applications.editrules.rules.EditRule;
import com.gdit.applications.editrules.rules.JavaEditRule;

@JavaEditRule
@Order(3)
public class DependentParentIncomeRule implements EditRule {

	public static final String CODE = "E003";

	public static final String STATUS_REQUIRED = "Dependency status is required";

	public static final String STATUS_INVALID = "Dependency status must be dependent or independent";

	public static final String PARENT_INCOME_REQUIRED = "Parent income is required when the student is dependent";

	public static final String STATUS_FIELD = "dependencyStatus";

	public static final String PARENT_INCOME_FIELD = "income.parentIncome";

	@Override
	public String code() {
		return CODE;
	}

	@Override
	public List<Violation> evaluate(ApplicationData application) {
		String status = application == null ? null : application.dependencyStatus();
		if (status == null || status.isBlank()) {
			return List.of(new Violation(CODE, STATUS_REQUIRED, STATUS_FIELD));
		}
		if (!"dependent".equals(status) && !"independent".equals(status)) {
			return List.of(new Violation(CODE, STATUS_INVALID, STATUS_FIELD));
		}
		if ("independent".equals(status)) {
			return List.of();
		}
		Income income = application.income();
		if (income == null || income.parentIncome() == null) {
			return List.of(new Violation(CODE, PARENT_INCOME_REQUIRED, PARENT_INCOME_FIELD));
		}
		return List.of();
	}

}
