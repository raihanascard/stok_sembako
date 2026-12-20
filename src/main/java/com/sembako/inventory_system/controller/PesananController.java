package com.sembako.inventory_system.controller;

import com.sembako.inventory_system.dto.TransaksiDtos.PesananRequest;
import com.sembako.inventory_system.dto.TransaksiDtos.PesananResponse;
import com.sembako.inventory_system.dto.TransaksiDtos.PesananStatusRequest;
import com.sembako.inventory_system.model.StatusPesanan;
import com.sembako.inventory_system.service.PesananService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pesanan")
@RequiredArgsConstructor
public class PesananController {

    private final PesananService pesananService;

    @GetMapping
    public List<PesananResponse> list(@RequestParam(required = false) StatusPesanan status) {
        return pesananService.list(status);
    }

    @GetMapping("/{id}")
    public PesananResponse get(@PathVariable Long id) {
        return pesananService.getById(id);
    }

    @PostMapping
    public ResponseEntity<PesananResponse> create(@Valid @RequestBody PesananRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pesananService.create(request));
    }

    @PutMapping("/{id}")
    public PesananResponse updateDraft(@PathVariable Long id, @Valid @RequestBody PesananRequest request) {
        return pesananService.updateDraft(id, request);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> deleteDraft(@PathVariable Long id) {
        pesananService.deleteDraft(id);
        return Map.of("message", "Draft pesanan berhasil dihapus");
    }

    @PutMapping("/{id}/ajukan")
    public PesananResponse ajukan(@PathVariable Long id) {
        return pesananService.ajukan(id);
    }

    @PutMapping("/{id}/status")
    public PesananResponse updateStatus(@PathVariable Long id, @Valid @RequestBody PesananStatusRequest request) {
        return pesananService.updateStatusByOwner(id, request);
    }
}
