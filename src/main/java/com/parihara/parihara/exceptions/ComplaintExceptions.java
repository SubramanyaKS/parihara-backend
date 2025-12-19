package com.parihara.parihara.exceptions;

public class ComplaintExceptions extends RuntimeException {
    public ComplaintExceptions(String message) {
        super(message);
    }

    public ComplaintExceptions(String message, Throwable cause) {
        super(message, cause);
    }
}
