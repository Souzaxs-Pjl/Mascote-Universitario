package br.com.mascoteuniversitario.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.mascoteuniversitario.model.RegraPontuacao;

public interface RegraPontuacaoRepository extends JpaRepository<RegraPontuacao, Long> {

    Optional<RegraPontuacao> findByCompeticaoModalidade_Id(Long competicaoModalidadeId);
}
