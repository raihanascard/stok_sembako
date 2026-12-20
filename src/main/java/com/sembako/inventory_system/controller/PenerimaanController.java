package com.sembako.inventory_system.controller;

import com.sembako.inventory_system.dto.TransaksiDtos.FakturResponse;
import com.sembako.inventory_system.dto.TransaksiDtos.TerimaPesananRequest;
import com.sembako.inventory_system.service.PenerimaanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pesanan")
@RequiredArgsConstructor
public class PenerimaanController {

    private final PenerimaanService penerimaanService;

    @PostMapping("/{id}/terima")
    public FakturResponse terimaBarang(
            @PathVariable Long id,
            @Valid @RequestBody TerimaPesananRequest request) {
        return penerimaanService.prosesPenerimaan(id, request);
    }
}
