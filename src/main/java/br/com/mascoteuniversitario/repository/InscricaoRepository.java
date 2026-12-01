package br.com.mascoteuniversitario.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.mascoteuniversitario.model.Inscricao;

public interface InscricaoRepository extends JpaRepository<Inscricao, Long> {
}
