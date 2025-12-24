package com.parihara.parihara.advice;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.parihara.parihara.dto.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException ex
    ) throws IOException {

        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");

        ApiErrorResponse error = new ApiErrorResponse(
                403,
                "Forbidden",
                ex.getMessage(),
                request.getRequestURI()
        );

        new ObjectMapper().writeValue(response.getWriter(), error);
    }
}

