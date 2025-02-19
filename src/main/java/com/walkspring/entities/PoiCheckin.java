package com.walkspring.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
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
    private LocalDateTime visitedAt;
    private boolean disclosed;

}
