package com.walkspring.dtos.poi;
// Dieses DTO dient dazu, Artikel- bzw. POI-Information ans Frontend zu liefern
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PoiDeliveryDTO {

    private String title;
    private String pageId;
    private String body;
    private double latitude;
    private double longitude;
    private String url;
    private String imageUrl;

}
