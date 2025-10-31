package ir.guru.reservation.reservation.web;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.tags.Tag;
import ir.guru.reservation.exception.HttpResponseRuntimeException;
import ir.guru.reservation.reservation.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.FutureOrPresent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.lang.Nullable;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@Tag(name = "Reservations")
@RequestMapping("/api/reservations")
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class ReservationController {
    private final ReservationService reservationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    private ReservationResponse createReservation(
            final Principal principal, @Valid @RequestBody final CreateReservationRequest request) {
        try {
            final var view = reservationService.createReservation(principal.getName(), request.preferredStartTime());
            return ReservationResponse.from(view);
        } catch (final ReservationValidationException ex) {
            throw HttpResponseRuntimeException.badRequest("reservation.error.userNotFound", ex.username());
        } catch (final NoAvailableSlotException ex) {
            throw HttpResponseRuntimeException.conflict("reservation.error.noAvailableSlot", ex.earliestStart());
        }
    }

    @DeleteMapping("/{reservationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    private void cancelReservation(final Principal principal, @PathVariable final Long reservationId) {
        try {
            reservationService.cancelReservation(reservationId, principal.getName());
        } catch (final ReservationNotFoundException ex) {
            throw HttpResponseRuntimeException.notFound("reservation.error.notFound", ex.reservationId());
        }
    }

    @GetMapping("/slots")
    private AvailableSlotsResponse listAvailableSlots() {
        final var slots = reservationService.getUpcomingSlots();
        return AvailableSlotsResponse.from(slots);
    }

    private record CreateReservationRequest(
            @JsonProperty("preferredStartTime")
            @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
            @FutureOrPresent(message = "reservation.validation.preferredStartTime.futureOrPresent") @Nullable LocalDateTime preferredStartTime) {}

    private record ReservationResponse(
            @JsonProperty("reservationId") Long reservationId,
            @JsonProperty("slotId") Long slotId,
            @JsonProperty("startTime") LocalDateTime startTime,
            @JsonProperty("endTime") LocalDateTime endTime,
            @JsonProperty("status") String status) {

        private static ReservationResponse from(final ReservationXerox view) {
            return new ReservationResponse(
                    view.reservationId(),
                    view.slotId(),
                    view.startTime(),
                    view.endTime(),
                    view.status().name());
        }
    }

    private record AvailableSlotsResponse(
            @JsonProperty("slots") List<SlotResponse> slots) {

        private static AvailableSlotsResponse from(final AvailableSlotsXerox view) {
            final var slots = view.slots().stream().map(SlotResponse::from).toList();
            return new AvailableSlotsResponse(slots);
        }

        private record SlotResponse(
                @JsonProperty("slotId") Long slotId,
                @JsonProperty("startTime") LocalDateTime startTime,
                @JsonProperty("endTime") LocalDateTime endTime) {

            private static SlotResponse from(final SlotXerox view) {
                return new SlotResponse(view.slotId(), view.startTime(), view.endTime());
            }
        }
    }
}
