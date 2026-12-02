package com.gdit.applications.editrules.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.gdit.applications.editrules.rules.EditRuleEngine;

@WebMvcTest(controllers = ValidationController.class)
@Import(ApiExceptionHandler.class)
class ValidationFailureMvcTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private EditRuleEngine engine;

	@Test
	void returnsAFixedMessageWhenTheEngineFails() throws Exception {
		when(engine.validate(any())).thenThrow(new IllegalStateException("boom"));
		mockMvc.perform(post("/api/v1/applications/validate")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{}"))
				.andExpect(status().isInternalServerError())
				.andExpect(jsonPath("$.error").value("Internal Server Error"))
				.andExpect(jsonPath("$.message").value("An unexpected error occurred while processing the application"));
	}

}
