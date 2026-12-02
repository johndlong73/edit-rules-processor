package com.gdit.applications.editrules.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;

import com.gdit.applications.editrules.domain.ErrorResponse;

class ApiExceptionHandlerTest {

	private final ApiExceptionHandler handler = new ApiExceptionHandler();

	@Test
	void describesAParseFailure() {
		HttpMessageNotReadableException exception = new HttpMessageNotReadableException("wrapper",
				new IllegalStateException("Unexpected end-of-input"), input());
		ResponseEntity<ErrorResponse> response = handler.unreadable(exception);
		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertEquals("Bad Request", response.getBody().error());
		assertEquals("Failed to parse request body: Unexpected end-of-input", response.getBody().message());
	}

	@Test
	void omitsABlankParseCause() {
		HttpMessageNotReadableException blank = new HttpMessageNotReadableException("wrapper",
				new IllegalStateException("   "), input());
		assertEquals("Failed to parse request body", handler.unreadable(blank).getBody().message());

		HttpMessageNotReadableException missing = new HttpMessageNotReadableException("wrapper",
				new IllegalStateException((String) null), input());
		assertEquals("Failed to parse request body", handler.unreadable(missing).getBody().message());
	}

	@Test
	void returnsAFixedMessageForUnexpectedFailures() throws Exception {
		ResponseEntity<ErrorResponse> response = handler.unexpected(new IllegalStateException("boom"));
		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
		assertEquals("Internal Server Error", response.getBody().error());
		assertEquals("An unexpected error occurred while processing the application", response.getBody().message());
		assertFalse(response.getBody().message().contains("boom"));
	}

	private static HttpInputMessage input() {
		return new HttpInputMessage() {
			@Override
			public org.springframework.http.HttpHeaders getHeaders() {
				return new org.springframework.http.HttpHeaders();
			}

			@Override
			public java.io.InputStream getBody() {
				return java.io.InputStream.nullInputStream();
			}
		};
	}

	@Test
	void rethrowsFrameworkResponses() {
		assertThrows(HttpRequestMethodNotSupportedException.class,
				() -> handler.unexpected(new HttpRequestMethodNotSupportedException("GET")));
	}

}
