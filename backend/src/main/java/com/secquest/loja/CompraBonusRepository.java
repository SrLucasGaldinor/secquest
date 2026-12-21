package com.secquest.loja;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CompraBonusRepository extends JpaRepository<CompraBonus, Long> {

    List<CompraBonus> findAllByOrderByIdAsc();

    long countByCompradoEmBetween(LocalDate inicio, LocalDate fim);

    @Query("select coalesce(sum(c.preco), 0) from CompraBonus c")
    long somarPrecos();
}
