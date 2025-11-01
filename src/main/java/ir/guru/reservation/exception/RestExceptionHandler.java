package ir.guru.reservation.exception;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class RestExceptionHandler {
    private final MessageSource messageSource;

    @ExceptionHandler(MethodArgumentNotValidException.class)
    private ResponseEntity<ErrorResponse> handleValidationException(final MethodArgumentNotValidException ex) {
        final var allErrors = ex.getBindingResult().getAllErrors();
        final var firstError = CollectionUtils.firstElement(allErrors);
        final var response =
                switch (firstError) {
                    case FieldError fieldError -> {
                        final var defaultMessage = fieldError.getDefaultMessage();
                        final var message = defaultMessage == null ? "VALIDATION_ERROR" : defaultMessage;

                        yield new ErrorResponse("VALIDATION_ERROR", message, fieldError.getField());
                    }
                    case null, default -> {
                        final var code = "validation.error.generic";
                        final var locale = LocaleContextHolder.getLocale();
                        final var message = messageSource.getMessage(code, null, code, locale);

                        yield new ErrorResponse("VALIDATION_ERROR", message, null);
                    }
                };

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(HttpResponseRuntimeException.class)
    private ResponseEntity<ErrorResponse> handleHttpResponseRuntimeException(final HttpResponseRuntimeException ex) {
        final var locale = LocaleContextHolder.getLocale();
        final var message = messageSource.getMessage(ex.getCode(), ex.getArguments(), ex.getMessage(), locale);
        final var response = new ErrorResponse(ex.getCode(), message, null);

        return ResponseEntity.status(ex.getStatusCode()).body(response);
    }

    @ExceptionHandler(Throwable.class)
    private ResponseEntity<ErrorResponse> handleGeneric(final Throwable ex) {
        ex.printStackTrace();
        final var message =
                messageSource.getMessage("error.internal", null, ex.getMessage(), LocaleContextHolder.getLocale());

        final var response = new ErrorResponse("INTERNAL_ERROR", message, null);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
