package com.parihara.parihara.exceptions;

public class JwtAuthenticationExceptions extends RuntimeException {
    public JwtAuthenticationExceptions(String message) {
        super(message);
    }

    public JwtAuthenticationExceptions(String msg, Throwable cause) {
        super(msg, cause);
    }
}
