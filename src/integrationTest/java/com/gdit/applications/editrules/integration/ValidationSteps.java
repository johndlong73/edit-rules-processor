package com.gdit.applications.editrules.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.web.client.RestClient;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

public class ValidationSteps {

	private final RestClient client;

	private final JsonMapper jsonMapper;

	private ResponseEntity<JsonNode> response;

	ValidationSteps(JsonMapper jsonMapper, @Value("${local.server.port}") int port) {
		this.jsonMapper = jsonMapper;
		this.client = RestClient.builder()
				.baseUrl("http://127.0.0.1:" + port)
				.configureMessageConverters(converters -> converters.withJsonConverter(new JacksonJsonHttpMessageConverter(jsonMapper)))
				.build();
	}

	@When("the client submits this application")
	public void theClientSubmitsThisApplication(String applicationJson) {
		JsonNode payload = jsonMapper.readTree(applicationJson);
		response = client.post()
				.uri("/api/v1/applications/validate")
				.contentType(MediaType.APPLICATION_JSON)
				.body(payload)
				.retrieve()
				.toEntity(JsonNode.class);
	}

	@Then("the response status is {int}")
	public void theResponseStatusIs(int status) {
		assertNotNull(response);
		assertEquals(status, response.getStatusCode().value());
	}

	@Then("the application is valid")
	public void theApplicationIsValid() {
		assertTrue(body().path("valid").asBoolean());
	}

	@Then("the application is invalid")
	public void theApplicationIsInvalid() {
		assertFalse(body().path("valid").asBoolean());
	}

	@Then("there are no violations")
	public void thereAreNoViolations() {
		JsonNode violations = body().path("violations");
		assertTrue(violations.isArray());
		assertEquals(0, violations.size());
	}

	@Then("the violations are")
	public void theViolationsAre(DataTable table) {
		JsonNode violations = body().path("violations");
		List<Map<String, String>> expected = table.asMaps();
		assertEquals(expected.size(), violations.size());
		for (int index = 0; index < expected.size(); index++) {
			JsonNode actual = violations.get(index);
			Map<String, String> row = expected.get(index);
			assertEquals(row.get("ruleCode"), actual.path("ruleCode").asString());
			assertEquals(row.get("message"), actual.path("message").asString());
			assertEquals(row.get("fieldPath"), actual.path("fieldPath").asString());
		}
	}

	private JsonNode body() {
		assertNotNull(response);
		JsonNode body = response.getBody();
		assertNotNull(body);
		return body;
	}

}
