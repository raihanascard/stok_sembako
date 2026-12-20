package com.sembako.inventory_system.service;

import com.sembako.inventory_system.dto.TransaksiDtos.FakturResponse;
import com.sembako.inventory_system.dto.TransaksiDtos.TerimaItemRequest;
import com.sembako.inventory_system.dto.TransaksiDtos.TerimaPesananRequest;
import com.sembako.inventory_system.exception.ApiException;
import com.sembako.inventory_system.model.*;
import com.sembako.inventory_system.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PenerimaanService {

    private final PesananRepository pesananRepository;
    private final BarangRepository barangRepository;
    private final RiwayatStokRepository riwayatStokRepository;
    private final FakturRepository fakturRepository;
    private final FakturService fakturService;

    @Transactional
    public FakturResponse prosesPenerimaan(Long pesananId, TerimaPesananRequest req) {
        Pesanan pesanan = pesananRepository.findById(pesananId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Pesanan tidak ditemukan"));

        if (pesanan.getStatus() != StatusPesanan.DISETUJUI) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Penerimaan hanya dapat diproses untuk pesanan berstatus DISETUJUI");
        }

        MetodeBayar metodeBayar = pesanan.getMetodeBayar();
        if (metodeBayar == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Metode pembayaran belum ditetapkan oleh Owner");
        }

        LocalDate today = LocalDate.now();
        LocalDate jatuhTempo = null;
        StatusBayar statusBayar = StatusBayar.LUNAS;
        LocalDate tanggalBayar = today;

        if (metodeBayar == MetodeBayar.KREDIT) {
            Integer tenorHari = pesanan.getTenorHari();
            if (tenorHari == null || tenorHari < 14 || tenorHari > 30) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Jatuh tempo faktur kredit harus dalam rentang 14 sampai 30 hari");
            }
            jatuhTempo = today.plusDays(tenorHari);
            statusBayar = StatusBayar.BELUM_LUNAS;
            tanggalBayar = null;
        }

        Map<Long, DetailPesanan> detailMap = pesanan.getDetails().stream()
                .collect(Collectors.toMap(DetailPesanan::getDetailPesananId, Function.identity()));

        if (req.items().size() != detailMap.size()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Jumlah baris penerimaan harus sesuai dengan item pesanan");
        }

        double totalBayar = 0.0;
        LocalDateTime now = LocalDateTime.now();

        for (TerimaItemRequest itemReq : req.items()) {
            DetailPesanan detail = detailMap.remove(itemReq.detailPesananId());
            if (detail == null) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Detail pesanan tidak valid atau duplikat: " + itemReq.detailPesananId());
            }
            int diterima = itemReq.jumlahDiterima();
            detail.setJumlahDiterima(diterima);

            int jumlahDasarMasuk = diterima * detail.getIsiKonversi();
            if (jumlahDasarMasuk > 0) {
                Barang barang = detail.getBarang();
                barang.setStok(barang.getStok() + jumlahDasarMasuk);
                barangRepository.save(barang);

                riwayatStokRepository.save(RiwayatStok.builder()
                        .barang(barang)
                        .jenis(JenisRiwayat.MASUK)
                        .jumlah(jumlahDasarMasuk)
                        .alasan("Pembelian (Pesanan PO" + pesanan.getPesananId() + ")")
                        .tanggal(now)
                        .build());
            }

            totalBayar += diterima * detail.getHargaSatuan();
        }

        pesanan.setStatus(StatusPesanan.DITERIMA);
        pesanan.setTanggalTerima(today);
        pesananRepository.save(pesanan);

        Faktur faktur = fakturRepository.save(Faktur.builder()
                .pesanan(pesanan)
                .totalBayar(totalBayar)
                .metodeBayar(metodeBayar)
                .jatuhTempo(jatuhTempo)
                .statusBayar(statusBayar)
                .tanggalBayar(tanggalBayar)
                .build());

        return fakturService.toResponse(faktur);
    }
}
