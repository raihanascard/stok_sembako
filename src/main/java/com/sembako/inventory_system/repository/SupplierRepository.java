package com.sembako.inventory_system.repository;

import com.sembako.inventory_system.model.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    List<Supplier> findAllByOrderByNamaSupplierAsc();
}
