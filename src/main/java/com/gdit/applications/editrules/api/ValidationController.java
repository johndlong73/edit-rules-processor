package com.gdit.applications.editrules.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gdit.applications.editrules.domain.ApplicationData;
import com.gdit.applications.editrules.domain.ValidationResult;
import com.gdit.applications.editrules.domain.Violation;
import com.gdit.applications.editrules.rules.EditRuleEngine;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/applications")
@Tag(name = "Validation", description = "Validate FAFSA application data against edit rules")
public class ValidationController {

	private static final Logger log = LoggerFactory.getLogger(ValidationController.class);

	private final EditRuleEngine engine;

	public ValidationController(EditRuleEngine engine) {
		this.engine = engine;
	}

	@PostMapping(path = "/validate", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(operationId = "validateApplication", summary = "Validate a FAFSA application")
	public ValidationResult validate(@RequestBody ApplicationData application) {
		log.info("Validating application");
		ValidationResult result = engine.validate(application);
		if (!result.valid()) {
			log.warn("Validation failed ruleCodes={}", result.violations().stream().map(Violation::ruleCode).toList());
		}
		return result;
	}

}
