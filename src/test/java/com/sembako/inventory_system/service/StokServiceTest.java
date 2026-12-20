package com.sembako.inventory_system.service;

import com.sembako.inventory_system.dto.TransaksiDtos.BarangKeluarBatchRequest;
import com.sembako.inventory_system.dto.TransaksiDtos.BarangKeluarItemRequest;
import com.sembako.inventory_system.dto.TransaksiDtos.BarangKeluarRequest;
import com.sembako.inventory_system.dto.TransaksiDtos.RiwayatStokResponse;
import com.sembako.inventory_system.exception.ApiException;
import com.sembako.inventory_system.model.Barang;
import com.sembako.inventory_system.model.JenisRiwayat;
import com.sembako.inventory_system.model.Kategori;
import com.sembako.inventory_system.model.RiwayatStok;
import com.sembako.inventory_system.repository.BarangRepository;
import com.sembako.inventory_system.repository.FakturRepository;
import com.sembako.inventory_system.repository.PesananRepository;
import com.sembako.inventory_system.repository.RiwayatStokRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StokServiceTest {

    @Mock
    private BarangRepository barangRepository;
    @Mock
    private RiwayatStokRepository riwayatStokRepository;
    @Mock
    private FakturRepository fakturRepository;
    @Mock
    private PesananRepository pesananRepository;
    @Mock
    private BarangService barangService;
    @Mock
    private FakturService fakturService;
    @Mock
    private PesananService pesananService;

    @InjectMocks
    private StokService stokService;

    private Barang barang;

    @BeforeEach
    void setUp() {
        barang = Barang.builder()
                .kodeBarang("BRS-5KG")
                .namaBarang("Beras 5kg")
                .kategori(Kategori.builder().kategoriId(1L).namaKategori("Beras").build())
                .satuanDasar("karung")
                .stok(15)
                .stokMinimum(5)
                .build();
    }

    @Test
    void catatBarangKeluarDeductsStockAndLogsHistory() {
        when(barangRepository.findById("BRS-5KG")).thenReturn(Optional.of(barang));
        when(riwayatStokRepository.save(any(RiwayatStok.class))).thenAnswer(inv -> {
            RiwayatStok r = inv.getArgument(0);
            r.setRiwayatStokId(1L);
            return r;
        });

        RiwayatStokResponse res = stokService.catatBarangKeluar(
                new BarangKeluarRequest("BRS-5KG", 5, "Pindah ke toko"));

        assertEquals(10, barang.getStok());
        assertEquals(JenisRiwayat.KELUAR, res.jenis());
        assertEquals(5, res.jumlah());
        verify(barangRepository).save(barang);
    }

    @Test
    void catatBarangKeluarRejectsInsufficientStock() {
        when(barangRepository.findById("BRS-5KG")).thenReturn(Optional.of(barang));

        ApiException ex = assertThrows(ApiException.class,
                () -> stokService.catatBarangKeluar(new BarangKeluarRequest("BRS-5KG", 20, "Rusak")));

        assertEquals(400, ex.getStatus().value());
        assertEquals(15, barang.getStok());
        verify(barangRepository, never()).save(any());
        verify(riwayatStokRepository, never()).save(any());
    }

    @Test
    void catatBarangKeluarBatchDeductsMultipleItems() {
        Barang barang2 = Barang.builder()
                .kodeBarang("MNY-1L")
                .namaBarang("Minyak 1L")
                .kategori(barang.getKategori())
                .satuanDasar("botol")
                .stok(20)
                .stokMinimum(5)
                .build();

        when(barangRepository.findById("BRS-5KG")).thenReturn(Optional.of(barang));
        when(barangRepository.findById("MNY-1L")).thenReturn(Optional.of(barang2));
        when(riwayatStokRepository.save(any(RiwayatStok.class))).thenAnswer(inv -> {
            RiwayatStok r = inv.getArgument(0);
            r.setRiwayatStokId(2L);
            return r;
        });

        List<RiwayatStokResponse> res = stokService.catatBarangKeluarBatch(new BarangKeluarBatchRequest(
                "Pindah ke toko",
                List.of(
                        new BarangKeluarItemRequest("BRS-5KG", 5),
                        new BarangKeluarItemRequest("MNY-1L", 8)
                )
        ));

        assertEquals(2, res.size());
        assertEquals(10, barang.getStok());
        assertEquals(12, barang2.getStok());
        verify(riwayatStokRepository, times(2)).save(any(RiwayatStok.class));
    }
}
