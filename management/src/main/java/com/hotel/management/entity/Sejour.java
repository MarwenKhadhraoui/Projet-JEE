package com.hotel.management.entity;

import com.hotel.management.enums.StatutSejour;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "sejours")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Sejour {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "date_check_in", nullable = false)
    private LocalDateTime dateCheckIn;

    @Column(name = "date_check_out")
    private LocalDateTime dateCheckOut;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StatutSejour statut = StatutSejour.EN_COURS;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reservation_id",
            nullable = false,
            unique = true)
    private Reservation reservation;
}