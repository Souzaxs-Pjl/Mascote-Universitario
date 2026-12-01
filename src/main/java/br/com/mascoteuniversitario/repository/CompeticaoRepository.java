package br.com.mascoteuniversitario.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.mascoteuniversitario.model.Competicao;

public interface CompeticaoRepository extends JpaRepository<Competicao, Long> {
}
