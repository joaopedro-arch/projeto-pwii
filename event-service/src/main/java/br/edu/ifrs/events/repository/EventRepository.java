package br.edu.ifrs.events.repository;

import br.edu.ifrs.events.entity.Event;
import br.edu.ifrs.events.entity.EventStatus;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class EventRepository implements PanacheRepository<Event> {

    public List<Event> findByStatus(EventStatus status) {
        return list("status", status);
    }

}

