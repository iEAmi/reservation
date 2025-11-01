package ir.guru.reservation.slot.web;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.tags.Tag;
import ir.guru.reservation.slot.AvailableSlotsXerox;
import ir.guru.reservation.slot.SlotFacade;
import ir.guru.reservation.slot.SlotId;
import ir.guru.reservation.slot.SlotXerox;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Slots")
@RequestMapping("/v1/api/slots")
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class AvailableSlotController {
    private final SlotFacade slotFacade;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    private AvailableSlotsResponse availableSlots() {
        final var slots = slotFacade.getAvailableSlots();
        return AvailableSlotsResponse.from(slots);
    }

    private record AvailableSlotsResponse(
            @JsonProperty("slots") List<SlotResponse> slots) {

        private static AvailableSlotsResponse from(final AvailableSlotsXerox view) {
            final var slots = view.slots().stream().map(SlotResponse::from).toList();
            return new AvailableSlotsResponse(slots);
        }

        private record SlotResponse(
                @JsonProperty("id") SlotId id,
                @JsonProperty("startTime") LocalDateTime startTime,
                @JsonProperty("endTime") LocalDateTime endTime) {

            private static SlotResponse from(final SlotXerox xerox) {
                return new SlotResponse(xerox.id(), xerox.startTime(), xerox.endTime());
            }
        }
    }
}
