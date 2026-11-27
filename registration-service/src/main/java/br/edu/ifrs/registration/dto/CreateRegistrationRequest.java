package br.edu.ifrs.registration.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateRegistrationRequest(

    @NotNull(message = "Event ID is required")
    @Positive(message = "Event ID must be positive")
    Long eventId,

    @NotNull(message = "Participant ID is required")
    @Positive(message = "Participant ID must be positive")
    Long participantId

) {
}
