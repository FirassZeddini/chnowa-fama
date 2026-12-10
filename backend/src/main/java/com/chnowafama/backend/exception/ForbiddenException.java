package com.chnowafama.backend.exception;

/** Thrown when an authenticated user violates an approval or ownership rule (mapped to HTTP 403). */
public class ForbiddenException extends RuntimeException {

	public ForbiddenException(String message) {
		super(message);
	}
}
