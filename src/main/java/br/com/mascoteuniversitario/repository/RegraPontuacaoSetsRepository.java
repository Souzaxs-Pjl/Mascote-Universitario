package br.com.mascoteuniversitario.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.mascoteuniversitario.model.RegraPontuacaoSets;

public interface RegraPontuacaoSetsRepository
        extends JpaRepository<RegraPontuacaoSets, Long> {

    List<RegraPontuacaoSets> findByRegraPontuacao_Id(Long regraPontuacaoId);
}
