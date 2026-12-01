package br.com.mascoteuniversitario.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import br.com.mascoteuniversitario.model.OrganizacaoEsportiva;
public interface OrganizacaoEsportivaRepository extends JpaRepository<OrganizacaoEsportiva, Long> {
 long countByUniversidade_Id(Long universidadeId);
}