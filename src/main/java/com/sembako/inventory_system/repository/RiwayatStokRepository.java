package com.sembako.inventory_system.repository;

import com.sembako.inventory_system.model.JenisRiwayat;
import com.sembako.inventory_system.model.RiwayatStok;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RiwayatStokRepository extends JpaRepository<RiwayatStok, Long> {
    List<RiwayatStok> findAllByOrderByTanggalDescRiwayatStokIdDesc();
    List<RiwayatStok> findByBarang_KodeBarangOrderByTanggalDescRiwayatStokIdDesc(String kodeBarang);
    List<RiwayatStok> findByJenisOrderByTanggalDescRiwayatStokIdDesc(JenisRiwayat jenis);
    List<RiwayatStok> findByBarang_KodeBarangAndJenisOrderByTanggalDescRiwayatStokIdDesc(String kodeBarang, JenisRiwayat jenis);
    boolean existsByBarang_KodeBarang(String kodeBarang);
}
