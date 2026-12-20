package com.sembako.inventory_system.controller;

import com.sembako.inventory_system.dto.TransaksiDtos.BarangKeluarBatchRequest;
import com.sembako.inventory_system.dto.TransaksiDtos.BarangKeluarRequest;
import com.sembako.inventory_system.dto.TransaksiDtos.DashboardResponse;
import com.sembako.inventory_system.dto.TransaksiDtos.RiwayatStokResponse;
import com.sembako.inventory_system.model.JenisRiwayat;
import com.sembako.inventory_system.service.StokService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class StokController {

    private final StokService stokService;

    @PostMapping("/stok/keluar")
    public RiwayatStokResponse catatBarangKeluar(@Valid @RequestBody BarangKeluarRequest request) {
        return stokService.catatBarangKeluar(request);
    }

    @PostMapping("/stok/keluar/batch")
    public List<RiwayatStokResponse> catatBarangKeluarBatch(@Valid @RequestBody BarangKeluarBatchRequest request) {
        return stokService.catatBarangKeluarBatch(request);
    }

    @GetMapping("/stok/riwayat")
    public List<RiwayatStokResponse> getRiwayat(
            @RequestParam(required = false) String kodeBarang,
            @RequestParam(required = false) JenisRiwayat jenis) {
        return stokService.getRiwayat(kodeBarang, jenis);
    }

    @GetMapping("/dashboard")
    public DashboardResponse getDashboard() {
        return stokService.getDashboard();
    }
}
