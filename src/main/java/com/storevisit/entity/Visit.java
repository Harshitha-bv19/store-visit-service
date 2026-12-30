package com.storevisit.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Data
@Table(name = "visits")
public class Visit {

    @Id
    @Column(name = "visit_id")
    private UUID visitId;

    @Column(name = "store_id", nullable = false)
    private String storeId;

    @Column(name = "rep_id", nullable = false)
    private String repId;

    @Column(name = "captured_at", nullable = false)
    private Instant capturedAt;

    @OneToMany(
            mappedBy = "visit",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<Photo> photos = new ArrayList<>();

    @OneToMany(
            mappedBy = "visit",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<Answer> answers = new ArrayList<>();

}