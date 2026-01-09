package Kuza.Capital.Finance.common.configuration.exceptionHandler;


import Kuza.Capital.Finance.common.configuration.response.StandardResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<StandardResponse<Map<String, String>>> handleValidationError(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(err -> errors.put(err.getField(), err.getDefaultMessage()));

        return ResponseEntity.badRequest().body(
                new StandardResponse<>(
                        HttpStatus.BAD_REQUEST.value(),
                        "Validation failed",
                        request.getRequestURI(),
                        errors
                )
        );
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<StandardResponse<Object>> handleBadRequest(
            RuntimeException ex,
            HttpServletRequest request) {

        return ResponseEntity.badRequest().body(
                StandardResponse.error(
                        HttpStatus.BAD_REQUEST.value(),
                        ex.getMessage(),
                        request.getRequestURI()
                )
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<StandardResponse<Object>> handleGeneral(
            Exception ex,
            HttpServletRequest request) {

        String errorMessage = ex.getMessage() != null ? ex.getMessage() : "Unexpected error";

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                StandardResponse.error(
                        HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        errorMessage,
                        request.getRequestURI()
                )
        );
    }
}
