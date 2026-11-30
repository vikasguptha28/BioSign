package com.biosign.exception;

public class DuplicateGovernmentIdException extends RuntimeException {

    private static final long serialVersionUID = 1L;

	public DuplicateGovernmentIdException(String message) {
        super(message);
    }

}