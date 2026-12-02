package com.gdit.applications.editrules.rules.java;

import java.util.ArrayList;
import java.util.List;

import org.springframework.core.annotation.AnnotationAwareOrderComparator;

import com.gdit.applications.editrules.rules.EditRule;
import com.gdit.applications.editrules.rules.RuleProvider;

public class JavaRuleProvider implements RuleProvider {

	private final List<EditRule> rules;

	public JavaRuleProvider(List<EditRule> rules) {
		List<EditRule> ordered = new ArrayList<>(rules);
		AnnotationAwareOrderComparator.sort(ordered);
		this.rules = List.copyOf(ordered);
	}

	@Override
	public List<EditRule> rules() {
		return rules;
	}

}
