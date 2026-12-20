package com.sembako.inventory_system.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "faktur")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Faktur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long fakturId;

    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "pesanan_id", nullable = false, unique = true)
    private Pesanan pesanan;

    @Column(nullable = false)
    private Double totalBayar;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MetodeBayar metodeBayar;

    private LocalDate jatuhTempo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusBayar statusBayar;

    private LocalDate tanggalBayar;
}
