package com.sembako.inventory_system.repository;

import com.sembako.inventory_system.model.Kategori;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface KategoriRepository extends JpaRepository<Kategori, Long> {
    boolean existsByNamaKategoriIgnoreCase(String namaKategori);
    boolean existsByNamaKategoriIgnoreCaseAndKategoriIdNot(String namaKategori, Long kategoriId);
    List<Kategori> findAllByOrderByNamaKategoriAsc();
}
