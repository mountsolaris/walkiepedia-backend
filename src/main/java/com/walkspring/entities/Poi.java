package com.walkspring.entities;

import com.walkspring.enums.ActivityStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@NoArgsConstructor
@Getter
@Setter
public class Poi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int poi_id;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = true, length = 1000)
    private String body;

    private String poi_image;

    @Column(nullable = true, updatable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime created_at;

    private LocalDateTime updated_at;

//    @ManyToOne
//    @JoinColumn(name = "source_api")
//    private SourceApi source_api;
//
//    @ManyToOne
//    @JoinColumn(name = "created_by_user")
//    private User creator;

    @Column(unique = true, length = 255)
    private String idAtSource; // ACHTUNG: Das ist NICHT die fortlaufende Datenbank-ID, sondern die Page-ID von Wikipedia-Artikeln

    @Column(length = 2083)
    private String url;

    @OneToMany(mappedBy = "poi")
    private List<PoiCheckin> PoiCheckinList;

    @Enumerated(EnumType.STRING)
    private ActivityStatus status;

// Constructor für Datenbankspeicherung mit den "nötigsten" Spalten
    public Poi(String idAtSource, String title, double latitude, double longitude) {
        this.idAtSource = idAtSource;
        this.title = title;
        this.latitude = latitude;
        this.longitude = longitude;
    }

//    Constructor für usergenerierte POIs


    public Poi(String title, String body, double latitude, double longitude, String poi_image, String url) {
        this.title = title;
        this.body = body;
        this.latitude = latitude;
        this.longitude = longitude;
        this.poi_image = poi_image;
        this.url = url;
    }
}
