package com.biosign.exception;

public class DuplicatePhoneException extends RuntimeException {

    private static final long serialVersionUID = 1L;

	public DuplicatePhoneException(String message) {
        super(message);
    }

}
