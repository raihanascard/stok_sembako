package com.sembako.inventory_system.repository;

import com.sembako.inventory_system.model.DetailPesanan;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetailPesananRepository extends JpaRepository<DetailPesanan, Long> {
    boolean existsByBarang_KodeBarang(String kodeBarang);
}
