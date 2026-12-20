package com.sembako.inventory_system.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "riwayat_stok")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiwayatStok {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long riwayatStokId;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "kode_barang", nullable = false)
    private Barang barang;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private JenisRiwayat jenis;

    @Column(nullable = false)
    private Integer jumlah;

    @Column(nullable = false, length = 150)
    private String alasan;

    @Column(nullable = false)
    private LocalDateTime tanggal;
}
