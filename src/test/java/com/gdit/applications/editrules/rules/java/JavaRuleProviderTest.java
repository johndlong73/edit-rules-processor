package com.gdit.applications.editrules.rules.java;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.core.annotation.Order;

import com.gdit.applications.editrules.domain.ApplicationData;
import com.gdit.applications.editrules.domain.Violation;
import com.gdit.applications.editrules.rules.EditRule;

class JavaRuleProviderTest {

	@Test
	void sortsRulesByOrderAndExposesAnImmutableList() {
		JavaRuleProvider provider = new JavaRuleProvider(List.of(new Later(), new Earlier()));
		assertEquals(List.of("E001", "E007"), provider.rules().stream().map(EditRule::code).toList());
		assertThrows(UnsupportedOperationException.class, () -> provider.rules().add(new Earlier()));
		assertTrue(new JavaRuleProvider(List.of()).rules().isEmpty());
	}

	@Order(7)
	private static final class Later implements EditRule {

		@Override
		public String code() {
			return "E007";
		}

		@Override
		public List<Violation> evaluate(ApplicationData application) {
			return List.of();
		}

	}

	@Order(1)
	private static final class Earlier implements EditRule {

		@Override
		public String code() {
			return "E001";
		}

		@Override
		public List<Violation> evaluate(ApplicationData application) {
			return List.of();
		}

	}

}
