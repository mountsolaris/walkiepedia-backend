package com.walkspring.entities;

import com.walkspring.enums.CheckinStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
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

@IdClass(PoiCheckin_PK.class)
public class PoiCheckin {

    @Id
    @ManyToOne
    @JoinColumn(name = "poi_id")
    private Poi poi;

    @Id
    @ManyToOne
    @JoinColumn(name = "userId")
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

}
