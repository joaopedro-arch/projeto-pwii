package br.edu.ifrs.registration.dto;

import java.time.LocalDateTime;

import br.edu.ifrs.registration.entity.Registration;
import br.edu.ifrs.registration.entity.RegistrationStatus;

public record RegistrationResponse(
    Long id,
    Long eventId,
    Long participantId,
    LocalDateTime registeredAt,
    RegistrationStatus status
) {
    public static RegistrationResponse fromEntity(Registration registration) {
        return new RegistrationResponse(
            registration.id,
            registration.eventId,
            registration.participantId,
            registration.registeredAt,
            registration.status
        );
    }
}
