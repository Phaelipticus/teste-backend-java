package com.rethink.challenge.exchange.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "currencies")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Currency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "currency_id")
    private Integer id;

    @Column(name = "currency_label", nullable = false, unique = true)
    private String label;

    @Column(name = "currency_value", nullable = false)
    private Double value;

    @Column(name = "currency_tax", nullable = false)
    private Double tax;
}
