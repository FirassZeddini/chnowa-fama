package com.chnowafama.backend.exception;

/** Thrown when a request violates a domain input rule (mapped to HTTP 400). */
public class BadRequestException extends RuntimeException {

	public BadRequestException(String message) {
		super(message);
	}
}
