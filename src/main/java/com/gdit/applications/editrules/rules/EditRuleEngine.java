package com.gdit.applications.editrules.rules;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.gdit.applications.editrules.domain.ApplicationData;
import com.gdit.applications.editrules.domain.ValidationResult;
import com.gdit.applications.editrules.domain.Violation;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;

@Service
public class EditRuleEngine {

	private static final Logger log = LoggerFactory.getLogger(EditRuleEngine.class);

	private final RuleProvider ruleProvider;

	private final ObservationRegistry observationRegistry;

	public EditRuleEngine(RuleProvider ruleProvider, ObservationRegistry observationRegistry) {
		this.ruleProvider = ruleProvider;
		this.observationRegistry = observationRegistry;
	}

	public ValidationResult validate(ApplicationData application) {
		List<Violation> violations = new ArrayList<>();
		for (EditRule rule : ruleProvider.rules()) {
			violations.addAll(evaluate(rule, application));
		}
		return new ValidationResult(violations.isEmpty(), List.copyOf(violations));
	}

	private List<Violation> evaluate(EditRule rule, ApplicationData application) {
		Observation observation = Observation.createNotStarted("edit.rule", observationRegistry)
				.contextualName(rule.code())
				.lowCardinalityKeyValue("rule.code", rule.code())
				.start();
		try (Observation.Scope ignored = observation.openScope()) {
			List<Violation> found = rule.evaluate(application);
			log.debug("rule={} violationCount={}", rule.code(), found.size());
			return found;
		}
		catch (RuntimeException exception) {
			observation.error(exception);
			throw exception;
		}
		finally {
			observation.stop();
		}
	}

}
