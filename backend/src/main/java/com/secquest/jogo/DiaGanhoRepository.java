package com.secquest.jogo;

import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface DiaGanhoRepository extends JpaRepository<DiaGanho, LocalDate> {

    @Query("select coalesce(sum(d.circuitos), 0) from DiaGanho d")
    long somarCircuitos();
}
