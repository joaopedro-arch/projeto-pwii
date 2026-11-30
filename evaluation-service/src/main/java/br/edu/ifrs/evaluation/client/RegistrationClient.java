package br.edu.ifrs.evaluation.client;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;

@Path("/registrations")
@RegisterRestClient(configKey = "registration-api")
public interface RegistrationClient {

    @GET
    @Path("/{id}")
    RegistrationResponse findById(@PathParam("id") Long id);
}