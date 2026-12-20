package com.sembako.inventory_system.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "satuan_barang",
    uniqueConstraints = @UniqueConstraint(columnNames = {"kode_barang", "satuan_besar"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SatuanBarang {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long satuanBarangId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "kode_barang", nullable = false)
    private Barang barang;

    @Column(nullable = false, length = 30)
    private String satuanBesar;

    @Column(nullable = false)
    private Integer isiKonversi;
}
