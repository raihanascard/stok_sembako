package com.sembako.inventory_system.service;

import com.sembako.inventory_system.dto.TransaksiDtos.FakturResponse;
import com.sembako.inventory_system.dto.TransaksiDtos.TerimaItemRequest;
import com.sembako.inventory_system.dto.TransaksiDtos.TerimaPesananRequest;
import com.sembako.inventory_system.exception.ApiException;
import com.sembako.inventory_system.model.*;
import com.sembako.inventory_system.repository.BarangRepository;
import com.sembako.inventory_system.repository.FakturRepository;
import com.sembako.inventory_system.repository.PesananRepository;
import com.sembako.inventory_system.repository.RiwayatStokRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PenerimaanServiceTest {

    @Mock
    private PesananRepository pesananRepository;
    @Mock
    private BarangRepository barangRepository;
    @Mock
    private RiwayatStokRepository riwayatStokRepository;
    @Mock
    private FakturRepository fakturRepository;

    @Spy
    private FakturService fakturService = new FakturService(null);

    @InjectMocks
    private PenerimaanService penerimaanService;

    private Barang barang;
    private Pesanan pesanan;
    private DetailPesanan detail;

    @BeforeEach
    void setUp() {
        Supplier supplier = Supplier.builder().supplierId(1L).namaSupplier("PT Pangan").alamat("Bandung").noTelepon("0812").build();
        Kategori kategori = Kategori.builder().kategoriId(1L).namaKategori("Minuman").build();
        barang = Barang.builder()
                .kodeBarang("MNM-01")
                .namaBarang("Air Mineral")
                .kategori(kategori)
                .satuanDasar("pcs")
                .stok(10)
                .stokMinimum(5)
                .build();

        pesanan = Pesanan.builder()
                .pesananId(100L)
                .supplier(supplier)
                .tanggalPesan(LocalDate.now())
                .status(StatusPesanan.DISETUJUI)
                .metodeBayar(MetodeBayar.CASH)
                .build();

        detail = DetailPesanan.builder()
                .detailPesananId(10L)
                .pesanan(pesanan)
                .barang(barang)
                .satuan("dus")
                .isiKonversi(24)
                .jumlahPesan(2)
                .hargaSatuan(48000.0)
                .build();
        pesanan.getDetails().add(detail);
    }

    @Test
    void prosesPenerimaanCashConvertsUnitsAndMarksFakturLunas() {
        when(pesananRepository.findById(100L)).thenReturn(Optional.of(pesanan));
        when(fakturRepository.save(any(Faktur.class))).thenAnswer(inv -> {
            Faktur f = inv.getArgument(0);
            f.setFakturId(55L);
            return f;
        });

        TerimaPesananRequest req = new TerimaPesananRequest(List.of(new TerimaItemRequest(10L, 2)));

        FakturResponse res = penerimaanService.prosesPenerimaan(100L, req);

        assertEquals(58, barang.getStok());
        assertEquals(StatusPesanan.DITERIMA, pesanan.getStatus());
        assertEquals(StatusBayar.LUNAS, res.statusBayar());
        assertEquals(96000.0, res.totalBayar());
        assertNotNull(res.tanggalBayar());
        verify(riwayatStokRepository).save(argThat(r ->
                r.getJenis() == JenisRiwayat.MASUK && r.getJumlah() == 48));
    }

    @Test
    void prosesPenerimaanKreditRejectsOutOfRangeTenor() {
        pesanan.setMetodeBayar(MetodeBayar.KREDIT);
        pesanan.setTenorHari(7);
        when(pesananRepository.findById(100L)).thenReturn(Optional.of(pesanan));

        TerimaPesananRequest req = new TerimaPesananRequest(List.of(new TerimaItemRequest(10L, 2)));

        ApiException ex = assertThrows(ApiException.class,
                () -> penerimaanService.prosesPenerimaan(100L, req));
        assertEquals(400, ex.getStatus().value());
        verify(barangRepository, never()).save(any());
        verify(fakturRepository, never()).save(any());
    }

    @Test
    void prosesPenerimaanRejectsNonDisetujuiOrder() {
        pesanan.setStatus(StatusPesanan.DIAJUKAN);
        when(pesananRepository.findById(100L)).thenReturn(Optional.of(pesanan));

        TerimaPesananRequest req = new TerimaPesananRequest(List.of(new TerimaItemRequest(10L, 2)));

        ApiException ex = assertThrows(ApiException.class,
                () -> penerimaanService.prosesPenerimaan(100L, req));
        assertEquals(400, ex.getStatus().value());
    }
}
