package uk.ac.ed.acp.cw2.advice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    //Handles validation errors from @Valid annotation
    //Logs detailed error information but returns only 400 status to client
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Void> handleValidationException(MethodArgumentNotValidException e) {
        logger.warn("Input failed validation");

        //Log each validation error based on the customised message
        e.getBindingResult().getFieldErrors().forEach(error -> {
            logger.warn("Validation error - Field: {}, Rejected value: {}, Message: {}",
                    error.getField(),
                    error.getRejectedValue(),
                    error.getDefaultMessage());
        });

        //Log nested object errors
        e.getBindingResult().getAllErrors().forEach(error -> {
            if (!(error instanceof FieldError)) {
                logger.warn("Object validation error: {}", error.getDefaultMessage());
            }
        });

        //Only return 400 status to client and no error details exposed
        return ResponseEntity.badRequest().build();
    }


    //Handles syntax errors in JSON
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Void> handleBadJson(HttpMessageNotReadableException e) {
        logger.warn("Malformed JSON received: {}", e.getMessage());
        logger.debug("Full exception:", e);
        return ResponseEntity.badRequest().build();
    }


    //Handles any other unexpected errors that needs to be fixed
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Void> handleGenericException(Exception e) {
        logger.error("Unexpected error: {}", e.getMessage(), e);
        logger.error("Exception type: {}", e.getClass().getName());
        return ResponseEntity.badRequest().build();
    }
}
