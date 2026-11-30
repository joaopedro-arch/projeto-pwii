package br.edu.ifrs.evaluation.client;

import java.time.LocalDateTime;

public record RegistrationResponse(
    Long id,
    Long eventId,
    Long participantId,
    LocalDateTime registeredAt,
    String status
) {}