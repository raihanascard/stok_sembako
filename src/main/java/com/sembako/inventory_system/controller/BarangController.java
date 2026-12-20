package com.sembako.inventory_system.controller;

import com.sembako.inventory_system.dto.MasterDtos.*;
import com.sembako.inventory_system.service.BarangService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/barang")
@RequiredArgsConstructor
public class BarangController {

    private final BarangService barangService;

    @GetMapping
    public List<BarangResponse> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long kategoriId) {
        return barangService.list(q, kategoriId);
    }

    @GetMapping("/{kode}")
    public BarangResponse get(@PathVariable String kode) {
        return barangService.getByKode(kode);
    }

    @PostMapping
    public ResponseEntity<BarangResponse> create(@Valid @RequestBody BarangRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(barangService.create(request));
    }

    @PutMapping("/{kode}")
    public BarangResponse update(@PathVariable String kode, @Valid @RequestBody BarangUpdateRequest request) {
        return barangService.update(kode, request);
    }

    @DeleteMapping("/{kode}")
    public Map<String, String> delete(@PathVariable String kode) {
        barangService.delete(kode);
        return Map.of("message", "Barang berhasil dihapus");
    }

    @GetMapping("/{kode}/satuan")
    public List<SatuanResponse> listSatuan(@PathVariable String kode) {
        return barangService.listSatuan(kode);
    }

    @PostMapping("/{kode}/satuan")
    public ResponseEntity<SatuanResponse> addSatuan(
            @PathVariable String kode,
            @Valid @RequestBody SatuanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(barangService.addSatuan(kode, request));
    }

    @PutMapping("/{kode}/satuan/{satuanId}")
    public SatuanResponse updateSatuan(
            @PathVariable String kode,
            @PathVariable Long satuanId,
            @Valid @RequestBody SatuanRequest request) {
        return barangService.updateSatuan(kode, satuanId, request);
    }

    @DeleteMapping("/{kode}/satuan/{satuanId}")
    public Map<String, String> deleteSatuan(@PathVariable String kode, @PathVariable Long satuanId) {
        barangService.deleteSatuan(kode, satuanId);
        return Map.of("message", "Satuan besar berhasil dihapus");
    }

    @GetMapping("/{kode}/supplier")
    public List<BarangSupplierResponse> listSuppliers(@PathVariable String kode) {
        return barangService.listSuppliers(kode);
    }

    @PostMapping("/{kode}/supplier")
    public ResponseEntity<BarangSupplierResponse> addSupplierLink(
            @PathVariable String kode,
            @Valid @RequestBody BarangSupplierRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(barangService.addSupplierLink(kode, request));
    }

    @PutMapping("/{kode}/supplier/{bsId}")
    public BarangSupplierResponse updateSupplierLink(
            @PathVariable String kode,
            @PathVariable Long bsId,
            @Valid @RequestBody BarangSupplierRequest request) {
        return barangService.updateSupplierLink(kode, bsId, request);
    }

    @DeleteMapping("/{kode}/supplier/{bsId}")
    public Map<String, String> deleteSupplierLink(@PathVariable String kode, @PathVariable Long bsId) {
        barangService.deleteSupplierLink(kode, bsId);
        return Map.of("message", "Relasi supplier barang berhasil dihapus");
    }
}
