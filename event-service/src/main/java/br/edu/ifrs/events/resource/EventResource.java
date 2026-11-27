
package br.edu.ifrs.events.resource;

import br.edu.ifrs.events.dto.CreateEventRequest;
import br.edu.ifrs.events.dto.UpdateEventStatusRequest;
import br.edu.ifrs.events.entity.Event;
import br.edu.ifrs.events.entity.EventStatus;
import br.edu.ifrs.events.repository.EventRepository;
import br.edu.ifrs.events.dto.UpdateEventRequest;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.PATCH;

import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import java.util.List;

@Path("/events")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class EventResource {

    @Inject
    EventRepository eventRepository;

    @POST
    @Transactional
    public Response createEvent(
            @Valid CreateEventRequest request,
            @Context UriInfo uriInfo) {

        Event event = new Event();

        event.setName(request.name());
        event.setDescription(request.description());
        event.setDate(request.date());
        event.setCapacity(request.capacity());

        eventRepository.persist(event);

        var location = uriInfo.getAbsolutePathBuilder()
                .path(event.getId().toString())
                .build();

        return Response.created(location)
                .entity(event)
                .build();
        }

        @GET
        public Response listEvents(@QueryParam("status") EventStatus status) {

                List<Event> events;

                if (status == null) {
                events = eventRepository.listAll();
                } else {
                events = eventRepository.findByStatus(status);
                }

                return Response.ok(events).build();
        }

        @GET
        @Path("/{id}")
        public Response getEventById(@PathParam("id") Long id) {

        Event event = eventRepository.findById(id);

        if (event == null) {
                return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(event).build();
        }


        @PUT
        @Path("/{id}")
        @Transactional
        public Response updateEvent(
                @PathParam("id") Long id,
                @Valid UpdateEventRequest request) {

        Event event = eventRepository.findById(id);

        if (event == null) {
                return Response.status(Response.Status.NOT_FOUND).build();
        }

        event.setName(request.name());
        event.setDescription(request.description());
        event.setDate(request.date());
        event.setCapacity(request.capacity());

        return Response.ok(event).build();
        }


        @PATCH
        @Path("/{id}/status")
        @Transactional
        public Response updateEventStatus(
                @PathParam("id") Long id,
                @Valid UpdateEventStatusRequest request) {

        Event event = eventRepository.findById(id);

        if (event == null) {
                return Response.status(Response.Status.NOT_FOUND).build();
        }

        event.setStatus(request.status());

        return Response.ok(event).build();
        }

}
