package br.com.mascoteuniversitario.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.mascoteuniversitario.model.ParticipacaoCompeticao;

public interface ParticipacaoCompeticaoRepository extends JpaRepository<ParticipacaoCompeticao, Long> {

    java.util.List<ParticipacaoCompeticao> findByCompeticaoModalidade_Id(Long competicaoModalidadeId);
}
