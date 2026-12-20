package com.sembako.inventory_system.service;

import com.sembako.inventory_system.dto.TransaksiDtos.FakturResponse;
import com.sembako.inventory_system.dto.TransaksiDtos.PesananItemResponse;
import com.sembako.inventory_system.exception.ApiException;
import com.sembako.inventory_system.model.Faktur;
import com.sembako.inventory_system.model.Pesanan;
import com.sembako.inventory_system.model.StatusBayar;
import com.sembako.inventory_system.repository.FakturRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FakturService {

    private final FakturRepository fakturRepository;

    @Transactional(readOnly = true)
    public List<FakturResponse> list(StatusBayar statusBayar) {
        List<Faktur> list = statusBayar == null
                ? fakturRepository.findAllByOrderByFakturIdDesc()
                : fakturRepository.findByStatusBayarOrderByFakturIdDesc(statusBayar);
        return list.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public FakturResponse getById(Long id) {
        Faktur faktur = fakturRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Faktur tidak ditemukan"));
        return toResponse(faktur);
    }

    @Transactional
    public FakturResponse bayarFaktur(Long id) {
        Faktur faktur = fakturRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Faktur tidak ditemukan"));
        if (faktur.getStatusBayar() == StatusBayar.LUNAS) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Faktur ini sudah berstatus LUNAS");
        }
        faktur.setStatusBayar(StatusBayar.LUNAS);
        faktur.setTanggalBayar(LocalDate.now());
        return toResponse(fakturRepository.save(faktur));
    }

    public FakturResponse toResponse(Faktur f) {
        Pesanan p = f.getPesanan();
        List<PesananItemResponse> items = p.getDetails().stream()
                .map(d -> {
                    int qty = d.getJumlahDiterima() != null ? d.getJumlahDiterima() : d.getJumlahPesan();
                    return new PesananItemResponse(
                            d.getDetailPesananId(),
                            d.getBarang().getKodeBarang(),
                            d.getBarang().getNamaBarang(),
                            d.getBarang().getSatuanDasar(),
                            d.getSatuan(),
                            d.getIsiKonversi(),
                            d.getJumlahPesan(),
                            d.getJumlahDiterima(),
                            d.getHargaSatuan(),
                            qty * d.getHargaSatuan()
                    );
                })
                .toList();

        return new FakturResponse(
                f.getFakturId(),
                p.getPesananId(),
                p.getSupplier().getSupplierId(),
                p.getSupplier().getNamaSupplier(),
                p.getTanggalPesan(),
                p.getTanggalTerima(),
                f.getTotalBayar(),
                f.getMetodeBayar(),
                f.getJatuhTempo(),
                f.getStatusBayar(),
                f.getTanggalBayar(),
                resolveStatusJatuhTempo(f),
                items
        );
    }

    private String resolveStatusJatuhTempo(Faktur f) {
        if (f.getStatusBayar() == StatusBayar.LUNAS || f.getJatuhTempo() == null) {
            return "LUNAS";
        }
        LocalDate today = LocalDate.now();
        if (f.getJatuhTempo().isBefore(today)) {
            return "LEWAT";
        }
        if (!f.getJatuhTempo().isAfter(today.plusDays(7))) {
            return "HAMPIR";
        }
        return "AMAN";
    }
}
