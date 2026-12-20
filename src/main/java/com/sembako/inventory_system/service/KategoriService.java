package com.sembako.inventory_system.service;

import com.sembako.inventory_system.dto.MasterDtos.KategoriRequest;
import com.sembako.inventory_system.dto.MasterDtos.KategoriResponse;
import com.sembako.inventory_system.exception.ApiException;
import com.sembako.inventory_system.model.Kategori;
import com.sembako.inventory_system.repository.BarangRepository;
import com.sembako.inventory_system.repository.KategoriRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class KategoriService {

    private final KategoriRepository kategoriRepository;
    private final BarangRepository barangRepository;

    public List<KategoriResponse> list() {
        return kategoriRepository.findAllByOrderByNamaKategoriAsc()
                .stream()
                .map(k -> new KategoriResponse(k.getKategoriId(), k.getNamaKategori()))
                .toList();
    }

    @Transactional
    public KategoriResponse create(KategoriRequest req) {
        String nama = req.namaKategori().trim();
        if (kategoriRepository.existsByNamaKategoriIgnoreCase(nama)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Nama kategori sudah ada");
        }
        Kategori saved = kategoriRepository.save(Kategori.builder().namaKategori(nama).build());
        return new KategoriResponse(saved.getKategoriId(), saved.getNamaKategori());
    }

    @Transactional
    public KategoriResponse update(Long id, KategoriRequest req) {
        Kategori kategori = kategoriRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Kategori tidak ditemukan"));
        String nama = req.namaKategori().trim();
        if (kategoriRepository.existsByNamaKategoriIgnoreCaseAndKategoriIdNot(nama, id)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Nama kategori sudah digunakan");
        }
        kategori.setNamaKategori(nama);
        Kategori saved = kategoriRepository.save(kategori);
        return new KategoriResponse(saved.getKategoriId(), saved.getNamaKategori());
    }

    @Transactional
    public void delete(Long id) {
        if (!kategoriRepository.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Kategori tidak ditemukan");
        }
        if (barangRepository.existsByKategori_KategoriId(id)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Kategori tidak dapat dihapus karena masih digunakan oleh barang");
        }
        kategoriRepository.deleteById(id);
    }
}
