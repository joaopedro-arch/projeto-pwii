package br.edu.ifrs.events.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateEventRequest(

    @NotBlank
    @Size(max = 150)
    String name,

    @Size(max = 2000)
    String description,

    @NotNull
    LocalDate date,

    @NotNull
    @Positive
    Integer capacity

) {
}
