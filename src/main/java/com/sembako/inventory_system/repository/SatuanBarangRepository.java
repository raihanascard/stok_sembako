package com.sembako.inventory_system.repository;

import com.sembako.inventory_system.model.SatuanBarang;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SatuanBarangRepository extends JpaRepository<SatuanBarang, Long> {
    List<SatuanBarang> findByBarang_KodeBarangOrderBySatuanBesarAsc(String kodeBarang);
    Optional<SatuanBarang> findByBarang_KodeBarangAndSatuanBesarIgnoreCase(String kodeBarang, String satuanBesar);
    boolean existsByBarang_KodeBarangAndSatuanBesarIgnoreCase(String kodeBarang, String satuanBesar);
    void deleteByBarang_KodeBarang(String kodeBarang);
}
