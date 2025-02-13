package com.walkspring.entities;

import com.walkspring.enums.ActivityStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.catalina.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
@Getter
@Setter
public class Poi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int poi_id;

    @Column(nullable = false, precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(nullable = false, precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, length = 1000)
    private String body;

    private String poi_image;

    @Column(nullable = false, updatable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime created_at;

    private LocalDateTime updated_at;

//    @ManyToOne
//    @JoinColumn(name = "source_api")
//    private SourceApi source_api;
//
//    @ManyToOne
//    @JoinColumn(name = "created_by_user")
//    private User creator;

    @Column(length = 255)
    private String uid_at_source;

    @Column(length = 2083)
    private String url;

    private int checkins;

    @Enumerated(EnumType.STRING)
    private ActivityStatus status;


}
