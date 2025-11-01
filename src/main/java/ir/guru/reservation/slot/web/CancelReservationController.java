package ir.guru.reservation.slot.web;

import io.swagger.v3.oas.annotations.tags.Tag;
import ir.guru.reservation.exception.HttpResponseRuntimeException;
import ir.guru.reservation.slot.ReservationNotFoundException;
import ir.guru.reservation.slot.SlotFacade;
import ir.guru.reservation.slot.SlotId;
import ir.guru.reservation.slot.SlotNotFoundException;
import ir.guru.reservation.user.UserId;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "Reservations")
@RequestMapping("/v1/api/slots")
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class CancelReservationController {
    private final SlotFacade slotFacade;

    @DeleteMapping("/{slotId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    private void cancelReservation(@PathVariable("slotId") final SlotId slotId) {
        try {
            slotFacade.cancelReservation(slotId);
        } catch (SlotNotFoundException e) {
            throw HttpResponseRuntimeException.notFound("slots.cancelReservation.notFound_slot", e.getSlotId());
        }
    }

    @DeleteMapping(value = "/{slotId}", params = "userId")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    private void cancelReservation(
            @PathVariable("slotId") final SlotId slotId, @RequestParam(name = "userId") UserId userId) {
        try {
            slotFacade.cancelReservation(slotId, userId);
        } catch (ReservationNotFoundException e) {
            throw HttpResponseRuntimeException.notFound("slots.cancelReservation.notFound_reservation", e.getSlotId());
        }
    }
}
