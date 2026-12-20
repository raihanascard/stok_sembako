package com.sembako.inventory_system.repository;

import com.sembako.inventory_system.model.Faktur;
import com.sembako.inventory_system.model.MetodeBayar;
import com.sembako.inventory_system.model.StatusBayar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface FakturRepository extends JpaRepository<Faktur, Long> {
    List<Faktur> findAllByOrderByFakturIdDesc();
    List<Faktur> findByStatusBayarOrderByFakturIdDesc(StatusBayar statusBayar);
    List<Faktur> findByMetodeBayarAndStatusBayarOrderByJatuhTempoAscFakturIdDesc(MetodeBayar metodeBayar, StatusBayar statusBayar);

    @Query("SELECT f FROM Faktur f WHERE f.statusBayar = com.sembako.inventory_system.model.StatusBayar.BELUM_LUNAS AND f.jatuhTempo IS NOT NULL AND f.jatuhTempo <= :batasTanggal ORDER BY f.jatuhTempo ASC")
    List<Faktur> findHampirAtauLewatJatuhTempo(@Param("batasTanggal") LocalDate batasTanggal);
}
