package com.sembako.inventory_system.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "barang")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Barang {

    @Id
    @Column(length = 50)
    private String kodeBarang;

    @Column(nullable = false, length = 120)
    private String namaBarang;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "kategori_id", nullable = false)
    private Kategori kategori;

    @Column(nullable = false, length = 30)
    private String satuanDasar;

    @Column(nullable = false)
    private Integer stok;

    @Column(nullable = false)
    private Integer stokMinimum;
}
