package com.gdit.applications.editrules.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.gdit.applications.editrules.support.Applications;

@SpringBootTest
@AutoConfigureMockMvc
@Import(ValidationControllerTest.FixedClockConfig.class)
class ValidationControllerTest {

	private static final String VALID = """
			{
			  "studentInfo": {
			    "firstName": "Jane",
			    "lastName": "Smith",
			    "ssn": "123-45-6789",
			    "dateOfBirth": "2003-05-15"
			  },
			  "dependencyStatus": "dependent",
			  "maritalStatus": "single",
			  "household": { "numberInHousehold": 4, "numberInCollege": 1 },
			  "income": { "studentIncome": 5000, "parentIncome": 65000 },
			  "stateOfResidence": "CA",
			  "ignored": true
			}
			""";

	private static final String INVALID = """
			{
			  "studentInfo": {
			    "firstName": "John",
			    "lastName": "Doe",
			    "ssn": "invalid",
			    "dateOfBirth": "2015-01-01"
			  },
			  "dependencyStatus": "dependent",
			  "maritalStatus": "married",
			  "household": { "numberInHousehold": 2, "numberInCollege": 5 },
			  "income": { "studentIncome": -1000 },
			  "stateOfResidence": "XX"
			}
			""";

	private static final String MULTIPLE_PER_RULE = """
			{
			  "studentInfo": { "ssn": "bad", "dateOfBirth": "2000-01-01" },
			  "dependencyStatus": "independent",
			  "maritalStatus": "married",
			  "spouseInfo": { "firstName": "Pat", "ssn": "also-bad" },
			  "household": { "numberInHousehold": 2, "numberInCollege": 1 },
			  "income": { "studentIncome": -1, "parentIncome": -2 },
			  "stateOfResidence": "CA"
			}
			""";

	@Autowired
	private MockMvc mockMvc;

	@Test
	void acceptsAValidApplication() throws Exception {
		mockMvc.perform(post("/api/v1/applications/validate").contentType(MediaType.APPLICATION_JSON).content(VALID))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.valid").value(true))
				.andExpect(jsonPath("$.violations").isEmpty());
	}

	@Test
	void reportsEveryViolationInTheAssignmentSample() throws Exception {
		mockMvc.perform(post("/api/v1/applications/validate").contentType(MediaType.APPLICATION_JSON).content(INVALID))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.valid").value(false))
				.andExpect(jsonPath("$.violations.length()").value(7))
				.andExpect(jsonPath("$.violations[0].ruleCode").value("E001"))
				.andExpect(jsonPath("$.violations[0].message").value("Student must be at least 14 years old"))
				.andExpect(jsonPath("$.violations[0].fieldPath").value("studentInfo.dateOfBirth"))
				.andExpect(jsonPath("$.violations[1].ruleCode").value("E002"))
				.andExpect(jsonPath("$.violations[1].message")
						.value("SSN format is invalid. Must be 9 digits (optionally separated by dashes)"))
				.andExpect(jsonPath("$.violations[1].fieldPath").value("studentInfo.ssn"))
				.andExpect(jsonPath("$.violations[2].ruleCode").value("E003"))
				.andExpect(jsonPath("$.violations[3].ruleCode").value("E004"))
				.andExpect(jsonPath("$.violations[3].fieldPath").value("income.studentIncome"))
				.andExpect(jsonPath("$.violations[4].ruleCode").value("E005"))
				.andExpect(jsonPath("$.violations[5].ruleCode").value("E006"))
				.andExpect(jsonPath("$.violations[6].ruleCode").value("E007"))
				.andExpect(jsonPath("$.violations[1].message").value(not(containsString("123"))));
	}

	@Test
	void reportsMultipleViolationsForTheSameRule() throws Exception {
		mockMvc.perform(post("/api/v1/applications/validate").contentType(MediaType.APPLICATION_JSON).content(MULTIPLE_PER_RULE))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.valid").value(false))
				.andExpect(jsonPath("$.violations.length()").value(4))
				.andExpect(jsonPath("$.violations[0].ruleCode").value("E002"))
				.andExpect(jsonPath("$.violations[0].fieldPath").value("studentInfo.ssn"))
				.andExpect(jsonPath("$.violations[1].ruleCode").value("E002"))
				.andExpect(jsonPath("$.violations[1].fieldPath").value("spouseInfo.ssn"))
				.andExpect(jsonPath("$.violations[2].ruleCode").value("E004"))
				.andExpect(jsonPath("$.violations[2].fieldPath").value("income.studentIncome"))
				.andExpect(jsonPath("$.violations[3].ruleCode").value("E004"))
				.andExpect(jsonPath("$.violations[3].fieldPath").value("income.parentIncome"));
	}

	@Test
	void rejectsMalformedJson() throws Exception {
		mockMvc.perform(post("/api/v1/applications/validate").contentType(MediaType.APPLICATION_JSON).content("{"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("Bad Request"))
				.andExpect(jsonPath("$.message").value(startsWith("Failed to parse request body")));
	}

	@Test
	void rejectsAnEmptyBody() throws Exception {
		mockMvc.perform(post("/api/v1/applications/validate").contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("Bad Request"));
	}

	@Test
	void rejectsAValueThatCannotBind() throws Exception {
		String body = VALID.replace("\"studentIncome\": 5000", "\"studentIncome\": \"abc\"");
		mockMvc.perform(post("/api/v1/applications/validate").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value(startsWith("Failed to parse request body")));
	}

	@Test
	void leavesFrameworkStatusCodesInPlace() throws Exception {
		mockMvc.perform(get("/api/v1/applications/validate"))
				.andExpect(status().isMethodNotAllowed());
	}

	@TestConfiguration
	static class FixedClockConfig {

		@Bean
		@Primary
		Clock fixedClock() {
			return Applications.CLOCK;
		}

	}

}
