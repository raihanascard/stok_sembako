package com.sembako.inventory_system.dto;

import com.sembako.inventory_system.model.JenisRiwayat;
import com.sembako.inventory_system.model.MetodeBayar;
import com.sembako.inventory_system.model.StatusBayar;
import com.sembako.inventory_system.model.StatusPesanan;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class TransaksiDtos {

    private TransaksiDtos() {}

    public record PesananItemRequest(
            @NotBlank(message = "Kode barang wajib diisi") String kodeBarang,
            @NotBlank(message = "Satuan wajib diisi") String satuan,
            @NotNull(message = "Jumlah pesan wajib diisi") @Min(value = 1, message = "Jumlah pesan minimal 1") Integer jumlahPesan,
            @PositiveOrZero(message = "Harga satuan tidak boleh negatif") Double hargaSatuan
    ) {}

    public record PesananRequest(
            @NotNull(message = "Supplier wajib dipilih") Long supplierId,
            Boolean ajukanLangsung,
            @NotEmpty(message = "Pesanan minimal berisi 1 item barang") List<@Valid PesananItemRequest> items
    ) {}

    public record PesananStatusRequest(
            @NotNull(message = "Status persetujuan wajib diisi") StatusPesanan status,
            MetodeBayar metodeBayar,
            Integer tenorHari
    ) {}

    public record PesananItemResponse(
            Long detailPesananId,
            String kodeBarang,
            String namaBarang,
            String satuanDasar,
            String satuan,
            Integer isiKonversi,
            Integer jumlahPesan,
            Integer jumlahDiterima,
            Double hargaSatuan,
            Double subtotal
    ) {}

    public record PesananResponse(
            Long pesananId,
            Long supplierId,
            String namaSupplier,
            String alamatSupplier,
            String teleponSupplier,
            LocalDate tanggalPesan,
            StatusPesanan status,
            LocalDate tanggalTerima,
            MetodeBayar metodeBayar,
            Integer tenorHari,
            Double totalEstimasi,
            Long fakturId,
            List<PesananItemResponse> items
    ) {}

    public record TerimaItemRequest(
            @NotNull(message = "ID detail pesanan wajib diisi") Long detailPesananId,
            @NotNull(message = "Jumlah diterima wajib diisi") @Min(value = 0, message = "Jumlah diterima tidak boleh negatif") Integer jumlahDiterima
    ) {}

    public record TerimaPesananRequest(
            @NotEmpty(message = "Daftar item penerimaan wajib diisi") List<@Valid TerimaItemRequest> items
    ) {}

    public record FakturResponse(
            Long fakturId,
            Long pesananId,
            Long supplierId,
            String namaSupplier,
            LocalDate tanggalPesan,
            LocalDate tanggalTerima,
            Double totalBayar,
            MetodeBayar metodeBayar,
            LocalDate jatuhTempo,
            StatusBayar statusBayar,
            LocalDate tanggalBayar,
            String statusJatuhTempo,
            List<PesananItemResponse> items
    ) {}

    public record BarangKeluarRequest(
            @NotBlank(message = "Kode barang wajib dipilih") String kodeBarang,
            @NotNull(message = "Jumlah keluar wajib diisi") @Min(value = 1, message = "Jumlah keluar minimal 1") Integer jumlah,
            @NotBlank(message = "Alasan barang keluar wajib diisi") String alasan
    ) {}

    public record BarangKeluarItemRequest(
            @NotBlank(message = "Kode barang wajib dipilih") String kodeBarang,
            @NotNull(message = "Jumlah keluar wajib diisi") @Min(value = 1, message = "Jumlah keluar minimal 1") Integer jumlah
    ) {}

    public record BarangKeluarBatchRequest(
            @NotBlank(message = "Alasan barang keluar wajib diisi") String alasan,
            @NotEmpty(message = "Minimal pilih 1 barang keluar") List<@Valid BarangKeluarItemRequest> items
    ) {}

    public record RiwayatStokResponse(
            Long riwayatStokId,
            String kodeBarang,
            String namaBarang,
            String satuanDasar,
            JenisRiwayat jenis,
            Integer jumlah,
            String alasan,
            LocalDateTime tanggal
    ) {}

    public record DashboardResponse(
            long totalBarang,
            long totalStokMenipis,
            long totalFakturJatuhTempo,
            long totalFakturKreditBelumLunas,
            long totalPesananMenunggu,
            long totalPesananDisetujui,
            List<MasterDtos.BarangResponse> stokMenipisList,
            List<FakturResponse> fakturJatuhTempoList,
            List<FakturResponse> fakturKreditBelumLunasList,
            List<PesananResponse> pesananMenungguList,
            List<PesananResponse> pesananDisetujuiList
    ) {}
}
