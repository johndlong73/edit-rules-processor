package com.gdit.applications.editrules.rules.java;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.core.annotation.Order;

import com.gdit.applications.editrules.domain.ApplicationData;
import com.gdit.applications.editrules.domain.Income;
import com.gdit.applications.editrules.domain.Violation;
import com.gdit.applications.editrules.rules.EditRule;
import com.gdit.applications.editrules.rules.JavaEditRule;

@JavaEditRule
@Order(4)
public class IncomeNonNegativeRule implements EditRule {

	public static final String CODE = "E004";

	public static final String STUDENT_REQUIRED = "Student income is required";

	public static final String NEGATIVE = "Income values cannot be negative";

	public static final String STUDENT_FIELD = "income.studentIncome";

	public static final String PARENT_FIELD = "income.parentIncome";

	@Override
	public String code() {
		return CODE;
	}

	@Override
	public List<Violation> evaluate(ApplicationData application) {
		List<Violation> violations = new ArrayList<>();
		Income income = application == null ? null : application.income();
		if (income == null || income.studentIncome() == null) {
			violations.add(new Violation(CODE, STUDENT_REQUIRED, STUDENT_FIELD));
		}
		else if (income.studentIncome().signum() < 0) {
			violations.add(new Violation(CODE, NEGATIVE, STUDENT_FIELD));
		}
		if (income != null && isNegative(income.parentIncome())) {
			violations.add(new Violation(CODE, NEGATIVE, PARENT_FIELD));
		}
		return List.copyOf(violations);
	}

	private static boolean isNegative(BigDecimal value) {
		return value != null && value.signum() < 0;
	}

}
