package br.com.mascoteuniversitario.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.mascoteuniversitario.model.Universidade;

public interface UniversidadeRepository extends JpaRepository<Universidade, Long> {
}
