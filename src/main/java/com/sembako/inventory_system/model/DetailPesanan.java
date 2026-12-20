package com.sembako.inventory_system.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "detail_pesanan")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DetailPesanan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long detailPesananId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pesanan_id", nullable = false)
    private Pesanan pesanan;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "kode_barang", nullable = false)
    private Barang barang;

    @Column(nullable = false, length = 30)
    private String satuan;

    // Snapshot conversion factor at order time so historical unit changes do not alter past receipts.
    @Column(nullable = false)
    private Integer isiKonversi;

    @Column(nullable = false)
    private Integer jumlahPesan;

    private Integer jumlahDiterima;

    @Column(nullable = false)
    private Double hargaSatuan;
}
