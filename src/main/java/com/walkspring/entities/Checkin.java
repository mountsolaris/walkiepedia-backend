package com.walkspring.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.walkspring.enums.CheckinStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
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
    @JoinColumn(name = "poi_id")
    @JsonBackReference
    private Poi poi;

    @Id
    @ManyToOne
    @JoinColumn(name = "userId")
    @JsonBackReference
    private User user;

    private String note;

    @Column(updatable = false)
    private LocalDateTime visitedAt = LocalDateTime.now();

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    @Enumerated(EnumType.STRING)
    private CheckinStatus visibility;

    public Checkin(Poi poi, String note, CheckinStatus visibility) {
        this.poi = poi;
        this.note = note;
        this.visibility = visibility;
    }
}
