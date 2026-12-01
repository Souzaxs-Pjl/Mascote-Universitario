package br.com.mascoteuniversitario.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.mascoteuniversitario.model.Equipe;

public interface EquipeRepository extends JpaRepository<Equipe, Long> {
}
