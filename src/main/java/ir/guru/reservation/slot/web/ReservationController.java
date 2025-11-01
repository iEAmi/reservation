package ir.guru.reservation.slot.web;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.tags.Tag;
import ir.guru.reservation.exception.HttpResponseRuntimeException;
import ir.guru.reservation.slot.*;
import ir.guru.reservation.user.UserId;
import jakarta.validation.Valid;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.lang.Nullable;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "Slots")
@RequestMapping("/v1/api/slots")
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class ReservationController {
    private final SlotFacade slotFacade;

    @PostMapping(
            value = "/reserve",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    private ReserveResponse reserve(@Valid @RequestBody final ReserveRequest request) {
        try {
            final var slotId = slotFacade.reserveNearestAvailableSlot(request.userId(), request.preferredStartTime());

            return new ReserveResponse(slotId);
        } catch (NoAvailableSlotException e) {
            throw HttpResponseRuntimeException.notFound("slots.reserve.notFound_availableSlot", e.getEarliestStart());
        } catch (UserAvailabilityValidator.UserAvailableException e) {
            throw HttpResponseRuntimeException.notFound("slots.reserve.notFound_user", e.getUserId());
        }
    }

    private record ReserveRequest(
            @NotNull(message = "slots.reserve.null_userId") @JsonProperty("userId")
            UserId userId,

            @FutureOrPresent(message = "slots.reserve.preferredStartTime_futureOrPresent")
            @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
            @JsonProperty("preferredStartTime")
            @Nullable
            LocalDateTime preferredStartTime) {}

    private record ReserveResponse(@JsonProperty("slotId") SlotId slotId) {}
}
