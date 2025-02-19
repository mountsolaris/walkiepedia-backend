package com.walkspring.dtos.poi;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PoiCreationDTO {

    private String title;
    private String body;
    private double latitude;
    private double longitude;
    private String url = "";
    private String imageUrl = "";


//    Ganz basaler Constructor; minimale Information, die User:innen eingeben müssen

    public PoiCreationDTO(String title, String body, double latitude, double longitude) {
        this.title = title;
        this.body = body;
        this.latitude = latitude;
        this.longitude = longitude;
    }
}
