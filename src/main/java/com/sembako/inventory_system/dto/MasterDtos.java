package com.sembako.inventory_system.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.List;

public final class MasterDtos {

    private MasterDtos() {}

    public record KategoriRequest(
            @NotBlank(message = "Nama kategori wajib diisi") String namaKategori
    ) {}

    public record KategoriResponse(
            Long kategoriId,
            String namaKategori
    ) {}

    public record SatuanRequest(
            @NotBlank(message = "Satuan besar wajib diisi") String satuanBesar,
            @NotNull(message = "Isi konversi wajib diisi") @Min(value = 1, message = "Isi konversi minimal 1") Integer isiKonversi
    ) {}

    public record BarangRequest(
            @NotBlank(message = "Kode barang wajib diisi") String kodeBarang,
            @NotBlank(message = "Nama barang wajib diisi") String namaBarang,
            @NotNull(message = "Kategori wajib dipilih") Long kategoriId,
            @NotBlank(message = "Satuan dasar wajib diisi") String satuanDasar,
            @NotNull(message = "Stok awal wajib diisi") @Min(value = 0, message = "Stok tidak boleh negatif") Integer stok,
            @NotNull(message = "Stok minimum wajib diisi") @Min(value = 0, message = "Stok minimum tidak boleh negatif") Integer stokMinimum,
            List<@Valid SatuanRequest> satuanList
    ) {}

    public record BarangUpdateRequest(
            @NotBlank(message = "Nama barang wajib diisi") String namaBarang,
            @NotNull(message = "Kategori wajib dipilih") Long kategoriId,
            @NotBlank(message = "Satuan dasar wajib diisi") String satuanDasar,
            @NotNull(message = "Stok minimum wajib diisi") @Min(value = 0, message = "Stok minimum tidak boleh negatif") Integer stokMinimum
    ) {}

    public record SatuanResponse(
            Long satuanBarangId,
            String satuanBesar,
            Integer isiKonversi
    ) {}

    public record SupplierRequest(
            @NotBlank(message = "Nama supplier wajib diisi") String namaSupplier,
            @NotBlank(message = "Alamat supplier wajib diisi") String alamat,
            @NotBlank(message = "Nomor telepon wajib diisi") String noTelepon
    ) {}

    public record SupplierResponse(
            Long supplierId,
            String namaSupplier,
            String alamat,
            String noTelepon
    ) {}

    public record BarangSupplierRequest(
            @NotNull(message = "Supplier wajib dipilih") Long supplierId,
            @NotNull(message = "Harga beli wajib diisi") @PositiveOrZero(message = "Harga beli tidak boleh negatif") Double hargaBeli
    ) {}

    public record BarangSupplierResponse(
            Long barangSupplierId,
            Long supplierId,
            String namaSupplier,
            Double hargaBeli
    ) {}

    public record BarangResponse(
            String kodeBarang,
            String namaBarang,
            Long kategoriId,
            String namaKategori,
            String satuanDasar,
            Integer stok,
            Integer stokMinimum,
            boolean stokMenipis,
            List<SatuanResponse> satuanList,
            List<BarangSupplierResponse> supplierList
    ) {}
}
