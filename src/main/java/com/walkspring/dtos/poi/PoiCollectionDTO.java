package com.walkspring.dtos.poi;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
// Dieses DTO dient dazu, die IDs der Artikel "im Umkreis" zu sammeln
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PoiCollectionDTO {

    private List<Integer> idsNearby;

}