package com.gdit.applications.editrules.domain;

import java.util.List;

public record ValidationResult(boolean valid, List<Violation> violations) {

	public ValidationResult {
		violations = List.copyOf(violations);
	}

}
