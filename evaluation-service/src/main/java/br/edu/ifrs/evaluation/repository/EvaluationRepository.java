package br.edu.ifrs.evaluation.repository;

import jakarta.enterprise.context.ApplicationScoped;

import io.quarkus.hibernate.orm.panache.PanacheRepository;

import br.edu.ifrs.evaluation.entity.Evaluation;

@ApplicationScoped
public class EvaluationRepository implements PanacheRepository<Evaluation> {
}