package com.ronit.springai.web;

/** The model's reply could not be turned into the expected record, even after the retries. */
public class ModelOutputException extends RuntimeException {

	public ModelOutputException(String message, Throwable cause) {
		super(message, cause);
	}

}
