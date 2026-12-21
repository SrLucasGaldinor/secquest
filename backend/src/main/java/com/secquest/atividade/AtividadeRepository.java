package com.secquest.atividade;

import com.secquest.regras.Categoria;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AtividadeRepository extends JpaRepository<Atividade, Long> {

    @Query("""
            select a from Atividade a
            where (:categoria is null or a.categoria = :categoria)
              and (:concluida is null or a.concluida = :concluida)
            order by a.id
            """)
    List<Atividade> filtrar(@Param("categoria") Categoria categoria, @Param("concluida") Boolean concluida);

    /** Trava a linha até o fim da transação, para dois envios seguidos não somarem em cima um do outro. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Atividade a where a.id = :id")
    Optional<Atividade> buscarParaAtualizar(@Param("id") Long id);

    /** Já existe atividade em andamento da categoria com este nome (sem diferenciar maiúsculas)? */
    boolean existsByCategoriaAndConcluidaFalseAndNomeIgnoreCase(Categoria categoria, String nome);

    boolean existsByCategoriaAndConcluidaFalseAndNomeIgnoreCaseAndIdNot(Categoria categoria, String nome, Long id);

    List<Atividade> findByConcluidaTrue();
}
