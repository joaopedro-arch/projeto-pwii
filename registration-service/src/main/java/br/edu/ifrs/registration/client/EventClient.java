package br.edu.ifrs.registration.client;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;

@Path("/events")
@RegisterRestClient(configKey = "event-api")
public interface EventClient {

    @GET
    @Path("/{id}")
    EventResponse findById(@PathParam("id") Long id);
}
