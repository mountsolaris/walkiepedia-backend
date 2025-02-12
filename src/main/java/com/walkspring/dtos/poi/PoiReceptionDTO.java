package com.walkspring.dtos.poi;
// Dieses DTO dient der Verarbeitung des Wikipedia-Artikels
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PoiReceptionDTO {

    private String title;
    private String body;
    private String uid_at_api;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String url;

}
