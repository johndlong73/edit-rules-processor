package com.gdit.applications.editrules.rules;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.gdit.applications.editrules.domain.ApplicationData;
import com.gdit.applications.editrules.domain.ValidationResult;
import com.gdit.applications.editrules.domain.Violation;

@Service
public class EditRuleEngine {

	private static final Logger log = LoggerFactory.getLogger(EditRuleEngine.class);

	private final RuleProvider ruleProvider;

	public EditRuleEngine(RuleProvider ruleProvider) {
		this.ruleProvider = ruleProvider;
	}

	public ValidationResult validate(ApplicationData application) {
		List<Violation> violations = new ArrayList<>();
		for (EditRule rule : ruleProvider.rules()) {
			violations.addAll(evaluate(rule, application));
		}
		return new ValidationResult(violations.isEmpty(), List.copyOf(violations));
	}

	private List<Violation> evaluate(EditRule rule, ApplicationData application) {
		List<Violation> found = rule.evaluate(application);
		log.debug("rule={} violationCount={}", rule.code(), found.size());
		return found;
	}

}
