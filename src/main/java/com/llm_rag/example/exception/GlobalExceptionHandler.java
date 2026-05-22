package com.llm_rag.example.exception;

import com.llm_rag.example.dto.ErrorDetails;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Catches RuntimeExceptions. LangChain4j throws RuntimeExceptions when
     * down-stream LLM providers (Google Gemini) return HTTP errors (like 404, 403, 429).
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorDetails> handleLangChainRuntimeException(RuntimeException ex, HttpServletRequest request) {

        String exceptionMessage = ex.getMessage();
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        String errorType = "AI_ENGINE_ERROR";

        // Let's add a bit of intelligence to intercept Gemini HTTP API issues cleanly
        if (exceptionMessage != null && exceptionMessage.contains("HTTP error")) {
            errorType = "GEMINI_API_FAILURE";
            status = HttpStatus.BAD_GATEWAY; // 502 Bad Gateway fits external API drops perfectly
        }

        ErrorDetails details = new ErrorDetails(
                status.value(),
                errorType,
                exceptionMessage,
                request.getRequestURI()
        );

        return new ResponseEntity<>(details, status);
    }

    /**
     * Fallback safety net handler for any other unhandled general exceptions
     * (e.g., NullPointerException, IllegalArgumentException).
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDetails> handleAllOtherExceptions(Exception ex, HttpServletRequest request) {

        ErrorDetails details = new ErrorDetails(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "INTERNAL_SERVER_ERROR",
                "An unexpected internal error occurred: " + ex.getMessage(),
                request.getRequestURI()
        );

        return new ResponseEntity<>(details, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}