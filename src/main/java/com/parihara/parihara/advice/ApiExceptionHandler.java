package com.parihara.parihara.advice;

import com.parihara.parihara.dto.ApiErrorResponse;
import com.parihara.parihara.exceptions.ComplaintExceptions;
import com.parihara.parihara.exceptions.JwtAuthenticationExceptions;
import com.parihara.parihara.exceptions.UserExceptions;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ComplaintExceptions.class)
    public ResponseEntity<ApiErrorResponse> handleComplaintNotFound(
            ComplaintExceptions ex,
            HttpServletRequest request) {

        ApiErrorResponse error = new ApiErrorResponse(
                404,
                "Not Found",
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(UserExceptions.class)
    public ResponseEntity<ApiErrorResponse> handleUser(
            UserExceptions ex, HttpServletRequest request) {

        ApiErrorResponse error = new ApiErrorResponse(
                404, "Not Found", ex.getMessage(), request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(JwtAuthenticationExceptions.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDenied(
            JwtAuthenticationExceptions ex,
            HttpServletRequest request) {

        ApiErrorResponse error = new ApiErrorResponse(
                403,
                "Forbidden",
                "You do not have permission to access this resource",
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

}

