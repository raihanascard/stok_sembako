package com.sembako.inventory_system.repository;

import com.sembako.inventory_system.model.BarangSupplier;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BarangSupplierRepository extends JpaRepository<BarangSupplier, Long> {
    List<BarangSupplier> findByBarang_KodeBarangOrderBySupplier_NamaSupplierAsc(String kodeBarang);
    List<BarangSupplier> findBySupplier_SupplierId(Long supplierId);
    Optional<BarangSupplier> findByBarang_KodeBarangAndSupplier_SupplierId(String kodeBarang, Long supplierId);
    boolean existsByBarang_KodeBarangAndSupplier_SupplierId(String kodeBarang, Long supplierId);
    void deleteByBarang_KodeBarang(String kodeBarang);
}
