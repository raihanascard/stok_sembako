package com.sembako.inventory_system.service;

import com.sembako.inventory_system.dto.TransaksiDtos.*;
import com.sembako.inventory_system.exception.ApiException;
import com.sembako.inventory_system.model.*;
import com.sembako.inventory_system.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PesananService {

    private final PesananRepository pesananRepository;
    private final SupplierRepository supplierRepository;
    private final BarangRepository barangRepository;
    private final SatuanBarangRepository satuanBarangRepository;
    private final BarangSupplierRepository barangSupplierRepository;
    private final FakturRepository fakturRepository;

    @Transactional(readOnly = true)
    public List<PesananResponse> list(StatusPesanan status) {
        List<Pesanan> list = status == null
                ? pesananRepository.findAllByOrderByPesananIdDesc()
                : pesananRepository.findByStatusOrderByPesananIdDesc(status);
        return list.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PesananResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional
    public PesananResponse create(PesananRequest req) {
        Supplier supplier = supplierRepository.findById(req.supplierId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Supplier tidak ditemukan"));

        boolean ajukan = req.ajukanLangsung() == null || req.ajukanLangsung();
        Pesanan pesanan = Pesanan.builder()
                .supplier(supplier)
                .tanggalPesan(LocalDate.now())
                .status(ajukan ? StatusPesanan.DIAJUKAN : StatusPesanan.DRAFT)
                .build();

        List<DetailPesanan> details = buildDetails(pesanan, supplier, req.items());
        pesanan.setDetails(details);
        return toResponse(pesananRepository.save(pesanan));
    }

    @Transactional
    public PesananResponse updateDraft(Long id, PesananRequest req) {
        Pesanan pesanan = findOrThrow(id);
        if (pesanan.getStatus() != StatusPesanan.DRAFT) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Hanya pesanan berstatus DRAFT yang dapat diubah");
        }
        Supplier supplier = supplierRepository.findById(req.supplierId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Supplier tidak ditemukan"));

        pesanan.setSupplier(supplier);
        pesanan.setTanggalPesan(LocalDate.now());
        pesanan.getDetails().clear();
        pesanan.getDetails().addAll(buildDetails(pesanan, supplier, req.items()));
        if (Boolean.TRUE.equals(req.ajukanLangsung())) {
            pesanan.setStatus(StatusPesanan.DIAJUKAN);
        }
        return toResponse(pesananRepository.save(pesanan));
    }

    @Transactional
    public void deleteDraft(Long id) {
        Pesanan pesanan = findOrThrow(id);
        if (pesanan.getStatus() != StatusPesanan.DRAFT) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Hanya pesanan berstatus DRAFT yang dapat dihapus");
        }
        pesananRepository.delete(pesanan);
    }

    @Transactional
    public PesananResponse ajukan(Long id) {
        Pesanan pesanan = findOrThrow(id);
        if (pesanan.getStatus() != StatusPesanan.DRAFT) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Hanya pesanan berstatus DRAFT yang dapat diajukan");
        }
        if (pesanan.getDetails().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Pesanan tidak boleh kosong");
        }
        pesanan.setStatus(StatusPesanan.DIAJUKAN);
        pesanan.setTanggalPesan(LocalDate.now());
        return toResponse(pesananRepository.save(pesanan));
    }

    @Transactional
    public PesananResponse updateStatusByOwner(Long id, PesananStatusRequest req) {
        Pesanan pesanan = findOrThrow(id);
        if (pesanan.getStatus() != StatusPesanan.DIAJUKAN) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Status hanya dapat diputuskan untuk pesanan berstatus DIAJUKAN");
        }
        if (req.status() != StatusPesanan.DISETUJUI && req.status() != StatusPesanan.DITOLAK) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Owner hanya dapat mengubah status ke DISETUJUI atau DITOLAK");
        }
        if (req.status() == StatusPesanan.DISETUJUI) {
            if (req.metodeBayar() == null) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Metode pembayaran (CASH atau KREDIT) wajib dipilih saat menyetujui pesanan");
            }
            if (req.metodeBayar() == MetodeBayar.KREDIT) {
                if (req.tenorHari() == null || req.tenorHari() < 14 || req.tenorHari() > 30) {
                    throw new ApiException(HttpStatus.BAD_REQUEST,
                            "Jatuh tempo faktur kredit harus dalam rentang 14 sampai 30 hari");
                }
                pesanan.setTenorHari(req.tenorHari());
            } else {
                pesanan.setTenorHari(null);
            }
            pesanan.setMetodeBayar(req.metodeBayar());
        } else {
            pesanan.setMetodeBayar(null);
            pesanan.setTenorHari(null);
        }

        pesanan.setStatus(req.status());
        return toResponse(pesananRepository.save(pesanan));
    }

    private List<DetailPesanan> buildDetails(Pesanan pesanan, Supplier supplier, List<PesananItemRequest> items) {
        List<DetailPesanan> details = new ArrayList<>();
        for (PesananItemRequest item : items) {
            Barang barang = barangRepository.findById(item.kodeBarang().trim())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                            "Barang tidak ditemukan: " + item.kodeBarang()));

            String satuanInput = item.satuan().trim();
            String satuanFinal;
            int isiKonversi;
            if (satuanInput.equalsIgnoreCase(barang.getSatuanDasar())) {
                satuanFinal = barang.getSatuanDasar();
                isiKonversi = 1;
            } else {
                SatuanBarang sb = satuanBarangRepository
                        .findByBarang_KodeBarangAndSatuanBesarIgnoreCase(barang.getKodeBarang(), satuanInput)
                        .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST,
                                "Satuan '" + satuanInput + "' tidak terdaftar pada barang " + barang.getNamaBarang()));
                satuanFinal = sb.getSatuanBesar();
                isiKonversi = sb.getIsiKonversi();
            }

            Double hargaSatuan = item.hargaSatuan();
            if (hargaSatuan == null) {
                hargaSatuan = barangSupplierRepository
                        .findByBarang_KodeBarangAndSupplier_SupplierId(barang.getKodeBarang(), supplier.getSupplierId())
                        .map(BarangSupplier::getHargaBeli)
                        .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST,
                                "Harga satuan wajib diisi untuk barang " + barang.getNamaBarang()));
            }
            if (hargaSatuan < 0) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Harga satuan tidak boleh negatif");
            }

            details.add(DetailPesanan.builder()
                    .pesanan(pesanan)
                    .barang(barang)
                    .satuan(satuanFinal)
                    .isiKonversi(isiKonversi)
                    .jumlahPesan(item.jumlahPesan())
                    .hargaSatuan(hargaSatuan)
                    .build());
        }
        return details;
    }

    public Pesanan findOrThrow(Long id) {
        return pesananRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Pesanan tidak ditemukan"));
    }

    public PesananResponse toResponse(Pesanan p) {
        List<PesananItemResponse> itemResponses = p.getDetails().stream()
                .map(d -> {
                    int qtyForSubtotal = d.getJumlahDiterima() != null ? d.getJumlahDiterima() : d.getJumlahPesan();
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
                            qtyForSubtotal * d.getHargaSatuan()
                    );
                })
                .toList();

        double total = itemResponses.stream().mapToDouble(PesananItemResponse::subtotal).sum();
        Long fakturId = fakturRepository.findAllByOrderByFakturIdDesc().stream()
                .filter(f -> f.getPesanan().getPesananId().equals(p.getPesananId()))
                .map(Faktur::getFakturId)
                .findFirst()
                .orElse(null);

        return new PesananResponse(
                p.getPesananId(),
                p.getSupplier().getSupplierId(),
                p.getSupplier().getNamaSupplier(),
                p.getSupplier().getAlamat(),
                p.getSupplier().getNoTelepon(),
                p.getTanggalPesan(),
                p.getStatus(),
                p.getTanggalTerima(),
                p.getMetodeBayar(),
                p.getTenorHari(),
                total,
                fakturId,
                itemResponses
        );
    }
}
