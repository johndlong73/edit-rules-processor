package com.gdit.applications.editrules.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.gdit.applications.editrules.domain.ErrorResponse;

@RestControllerAdvice
public class ApiExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

	@ExceptionHandler(HttpMessageNotReadableException.class)
	ResponseEntity<ErrorResponse> unreadable(HttpMessageNotReadableException exception) {
		log.warn("Rejected unreadable request body");
		Throwable cause = exception.getMostSpecificCause();
		String causeMessage = cause.getMessage();
		String detail = (causeMessage == null || causeMessage.isBlank())
				? "Failed to parse request body"
				: "Failed to parse request body: " + causeMessage;
		return ResponseEntity.badRequest().body(new ErrorResponse("Bad Request", detail));
	}

	@ExceptionHandler(Exception.class)
	ResponseEntity<ErrorResponse> unexpected(Exception exception) throws Exception {
		if (exception instanceof org.springframework.web.ErrorResponse) {
			throw exception;
		}
		log.error("Unexpected error while processing the application", exception);
		return ResponseEntity.internalServerError()
				.body(new ErrorResponse(
						"Internal Server Error",
						"An unexpected error occurred while processing the application"));
	}

}
