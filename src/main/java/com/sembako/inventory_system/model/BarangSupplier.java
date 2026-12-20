package com.sembako.inventory_system.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "barang_supplier",
    uniqueConstraints = @UniqueConstraint(columnNames = {"kode_barang", "supplier_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BarangSupplier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long barangSupplierId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "kode_barang", nullable = false)
    private Barang barang;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @Column(nullable = false)
    private Double hargaBeli;
}
