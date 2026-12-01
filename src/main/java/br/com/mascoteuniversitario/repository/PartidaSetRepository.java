package br.com.mascoteuniversitario.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.mascoteuniversitario.model.PartidaSet;

public interface PartidaSetRepository extends JpaRepository<PartidaSet, Long> {

    List<PartidaSet> findByPartida_IdOrderByNumeroSet(Long partidaId);
}
