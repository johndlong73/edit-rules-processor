package com.gdit.applications.editrules.domain;

public record Violation(String ruleCode, String message, String fieldPath) {
}
