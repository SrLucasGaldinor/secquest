package com.secquest.registro;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RegistroRepository extends JpaRepository<Registro, Long> {

    interface MinutosDaAtividade {
        Long getAtividadeId();

        Long getMinutos();
    }

    /** Registros do período, mais recentes primeiro. */
    @Query("""
            select r from Registro r join fetch r.atividade
            where r.data between :inicio and :fim
            order by r.data desc, r.criadoEm desc, r.id desc
            """)
    List<Registro> doPeriodo(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    @Query("select distinct r.data from Registro r")
    Set<LocalDate> datasComRegistro();

    @Query("select coalesce(sum(r.minutos), 0) from Registro r")
    long somarMinutos();

    @Query("select coalesce(sum(r.minutos), 0) from Registro r where r.atividade.id = :id")
    long somarMinutosDaAtividade(@Param("id") Long atividadeId);

    @Query("select r.atividade.id as atividadeId, sum(r.minutos) as minutos from Registro r group by r.atividade.id")
    List<MinutosDaAtividade> somarMinutosPorAtividade();
}
