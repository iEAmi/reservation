package ir.guru.reservation.exception;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.lang.Nullable;

record ErrorResponse(
        @JsonProperty("code") String code,
        @JsonProperty("message") @Nullable String message,
        @JsonProperty("field") @Nullable String field) {}
