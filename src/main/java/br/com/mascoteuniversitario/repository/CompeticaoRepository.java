package br.com.mascoteuniversitario.repository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import br.com.mascoteuniversitario.model.Competicao;
public interface CompeticaoRepository extends JpaRepository<Competicao, Long> {
 List<Competicao> findByNomeContainingIgnoreCase(String nome);
 @Query("SELECT c FROM Competicao c JOIN c.organizacao o WHERE o.id = :organizacaoId ORDER BY c.dataInicio")
 List<Competicao> buscarPorOrganizacao(@Param("organizacaoId") Long organizacaoId);
 @Query("SELECT c FROM Competicao c WHERE c.dataInicio >= :inicio AND c.dataInicio <= :fim ORDER BY c.dataInicio")
 List<Competicao> buscarPorPeriodo(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);
}