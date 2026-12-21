package com.secquest.loja;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface BadgeCompradoRepository extends JpaRepository<BadgeComprado, String> {

    Optional<BadgeComprado> findFirstByEquipadoTrue();

    @Query("select coalesce(sum(b.preco), 0) from BadgeComprado b")
    long somarPrecos();
}
