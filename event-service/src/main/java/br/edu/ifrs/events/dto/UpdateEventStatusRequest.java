package br.edu.ifrs.events.dto;

import br.edu.ifrs.events.entity.EventStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateEventStatusRequest(

    @NotNull
    EventStatus status

) {
}
