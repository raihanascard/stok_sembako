package com.sembako.inventory_system.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pesanan")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pesanan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long pesananId;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @Column(nullable = false)
    private LocalDate tanggalPesan;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusPesanan status;

    private LocalDate tanggalTerima;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private MetodeBayar metodeBayar;

    private Integer tenorHari;

    @OneToMany(mappedBy = "pesanan", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DetailPesanan> details = new ArrayList<>();
}
