package br.com.mascoteuniversitario.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.mascoteuniversitario.model.Partida;

public interface PartidaRepository extends JpaRepository<Partida, Long> {
}
