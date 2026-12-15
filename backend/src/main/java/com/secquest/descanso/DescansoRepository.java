package com.secquest.descanso;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DescansoRepository extends JpaRepository<Descanso, LocalDate> {

    @Query("select d.data from Descanso d")
    Set<LocalDate> datas();

    @Query("select min(d.data) from Descanso d")
    LocalDate primeiraData();

    @Query("select d.data from Descanso d where d.data between :inicio and :fim order by d.data")
    List<LocalDate> datasDoPeriodo(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);
}
