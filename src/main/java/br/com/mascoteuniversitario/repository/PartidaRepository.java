package br.com.mascoteuniversitario.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.mascoteuniversitario.model.Partida;

public interface PartidaRepository extends JpaRepository<Partida, Long> {

    List<Partida> findByParticipacaoMandante_CompeticaoModalidade_Id(Long competicaoModalidadeId);
}
