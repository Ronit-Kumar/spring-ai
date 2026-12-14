package com.ronit.springai.web;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Turns a failed structured-output call into a clean 422 response instead of a 500 with a stack trace.
 * The details (what the model actually sent) go to the log, not to the caller.
 */
@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(ModelOutputException.class)
	ProblemDetail handleModelOutput(ModelOutputException e) {
		log.warn("Structured output failed: {}", e.getMessage(), e.getCause());
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT,
				"The model could not produce a valid answer for this input. Try rephrasing it.");
		problem.setTitle("Model output invalid");
		return problem;
	}

}
