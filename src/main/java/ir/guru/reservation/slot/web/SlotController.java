package ir.guru.reservation.slot.web;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.tags.Tag;
import ir.guru.reservation.slot.AvailableSlotsXerox;
import ir.guru.reservation.slot.FindSlotsOperations;
import ir.guru.reservation.slot.SlotXerox;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@Tag(name = "Slots")
@RequestMapping("/v1/api/slots")
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class SlotController {
    private final FindSlotsOperations findSlotsOperations;

    @GetMapping
    private AvailableSlotsResponse availableSlots() {
        final var slots = findSlotsOperations.getAvailableSlots();
        return AvailableSlotsResponse.from(slots);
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

            private static SlotResponse from(final SlotXerox xerox) {
                return new SlotResponse(xerox.id(), xerox.startTime(), xerox.endTime());
            }
        }
    }
}
