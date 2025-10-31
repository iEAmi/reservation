package ir.guru.reservation.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public final class HttpResponseRuntimeException extends RuntimeException {
    private final String code;
    private final HttpStatus statusCode;
    private final transient Object[] arguments;

    private HttpResponseRuntimeException(final HttpStatus statusCode, final String code, final Object... arguments) {
        super(code);
        this.statusCode = statusCode;
        this.code = code;
        this.arguments = arguments;
    }

    public static HttpResponseRuntimeException badRequest(final String code, final Object... arguments) {
        return new HttpResponseRuntimeException(HttpStatus.BAD_REQUEST, code, arguments);
    }

    public static HttpResponseRuntimeException notFound(final String code, final Object... arguments) {
        return new HttpResponseRuntimeException(HttpStatus.NOT_FOUND, code, arguments);
    }

    public static HttpResponseRuntimeException conflict(final String code, final Object... arguments) {
        return new HttpResponseRuntimeException(HttpStatus.CONFLICT, code, arguments);
    }

    public static HttpResponseRuntimeException internalServerError(final String code, final Object... arguments) {
        return new HttpResponseRuntimeException(HttpStatus.INTERNAL_SERVER_ERROR, code, arguments);
    }
}
