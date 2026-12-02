package com.gdit.applications.editrules.support;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import com.gdit.applications.editrules.domain.ApplicationData;
import com.gdit.applications.editrules.domain.Household;
import com.gdit.applications.editrules.domain.Income;
import com.gdit.applications.editrules.domain.MaritalStatus;
import com.gdit.applications.editrules.domain.StudentInfo;

public final class Applications {

	public static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-01T15:00:00Z"), ZoneOffset.UTC);

	private Applications() {
	}

	public static ApplicationData valid() {
		return new ApplicationData(
				new StudentInfo("Jane", "Smith", "123456789", "2003-05-15"),
				"dependent",
				MaritalStatus.SINGLE.value(),
				null,
				new Household(4, 1),
				new Income(new BigDecimal("5000"), new BigDecimal("65000")),
				"CA");
	}

	public static ApplicationData invalidSample() {
		return new ApplicationData(
				new StudentInfo("John", "Doe", "invalid", "2015-01-01"),
				"dependent",
				MaritalStatus.MARRIED.value(),
				null,
				new Household(2, 5),
				new Income(new BigDecimal("-1000"), null),
				"XX");
	}

}
