package com.walkspring.dtos.checkin;

import com.walkspring.dtos.poi.PoiDeliveryDTO;
import com.walkspring.dtos.user.UserResponseDTO;
import com.walkspring.entities.Poi;
import com.walkspring.entities.User;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CheckinResponseDTO {

    private PoiDeliveryDTO poi;
    private UserResponseDTO user;
    private String note;
    private LocalDateTime visitedAt = LocalDateTime.now();
    private boolean visible;

}

/*


@IdClass(Checkin_PK.class)
public class Checkin {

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

 */