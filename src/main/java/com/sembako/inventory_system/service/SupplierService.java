package com.sembako.inventory_system.service;

import com.sembako.inventory_system.dto.MasterDtos.SupplierRequest;
import com.sembako.inventory_system.dto.MasterDtos.SupplierResponse;
import com.sembako.inventory_system.exception.ApiException;
import com.sembako.inventory_system.model.Supplier;
import com.sembako.inventory_system.repository.BarangSupplierRepository;
import com.sembako.inventory_system.repository.PesananRepository;
import com.sembako.inventory_system.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final PesananRepository pesananRepository;
    private final BarangSupplierRepository barangSupplierRepository;

    public List<SupplierResponse> list(String query) {
        String q = query == null ? "" : query.trim().toLowerCase();
        return supplierRepository.findAllByOrderByNamaSupplierAsc().stream()
                .filter(s -> q.isEmpty()
                        || s.getNamaSupplier().toLowerCase().contains(q)
                        || s.getAlamat().toLowerCase().contains(q)
                        || s.getNoTelepon().toLowerCase().contains(q))
                .map(this::toResponse)
                .toList();
    }

    public SupplierResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional
    public SupplierResponse create(SupplierRequest req) {
        Supplier supplier = Supplier.builder()
                .namaSupplier(req.namaSupplier().trim())
                .alamat(req.alamat().trim())
                .noTelepon(req.noTelepon().trim())
                .build();
        return toResponse(supplierRepository.save(supplier));
    }

    @Transactional
    public SupplierResponse update(Long id, SupplierRequest req) {
        Supplier supplier = findOrThrow(id);
        supplier.setNamaSupplier(req.namaSupplier().trim());
        supplier.setAlamat(req.alamat().trim());
        supplier.setNoTelepon(req.noTelepon().trim());
        return toResponse(supplierRepository.save(supplier));
    }

    @Transactional
    public void delete(Long id) {
        Supplier supplier = findOrThrow(id);
        if (pesananRepository.existsBySupplier_SupplierId(id)
                || !barangSupplierRepository.findBySupplier_SupplierId(id).isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Supplier tidak dapat dihapus karena masih terhubung dengan barang atau pesanan");
        }
        supplierRepository.delete(supplier);
    }

    public Supplier findOrThrow(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Supplier tidak ditemukan"));
    }

    private SupplierResponse toResponse(Supplier s) {
        return new SupplierResponse(s.getSupplierId(), s.getNamaSupplier(), s.getAlamat(), s.getNoTelepon());
    }
}
