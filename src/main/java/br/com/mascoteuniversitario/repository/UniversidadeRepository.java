package br.com.mascoteuniversitario.repository;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import br.com.mascoteuniversitario.model.Universidade;
public interface UniversidadeRepository extends JpaRepository<Universidade, Long> {
 boolean existsByNomeIgnoreCase(String nome);
 @Query("SELECT u FROM Universidade u WHERE LOWER(u.nome) LIKE LOWER(CONCAT('%', :termo, '%'))")
 List<Universidade> buscarPorNome(@Param("termo") String termo);
}