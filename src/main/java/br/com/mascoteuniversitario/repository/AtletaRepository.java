package br.com.mascoteuniversitario.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.mascoteuniversitario.model.Atleta;

public interface AtletaRepository extends JpaRepository<Atleta, Long> {
}
