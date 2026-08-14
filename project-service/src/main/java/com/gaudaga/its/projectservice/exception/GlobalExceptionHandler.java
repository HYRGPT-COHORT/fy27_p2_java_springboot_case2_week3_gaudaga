package com.gaudaga.its.projectservice.exception;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.gaudaga.its.projectservice.dto.ErrorResponseDTO;
import com.gaudaga.its.projectservice.exception.custom.ProjectAlreadyExistsException;
import com.gaudaga.its.projectservice.exception.custom.ProjectDateTimeParseException;
import com.gaudaga.its.projectservice.exception.custom.ProjectDroppedException;
import com.gaudaga.its.projectservice.exception.custom.ProjectNotFoundException;
import com.gaudaga.its.projectservice.exception.custom.ProjectValidationException;
import com.gaudaga.its.projectservice.exception.custom.UnauthorizedProjectAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Handles GlobalExceptionHandler responsibilities.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Pattern ISO_DATE_PATTERN = Pattern.compile("\\b\\d{4}-\\d{2}-\\d{2}\\b");

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> handleValidationException(MethodArgumentNotValidException ex) {
        String combinedErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .collect(Collectors.joining(", "));

        return buildResponse(HttpStatus.BAD_REQUEST, combinedErrors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseDTO> handleHttpMessageNotReadableException(HttpMessageNotReadableException ex) {
        if (isInvalidDatePayload(ex)) {
            return handleProjectDateTimeParseException(new ProjectDateTimeParseException(
                    buildInvalidDateMessage(ex)
            ));
        }
        return buildResponse(HttpStatus.BAD_REQUEST, "Malformed request body");
    }

    @ExceptionHandler(ProjectDateTimeParseException.class)
    public ResponseEntity<ErrorResponseDTO> handleProjectDateTimeParseException(ProjectDateTimeParseException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponseDTO> handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException ex) {
        String parameterName = ex.getName();
        Class<?> requiredType = ex.getRequiredType();

        if (requiredType != null && Long.class.equals(requiredType)) {
            return buildResponse(HttpStatus.BAD_REQUEST, "Invalid " + parameterName + ". It must be a number.");
        }

        return buildResponse(HttpStatus.BAD_REQUEST, "Invalid value for " + parameterName + ".");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleNoResourceFoundException(NoResourceFoundException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, "Endpoint not found for " + ex.getResourcePath());
    }

    @ExceptionHandler(ProjectNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleProjectNotFoundException(ProjectNotFoundException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(ProjectAlreadyExistsException.class)
    public ResponseEntity<ErrorResponseDTO> handleProjectAlreadyExistsException(ProjectAlreadyExistsException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(ProjectValidationException.class)
    public ResponseEntity<ErrorResponseDTO> handleProjectValidationException(ProjectValidationException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(ProjectDroppedException.class)
    public ResponseEntity<ErrorResponseDTO> handleProjectDroppedException(ProjectDroppedException ex) {
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(UnauthorizedProjectAccessException.class)
    public ResponseEntity<ErrorResponseDTO> handleUnauthorizedProjectAccessException(UnauthorizedProjectAccessException ex) {
        return buildResponse(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleGenericException(Exception ex) {
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred. Please try again later.");
    }

    private ResponseEntity<ErrorResponseDTO> buildResponse(HttpStatus status, String message) {
        ErrorResponseDTO error = ErrorResponseDTO.builder()
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(status).body(error);
    }

    private boolean isInvalidDatePayload(HttpMessageNotReadableException ex) {
        Throwable current = ex;
        while (current != null) {
            if (current instanceof DateTimeParseException) {
                return true;
            }

            if (current instanceof InvalidFormatException invalidFormatException
                    && LocalDate.class.equals(invalidFormatException.getTargetType())) {
                return true;
            }

            current = current.getCause();
        }

        String message = ex.getMessage();
        return message != null && message.contains("LocalDate");
    }

    private String buildInvalidDateMessage(HttpMessageNotReadableException ex) {
        Optional<String> invalidDateOptional = extractInvalidDateValue(ex);
        if (invalidDateOptional.isEmpty()) {
            return "Invalid date value. Please use a valid calendar date in yyyy-MM-dd format.";
        }

        String invalidDate = invalidDateOptional.get();
        String[] dateParts = invalidDate.split("-");
        if (dateParts.length != 3) {
            return "Invalid date value. Please use a valid calendar date in yyyy-MM-dd format.";
        }

        int year = Integer.parseInt(dateParts[0]);
        int month = Integer.parseInt(dateParts[1]);
        int day = Integer.parseInt(dateParts[2]);

        if (month < 1 || month > 12) {
            return "Invalid date value. Please use a valid calendar date in yyyy-MM-dd format.";
        }

        YearMonth yearMonth = YearMonth.of(year, month);
        int maxDayOfMonth = yearMonth.lengthOfMonth();

        if (day > maxDayOfMonth) {
            Month monthEnum = Month.of(month);
            String monthName = monthEnum.getDisplayName(java.time.format.TextStyle.FULL, Locale.ENGLISH);
            return "Invalid date " + invalidDate + ". " + monthName + " " + year + " has only " + maxDayOfMonth + " days.";
        }

        if (day < 1) {
            return "Invalid date " + invalidDate + ". Day must be at least 1.";
        }

        try {
            LocalDate.parse(invalidDate);
            return "Invalid date value. Please use a valid calendar date in yyyy-MM-dd format.";
        } catch (DateTimeException dateTimeException) {
            return "Invalid date " + invalidDate + ". Please use a valid calendar date.";
        }
    }

    private Optional<String> extractInvalidDateValue(HttpMessageNotReadableException ex) {
        Throwable current = ex;
        while (current != null) {
            if (current instanceof InvalidFormatException invalidFormatException
                    && LocalDate.class.equals(invalidFormatException.getTargetType())
                    && invalidFormatException.getValue() instanceof String invalidValueString) {
                Matcher valueMatcher = ISO_DATE_PATTERN.matcher(invalidValueString);
                if (valueMatcher.find()) {
                    return Optional.of(valueMatcher.group());
                }
            }

            Matcher messageMatcher = ISO_DATE_PATTERN.matcher(current.getMessage() == null ? "" : current.getMessage());
            if (messageMatcher.find()) {
                return Optional.of(messageMatcher.group());
            }

            current = current.getCause();
        }

        return Optional.empty();
    }
}
