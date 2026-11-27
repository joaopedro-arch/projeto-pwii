package br.edu.ifrs.registration.repository;

import jakarta.enterprise.context.ApplicationScoped;

import io.quarkus.hibernate.orm.panache.PanacheRepository;

import br.edu.ifrs.registration.entity.Registration;

@ApplicationScoped
public class RegistrationRepository implements PanacheRepository<Registration> {
}
