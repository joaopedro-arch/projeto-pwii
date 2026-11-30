package br.edu.ifrs.evaluation.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateEvaluationRequest(
    @NotNull
    @Positive
    Long registrationId,

    @NotNull
    @Positive
    Long eventId,

    @NotNull
    @Positive
    Long participantId,

    @NotNull
    @Min(1)
    @Max(5)
    Integer rating,

    @Size(max = 1000)
    String comment
) {}