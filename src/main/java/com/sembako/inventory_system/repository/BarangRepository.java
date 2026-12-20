package com.sembako.inventory_system.repository;

import com.sembako.inventory_system.model.Barang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface BarangRepository extends JpaRepository<Barang, String> {
    boolean existsByKategori_KategoriId(Long kategoriId);
    List<Barang> findAllByOrderByNamaBarangAsc();

    @Query("SELECT b FROM Barang b WHERE b.stok <= b.stokMinimum ORDER BY b.stok ASC, b.namaBarang ASC")
    List<Barang> findStokMenipis();
}
