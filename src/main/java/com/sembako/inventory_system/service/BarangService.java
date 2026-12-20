package com.sembako.inventory_system.service;

import com.sembako.inventory_system.dto.MasterDtos.*;
import com.sembako.inventory_system.exception.ApiException;
import com.sembako.inventory_system.model.*;
import com.sembako.inventory_system.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BarangService {

    private final BarangRepository barangRepository;
    private final KategoriRepository kategoriRepository;
    private final SatuanBarangRepository satuanBarangRepository;
    private final BarangSupplierRepository barangSupplierRepository;
    private final SupplierRepository supplierRepository;
    private final DetailPesananRepository detailPesananRepository;
    private final RiwayatStokRepository riwayatStokRepository;

    @Transactional(readOnly = true)
    public List<BarangResponse> list(String query, Long kategoriId) {
        String q = query == null ? "" : query.trim().toLowerCase();
        return barangRepository.findAllByOrderByNamaBarangAsc().stream()
                .filter(b -> kategoriId == null || b.getKategori().getKategoriId().equals(kategoriId))
                .filter(b -> q.isEmpty()
                        || b.getKodeBarang().toLowerCase().contains(q)
                        || b.getNamaBarang().toLowerCase().contains(q))
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public BarangResponse getByKode(String kodeBarang) {
        return toResponse(findBarangOrThrow(kodeBarang));
    }

    @Transactional
    public BarangResponse create(BarangRequest req) {
        String kode = req.kodeBarang().trim();
        if (barangRepository.existsById(kode)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Kode barang sudah terdaftar: " + kode);
        }
        Kategori kategori = kategoriRepository.findById(req.kategoriId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Kategori tidak ditemukan"));

        Barang barang = Barang.builder()
                .kodeBarang(kode)
                .namaBarang(req.namaBarang().trim())
                .kategori(kategori)
                .satuanDasar(req.satuanDasar().trim())
                .stok(req.stok())
                .stokMinimum(req.stokMinimum())
                .build();

        Barang saved = barangRepository.save(barang);

        if (req.satuanList() != null) {
            for (SatuanRequest satReq : req.satuanList()) {
                addSatuan(saved.getKodeBarang(), satReq);
            }
        }

        return toResponse(saved);
    }

    @Transactional
    public BarangResponse update(String kodeBarang, BarangUpdateRequest req) {
        Barang barang = findBarangOrThrow(kodeBarang);
        Kategori kategori = kategoriRepository.findById(req.kategoriId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Kategori tidak ditemukan"));

        barang.setNamaBarang(req.namaBarang().trim());
        barang.setKategori(kategori);
        barang.setSatuanDasar(req.satuanDasar().trim());
        barang.setStokMinimum(req.stokMinimum());
        return toResponse(barangRepository.save(barang));
    }

    @Transactional
    public void delete(String kodeBarang) {
        Barang barang = findBarangOrThrow(kodeBarang);
        if (detailPesananRepository.existsByBarang_KodeBarang(kodeBarang)
                || riwayatStokRepository.existsByBarang_KodeBarang(kodeBarang)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Barang tidak dapat dihapus karena sudah tercatat pada pesanan atau riwayat stok");
        }
        satuanBarangRepository.deleteByBarang_KodeBarang(kodeBarang);
        barangSupplierRepository.deleteByBarang_KodeBarang(kodeBarang);
        barangRepository.delete(barang);
    }

    @Transactional(readOnly = true)
    public List<SatuanResponse> listSatuan(String kodeBarang) {
        findBarangOrThrow(kodeBarang);
        return satuanBarangRepository.findByBarang_KodeBarangOrderBySatuanBesarAsc(kodeBarang).stream()
                .map(s -> new SatuanResponse(s.getSatuanBarangId(), s.getSatuanBesar(), s.getIsiKonversi()))
                .toList();
    }

    @Transactional
    public SatuanResponse addSatuan(String kodeBarang, SatuanRequest req) {
        Barang barang = findBarangOrThrow(kodeBarang);
        String satuanBesar = req.satuanBesar().trim();
        if (satuanBesar.equalsIgnoreCase(barang.getSatuanDasar())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Satuan besar tidak boleh sama dengan satuan dasar");
        }
        if (satuanBarangRepository.existsByBarang_KodeBarangAndSatuanBesarIgnoreCase(kodeBarang, satuanBesar)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Satuan besar sudah terdaftar untuk barang ini");
        }
        SatuanBarang saved = satuanBarangRepository.save(SatuanBarang.builder()
                .barang(barang)
                .satuanBesar(satuanBesar)
                .isiKonversi(req.isiKonversi())
                .build());
        return new SatuanResponse(saved.getSatuanBarangId(), saved.getSatuanBesar(), saved.getIsiKonversi());
    }

    @Transactional
    public SatuanResponse updateSatuan(String kodeBarang, Long satuanId, SatuanRequest req) {
        Barang barang = findBarangOrThrow(kodeBarang);
        SatuanBarang satuan = satuanBarangRepository.findById(satuanId)
                .filter(s -> s.getBarang().getKodeBarang().equals(kodeBarang))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Satuan barang tidak ditemukan"));
        String namaBaru = req.satuanBesar().trim();
        if (namaBaru.equalsIgnoreCase(barang.getSatuanDasar())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Satuan besar tidak boleh sama dengan satuan dasar");
        }
        satuanBarangRepository.findByBarang_KodeBarangAndSatuanBesarIgnoreCase(kodeBarang, namaBaru)
                .filter(existing -> !existing.getSatuanBarangId().equals(satuanId))
                .ifPresent(existing -> {
                    throw new ApiException(HttpStatus.BAD_REQUEST, "Satuan besar sudah terdaftar untuk barang ini");
                });
        satuan.setSatuanBesar(namaBaru);
        satuan.setIsiKonversi(req.isiKonversi());
        SatuanBarang saved = satuanBarangRepository.save(satuan);
        return new SatuanResponse(saved.getSatuanBarangId(), saved.getSatuanBesar(), saved.getIsiKonversi());
    }

    @Transactional
    public void deleteSatuan(String kodeBarang, Long satuanId) {
        SatuanBarang satuan = satuanBarangRepository.findById(satuanId)
                .filter(s -> s.getBarang().getKodeBarang().equals(kodeBarang))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Satuan barang tidak ditemukan"));
        satuanBarangRepository.delete(satuan);
    }

    @Transactional(readOnly = true)
    public List<BarangSupplierResponse> listSuppliers(String kodeBarang) {
        findBarangOrThrow(kodeBarang);
        return barangSupplierRepository.findByBarang_KodeBarangOrderBySupplier_NamaSupplierAsc(kodeBarang).stream()
                .map(bs -> new BarangSupplierResponse(
                        bs.getBarangSupplierId(),
                        bs.getSupplier().getSupplierId(),
                        bs.getSupplier().getNamaSupplier(),
                        bs.getHargaBeli()))
                .toList();
    }

    @Transactional
    public BarangSupplierResponse addSupplierLink(String kodeBarang, BarangSupplierRequest req) {
        Barang barang = findBarangOrThrow(kodeBarang);
        Supplier supplier = supplierRepository.findById(req.supplierId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Supplier tidak ditemukan"));
        if (barangSupplierRepository.existsByBarang_KodeBarangAndSupplier_SupplierId(kodeBarang, req.supplierId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Supplier ini sudah terhubung dengan barang");
        }
        BarangSupplier saved = barangSupplierRepository.save(BarangSupplier.builder()
                .barang(barang)
                .supplier(supplier)
                .hargaBeli(req.hargaBeli())
                .build());
        return new BarangSupplierResponse(saved.getBarangSupplierId(), supplier.getSupplierId(),
                supplier.getNamaSupplier(), saved.getHargaBeli());
    }

    @Transactional
    public BarangSupplierResponse updateSupplierLink(String kodeBarang, Long bsId, BarangSupplierRequest req) {
        BarangSupplier bs = barangSupplierRepository.findById(bsId)
                .filter(item -> item.getBarang().getKodeBarang().equals(kodeBarang))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Relasi supplier barang tidak ditemukan"));
        if (!bs.getSupplier().getSupplierId().equals(req.supplierId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Supplier relasi tidak dapat diganti; hapus lalu tambahkan ulang");
        }
        bs.setHargaBeli(req.hargaBeli());
        BarangSupplier saved = barangSupplierRepository.save(bs);
        return new BarangSupplierResponse(saved.getBarangSupplierId(), saved.getSupplier().getSupplierId(),
                saved.getSupplier().getNamaSupplier(), saved.getHargaBeli());
    }

    @Transactional
    public void deleteSupplierLink(String kodeBarang, Long bsId) {
        BarangSupplier bs = barangSupplierRepository.findById(bsId)
                .filter(item -> item.getBarang().getKodeBarang().equals(kodeBarang))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Relasi supplier barang tidak ditemukan"));
        barangSupplierRepository.delete(bs);
    }

    public Barang findBarangOrThrow(String kodeBarang) {
        return barangRepository.findById(kodeBarang)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Barang tidak ditemukan: " + kodeBarang));
    }

    public BarangResponse toResponse(Barang b) {
        List<SatuanResponse> satuanList = satuanBarangRepository
                .findByBarang_KodeBarangOrderBySatuanBesarAsc(b.getKodeBarang()).stream()
                .map(s -> new SatuanResponse(s.getSatuanBarangId(), s.getSatuanBesar(), s.getIsiKonversi()))
                .toList();
        List<BarangSupplierResponse> supplierList = barangSupplierRepository
                .findByBarang_KodeBarangOrderBySupplier_NamaSupplierAsc(b.getKodeBarang()).stream()
                .map(bs -> new BarangSupplierResponse(
                        bs.getBarangSupplierId(),
                        bs.getSupplier().getSupplierId(),
                        bs.getSupplier().getNamaSupplier(),
                        bs.getHargaBeli()))
                .toList();
        return new BarangResponse(
                b.getKodeBarang(),
                b.getNamaBarang(),
                b.getKategori().getKategoriId(),
                b.getKategori().getNamaKategori(),
                b.getSatuanDasar(),
                b.getStok(),
                b.getStokMinimum(),
                b.getStok() <= b.getStokMinimum(),
                satuanList,
                supplierList
        );
    }
}
