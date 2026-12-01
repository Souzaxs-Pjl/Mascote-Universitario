package br.com.mascoteuniversitario.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import br.com.mascoteuniversitario.model.Modalidade;
public interface ModalidadeRepository extends JpaRepository<Modalidade, Long> {
 boolean existsByNomeIgnoreCase(String nome);
}