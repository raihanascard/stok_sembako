package com.sembako.inventory_system.service;

import com.sembako.inventory_system.dto.MasterDtos.BarangResponse;
import com.sembako.inventory_system.dto.TransaksiDtos.*;
import com.sembako.inventory_system.exception.ApiException;
import com.sembako.inventory_system.model.Barang;
import com.sembako.inventory_system.model.JenisRiwayat;
import com.sembako.inventory_system.model.MetodeBayar;
import com.sembako.inventory_system.model.RiwayatStok;
import com.sembako.inventory_system.model.StatusBayar;
import com.sembako.inventory_system.model.StatusPesanan;
import com.sembako.inventory_system.repository.BarangRepository;
import com.sembako.inventory_system.repository.FakturRepository;
import com.sembako.inventory_system.repository.PesananRepository;
import com.sembako.inventory_system.repository.RiwayatStokRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StokService {

    private final BarangRepository barangRepository;
    private final RiwayatStokRepository riwayatStokRepository;
    private final FakturRepository fakturRepository;
    private final PesananRepository pesananRepository;
    private final BarangService barangService;
    private final FakturService fakturService;
    private final PesananService pesananService;

    @Transactional
    public RiwayatStokResponse catatBarangKeluar(BarangKeluarRequest req) {
        return prosesKeluarSatuItem(req.kodeBarang(), req.jumlah(), req.alasan().trim(), LocalDateTime.now());
    }

    @Transactional
    public List<RiwayatStokResponse> catatBarangKeluarBatch(BarangKeluarBatchRequest req) {
        String alasan = req.alasan().trim();
        LocalDateTime now = LocalDateTime.now();

        // Validate total requested quantity per product before mutating any entity or history row.
        Map<String, Barang> barangByKode = new LinkedHashMap<>();
        Map<String, Integer> totalKeluarByKode = new LinkedHashMap<>();

        for (BarangKeluarItemRequest item : req.items()) {
            String kode = item.kodeBarang().trim();
            Barang barang = barangByKode.computeIfAbsent(kode, k ->
                    barangRepository.findById(k)
                            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Barang tidak ditemukan: " + k)));
            int akumulasi = totalKeluarByKode.getOrDefault(kode, 0) + item.jumlah();
            if (akumulasi > barang.getStok()) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Jumlah keluar " + barang.getNamaBarang() + " melebihi stok tersedia ("
                                + barang.getStok() + " " + barang.getSatuanDasar() + ")");
            }
            totalKeluarByKode.put(kode, akumulasi);
        }

        List<RiwayatStokResponse> results = new ArrayList<>();
        for (BarangKeluarItemRequest item : req.items()) {
            String kode = item.kodeBarang().trim();
            Barang barang = barangByKode.get(kode);
            barang.setStok(barang.getStok() - item.jumlah());
            barangRepository.save(barang);

            RiwayatStok saved = riwayatStokRepository.save(RiwayatStok.builder()
                    .barang(barang)
                    .jenis(JenisRiwayat.KELUAR)
                    .jumlah(item.jumlah())
                    .alasan(alasan)
                    .tanggal(now)
                    .build());
            results.add(toRiwayatResponse(saved));
        }
        return results;
    }

    private RiwayatStokResponse prosesKeluarSatuItem(String kodeBarang, Integer jumlah, String alasan, LocalDateTime tanggal) {
        Barang barang = barangRepository.findById(kodeBarang.trim())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Barang tidak ditemukan: " + kodeBarang));

        if (jumlah > barang.getStok()) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Jumlah keluar " + barang.getNamaBarang() + " melebihi stok tersedia ("
                            + barang.getStok() + " " + barang.getSatuanDasar() + ")");
        }

        barang.setStok(barang.getStok() - jumlah);
        barangRepository.save(barang);

        RiwayatStok saved = riwayatStokRepository.save(RiwayatStok.builder()
                .barang(barang)
                .jenis(JenisRiwayat.KELUAR)
                .jumlah(jumlah)
                .alasan(alasan)
                .tanggal(tanggal)
                .build());

        return toRiwayatResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<RiwayatStokResponse> getRiwayat(String kodeBarang, JenisRiwayat jenis) {
        boolean hasKode = kodeBarang != null && !kodeBarang.isBlank();
        List<RiwayatStok> list;
        if (hasKode && jenis != null) {
            list = riwayatStokRepository.findByBarang_KodeBarangAndJenisOrderByTanggalDescRiwayatStokIdDesc(
                    kodeBarang.trim(), jenis);
        } else if (hasKode) {
            list = riwayatStokRepository.findByBarang_KodeBarangOrderByTanggalDescRiwayatStokIdDesc(kodeBarang.trim());
        } else if (jenis != null) {
            list = riwayatStokRepository.findByJenisOrderByTanggalDescRiwayatStokIdDesc(jenis);
        } else {
            list = riwayatStokRepository.findAllByOrderByTanggalDescRiwayatStokIdDesc();
        }
        return list.stream().map(this::toRiwayatResponse).toList();
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard() {
        List<BarangResponse> stokMenipis = barangRepository.findStokMenipis().stream()
                .map(barangService::toResponse)
                .toList();

        List<FakturResponse> fakturJatuhTempo = fakturRepository
                .findHampirAtauLewatJatuhTempo(LocalDate.now().plusDays(7)).stream()
                .map(fakturService::toResponse)
                .toList();

        List<FakturResponse> fakturKreditBelumLunas = fakturRepository
                .findByMetodeBayarAndStatusBayarOrderByJatuhTempoAscFakturIdDesc(
                        MetodeBayar.KREDIT, StatusBayar.BELUM_LUNAS)
                .stream()
                .map(fakturService::toResponse)
                .toList();

        List<PesananResponse> pesananMenunggu = pesananRepository
                .findByStatusOrderByPesananIdDesc(StatusPesanan.DIAJUKAN).stream()
                .map(pesananService::toResponse)
                .toList();

        List<PesananResponse> pesananDisetujui = pesananRepository
                .findByStatusOrderByPesananIdDesc(StatusPesanan.DISETUJUI).stream()
                .map(pesananService::toResponse)
                .toList();

        return new DashboardResponse(
                barangRepository.count(),
                stokMenipis.size(),
                fakturJatuhTempo.size(),
                fakturKreditBelumLunas.size(),
                pesananMenunggu.size(),
                pesananDisetujui.size(),
                stokMenipis,
                fakturJatuhTempo,
                fakturKreditBelumLunas,
                pesananMenunggu,
                pesananDisetujui
        );
    }

    private RiwayatStokResponse toRiwayatResponse(RiwayatStok r) {
        return new RiwayatStokResponse(
                r.getRiwayatStokId(),
                r.getBarang().getKodeBarang(),
                r.getBarang().getNamaBarang(),
                r.getBarang().getSatuanDasar(),
                r.getJenis(),
                r.getJumlah(),
                r.getAlasan(),
                r.getTanggal()
        );
    }
}
