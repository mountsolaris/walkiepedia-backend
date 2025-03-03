package com.walkspring.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Cascade;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.time.LocalDateTime;

@Entity
@EntityListeners(AuditingEntityListener.class)
@NoArgsConstructor
@Getter
@Setter
//Weitere Constructors notwendig?

@IdClass(Checkin_PK.class)
public class Checkin {

    @Id
    @ManyToOne
    @JoinColumn(name = "poiId")
    @JsonBackReference
    private Poi poi;

    @Id
    @ManyToOne
    @JoinColumn(name = "userId")
    @JsonBackReference
    private User user;

    private String note;

    @OneToOne(cascade = CascadeType.REMOVE)
    @JoinColumn(name = "image_id")
    private Image checkinImage;

    @Column(updatable = false)
    private LocalDateTime visitedAt = LocalDateTime.now();

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    private boolean visible;

    public Checkin(Poi poi, String note, boolean visible) {
        this.poi = poi;
        this.note = note;
        this.visible = visible;
    }
}
