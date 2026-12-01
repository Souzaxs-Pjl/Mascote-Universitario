package br.com.mascoteuniversitario.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.mascoteuniversitario.model.CriterioDesempate;

public interface CriterioDesempateRepository extends JpaRepository<CriterioDesempate, Long> {

    List<CriterioDesempate> findByRegraPontuacao_IdOrderByOrdem(Long regraPontuacaoId);
}
