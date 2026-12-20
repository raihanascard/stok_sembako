package com.sembako.inventory_system.controller;

import com.sembako.inventory_system.dto.MasterDtos.KategoriRequest;
import com.sembako.inventory_system.dto.MasterDtos.KategoriResponse;
import com.sembako.inventory_system.service.KategoriService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/kategori")
@RequiredArgsConstructor
public class KategoriController {

    private final KategoriService kategoriService;

    @GetMapping
    public List<KategoriResponse> list() {
        return kategoriService.list();
    }

    @PostMapping
    public ResponseEntity<KategoriResponse> create(@Valid @RequestBody KategoriRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(kategoriService.create(request));
    }

    @PutMapping("/{id}")
    public KategoriResponse update(@PathVariable Long id, @Valid @RequestBody KategoriRequest request) {
        return kategoriService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id) {
        kategoriService.delete(id);
        return Map.of("message", "Kategori berhasil dihapus");
    }
}
