package com.sembako.inventory_system.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "kategori")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Kategori {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long kategoriId;

    @Column(nullable = false, unique = true, length = 80)
    private String namaKategori;
}
