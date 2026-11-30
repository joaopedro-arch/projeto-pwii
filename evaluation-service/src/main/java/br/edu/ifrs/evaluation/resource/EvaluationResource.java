package br.edu.ifrs.evaluation.resource;

import java.util.List;
import java.util.Map;

import org.eclipse.microprofile.rest.client.inject.RestClient;

import br.edu.ifrs.evaluation.client.RegistrationClient;
import br.edu.ifrs.evaluation.client.RegistrationResponse;
import br.edu.ifrs.evaluation.dto.CreateEvaluationRequest;
import br.edu.ifrs.evaluation.dto.EvaluationResponse;
import br.edu.ifrs.evaluation.entity.Evaluation;
import br.edu.ifrs.evaluation.repository.EvaluationRepository;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/evaluations")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class EvaluationResource {

    @Inject
    EvaluationRepository evaluationRepository;

    @Inject
    @RestClient
    RegistrationClient registrationClient;

    @POST
    @Transactional
    public Response create(@Valid CreateEvaluationRequest request) {

        RegistrationResponse registration;

        try {
            registration = registrationClient.findById(request.registrationId());
        } catch (jakarta.ws.rs.WebApplicationException e) {

            if (e.getResponse() != null &&
                e.getResponse().getStatus() == 404) {

                return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "Registration not found"))
                    .build();
            }

            return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                .entity(Map.of("error", "Registration service unavailable"))
                .build();

        } catch (Exception e) {
            return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                .entity(Map.of("error", "Registration service unavailable"))
                .build();
        }

        if (!"ACTIVE".equals(registration.status())) {
            return Response.status(Response.Status.CONFLICT)
                .entity(Map.of("error", "Registration is not active"))
                .build();
        }

        if (!registration.eventId().equals(request.eventId()) ||
            !registration.participantId().equals(request.participantId())) {

            return Response.status(Response.Status.CONFLICT)
                .entity(Map.of("error", "Registration does not match the informed event and participant"))
                .build();
        }

        Evaluation evaluation = new Evaluation();
        evaluation.registrationId = request.registrationId();
        evaluation.eventId = request.eventId();
        evaluation.participantId = request.participantId();
        evaluation.rating = request.rating();
        evaluation.comment = request.comment();

        evaluationRepository.persist(evaluation);

        return Response.status(Response.Status.CREATED)
            .entity(EvaluationResponse.fromEntity(evaluation))
            .build();
    }

    @GET
    @Path("/event/{eventId}")
    public List<EvaluationResponse> findByEvent(
        @PathParam("eventId") Long eventId
    ) {
        return evaluationRepository
            .list("eventId", eventId)
            .stream()
            .map(EvaluationResponse::fromEntity)
            .toList();
    }
}