package br.edu.ifrs.evaluation.dto;

import java.time.LocalDateTime;
import br.edu.ifrs.evaluation.entity.Evaluation;

public record EvaluationResponse(
    Long id,
    Long registrationId,
    Long eventId,
    Long participantId,
    Integer rating,
    String comment,
    LocalDateTime createdAt
) {
    public static EvaluationResponse fromEntity(Evaluation evaluation) {
        return new EvaluationResponse(
            evaluation.id,
            evaluation.registrationId,
            evaluation.eventId,
            evaluation.participantId,
            evaluation.rating,
            evaluation.comment,
            evaluation.createdAt
        );
    }
}