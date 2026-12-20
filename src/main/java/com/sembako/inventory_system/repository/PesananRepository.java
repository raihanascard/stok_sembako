package com.sembako.inventory_system.repository;

import com.sembako.inventory_system.model.Pesanan;
import com.sembako.inventory_system.model.StatusPesanan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PesananRepository extends JpaRepository<Pesanan, Long> {
    List<Pesanan> findAllByOrderByPesananIdDesc();
    List<Pesanan> findByStatusOrderByPesananIdDesc(StatusPesanan status);
    boolean existsBySupplier_SupplierId(Long supplierId);
    long countByStatus(StatusPesanan status);
}
