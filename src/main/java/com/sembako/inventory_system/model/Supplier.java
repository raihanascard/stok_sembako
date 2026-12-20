package com.sembako.inventory_system.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "supplier")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Supplier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long supplierId;

    @Column(nullable = false, length = 120)
    private String namaSupplier;

    @Column(nullable = false, length = 255)
    private String alamat;

    @Column(nullable = false, length = 30)
    private String noTelepon;
}
