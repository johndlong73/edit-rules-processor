package com.gdit.applications.editrules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import com.gdit.applications.editrules.rules.EditRule;
import com.gdit.applications.editrules.rules.RuleProvider;
import com.gdit.applications.editrules.rules.java.JavaRuleProvider;

@SpringBootTest
@AutoConfigureMockMvc
class EditRulesProcessorApplicationTests {

	@Autowired
	private RuleProvider ruleProvider;

	@Autowired
	private MockMvc mockMvc;

	@Test
	void loadsTheJavaRuleProviderInOrder() {
		assertInstanceOf(JavaRuleProvider.class, ruleProvider);
		assertEquals(List.of("E001", "E002", "E003", "E004", "E005", "E006", "E007"),
				ruleProvider.rules().stream().map(EditRule::code).toList());
	}

	@Test
	void exposesHealthAndPrometheus() throws Exception {
		mockMvc.perform(get("/actuator/health")).andExpect(status().isOk());
		mockMvc.perform(get("/actuator/prometheus")).andExpect(status().isOk());
	}

}
