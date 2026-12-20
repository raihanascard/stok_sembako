package com.sembako.inventory_system.controller;

import com.sembako.inventory_system.dto.TransaksiDtos.FakturResponse;
import com.sembako.inventory_system.model.StatusBayar;
import com.sembako.inventory_system.service.FakturService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/faktur")
@RequiredArgsConstructor
public class FakturController {

    private final FakturService fakturService;

    @GetMapping
    public List<FakturResponse> list(@RequestParam(required = false) StatusBayar statusBayar) {
        return fakturService.list(statusBayar);
    }

    @GetMapping("/{id}")
    public FakturResponse get(@PathVariable Long id) {
        return fakturService.getById(id);
    }

    @PutMapping("/{id}/bayar")
    public FakturResponse bayar(@PathVariable Long id) {
        return fakturService.bayarFaktur(id);
    }
}
