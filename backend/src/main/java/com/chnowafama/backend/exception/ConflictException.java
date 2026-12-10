package com.chnowafama.backend.exception;

/** Thrown when creating a resource conflicts with an existing unique record (mapped to HTTP 409). */
public class ConflictException extends RuntimeException {

	public ConflictException(String message) {
		super(message);
	}
}
