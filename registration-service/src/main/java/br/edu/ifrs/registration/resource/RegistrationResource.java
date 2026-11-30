package br.edu.ifrs.registration.resource;

import java.util.Map;
import java.util.List;

import org.eclipse.microprofile.rest.client.inject.RestClient;

import br.edu.ifrs.registration.client.EventClient;
import br.edu.ifrs.registration.dto.CreateRegistrationRequest;
import br.edu.ifrs.registration.dto.RegistrationResponse;
import br.edu.ifrs.registration.entity.Registration;
import br.edu.ifrs.registration.entity.RegistrationStatus;
import br.edu.ifrs.registration.repository.RegistrationRepository;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;

import jakarta.ws.rs.POST;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.DELETE;

import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.NotFoundException;

@Path("/registrations")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class RegistrationResource {

    @Inject
    RegistrationRepository registrationRepository;

    @Inject
    @RestClient
    EventClient eventClient;

    @POST
    @Transactional
    public Response create(@Valid CreateRegistrationRequest request) {

        try {
            var event = eventClient.findById(request.eventId());

            if (!"OPEN".equals(event.status())) {
                return Response.status(Response.Status.CONFLICT)
                    .entity(Map.of("error", "Event is not open for registrations"))
                    .build();
            }

        } catch (NotFoundException exception) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity(Map.of("error", "Event not found"))
                .build();

        } catch (ProcessingException exception) {
            return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                .entity(Map.of("error", "Event Service is unavailable"))
                .build();

        } catch (WebApplicationException exception) {
            return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                .entity(Map.of("error", "Could not verify event availability"))
                .build();
        }

        Registration registration = new Registration();
        registration.eventId = request.eventId();
        registration.participantId = request.participantId();

        registrationRepository.persist(registration);

        return Response.status(Response.Status.CREATED)
            .entity(RegistrationResponse.fromEntity(registration))
            .build();
    }

    @GET
    @Path("/event/{eventId}")
    public List<RegistrationResponse> findByEvent(
            @PathParam("eventId") Long eventId) {

        return registrationRepository
            .list("eventId = ?1", eventId)
            .stream()
            .map(RegistrationResponse::fromEntity)
            .toList();
    }

    @GET
    @Path("/participant/{participantId}")
    public List<RegistrationResponse> findByParticipant(
            @PathParam("participantId") Long participantId) {

        return registrationRepository
            .list("participantId = ?1", participantId)
            .stream()
            .map(RegistrationResponse::fromEntity)
            .toList();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response cancel(@PathParam("id") Long id) {
        Registration registration = registrationRepository.findById(id);

        if (registration == null) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity(Map.of("error", "Registration not found"))
                .build();
        }

        if (registration.status == RegistrationStatus.CANCELLED) {
            return Response.status(Response.Status.CONFLICT)
                .entity(Map.of("error", "Registration is already cancelled"))
                .build();
        }

        registration.status = RegistrationStatus.CANCELLED;

        return Response.noContent().build();
    }

    @GET
    @Path("/{id}")
    public Response findById(@PathParam("id") Long id) {
        Registration registration = registrationRepository.findById(id);

        if (registration == null) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity(Map.of("error", "Registration not found"))
                .build();
        }

        return Response.ok(
            RegistrationResponse.fromEntity(registration)
        ).build();
    }
}
