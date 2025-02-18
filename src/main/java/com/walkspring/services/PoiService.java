package com.walkspring.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.walkspring.dtos.poi.PoiCollectionDTO;
import com.walkspring.dtos.poi.PoiDeliveryDTO;
import com.walkspring.entities.Poi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PoiService {

    private final PoiApiService poiApiService;
    private final PoiRepositoryService poiRepositoryService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    public PoiService(PoiApiService poiApiService, PoiRepositoryService poiRepositoryService) {
        this.poiApiService = poiApiService;
        this.poiRepositoryService = poiRepositoryService;
    }

    private <T> T getRandomElement(List<T> list) {
        return list.isEmpty() ? null : list.get((int) (Math.random() * list.size()));
    }


    private boolean isPoiComplete(Poi poi) {
        return poi.getTitle() != null && !poi.getTitle().isEmpty()
                && poi.getBody() != null && !poi.getBody().isEmpty()
                && poi.getLatitude() != 0
                && poi.getLongitude() != 0
                && poi.getPoi_image() != null && !poi.getPoi_image().isEmpty();
    }

    public JsonNode findOrFetchPoi(double lat, double lon, int radius) {
        List<Poi> nearbyPois = poiRepositoryService.getNearbyPois(lat, lon, radius);
        int maxAttempts = 3; // Maximal 3 Versuche mit größerem Radius
        int attempts = 0;

        while (nearbyPois.size() < 4 && attempts < maxAttempts) {
            List<PoiCollectionDTO> collectedArticles = poiApiService.collectNearbyArticles(lat, lon, radius);

            if (!collectedArticles.isEmpty()) {
                poiRepositoryService.saveCollectionToDatabase(collectedArticles);
                nearbyPois = poiRepositoryService.getNearbyPois(lat, lon, radius);
            }

            // Falls immer noch zu wenige POIs da sind, Radius vergrößern
            if (nearbyPois.size() < 4) {
                radius *= 1.5; // Radius um 50% vergrößern
                attempts++;
            }
        }

        Poi poi = getRandomFromList(nearbyPois);

        if (poi == null) {
            throw new RuntimeException("Fehler: Kein POI nach mehreren API-Anfragen gefunden.");
        }

        return objectMapper.valueToTree(poiToDelivery(fetchAndEnrichPoi(poi)));
    }


    private Poi fetchAndEnrichPoi(Poi poi) {
        if (isPoiComplete(poi)) {
            return poi;
        }
        JsonNode articleData = poiApiService.fetchArticleById(poi.getIdAtSource());
        if (articleData != null) {
            updatePoiWithArticleData(poi, articleData);
            poiRepositoryService.saveOrUpdatePoi(poi);
        }
        return poi;
    }

    private void updatePoiWithArticleData(Poi poi, JsonNode articleData) {
        JsonNode pageNode = articleData.path("query").path("pages").path(poi.getIdAtSource());
        poi.setBody(pageNode.path("extract").asText());
        poi.setPoi_image(pageNode.path("thumbnail").path("source").asText());
        poi.setUrl(pageNode.path("canonicalurl").asText());
    }


    private Poi getRandomFromList(List<Poi> pois) {
        return getRandomElement(pois);
    }

    private String getRandomPageIdFromCollection(List<PoiCollectionDTO> poiCollection) {
        PoiCollectionDTO randomDto = getRandomElement(poiCollection);
        if (randomDto == null) {
            throw new RuntimeException("Cannot create Random from empty article list");
        }
        return randomDto.getPageid();
    }

    private PoiDeliveryDTO poiToDelivery(Poi poi) {
        return new PoiDeliveryDTO(
                poi.getTitle(),
                poi.getIdAtSource(),
                poi.getBody(),
                poi.getLatitude(),
                poi.getLongitude(),
                poi.getUrl(),
                poi.getPoi_image()
        );
    }

    public JsonNode hardcodedPoi() {
        PoiDeliveryDTO hardcodedPoi = new PoiDeliveryDTO(
                "Coders.Bay",
                "SW2.9",
                "Die Coders.Bay Vienna ist ein wunderschöner Ort im Herzen des Gasometers. Sie ist bekannt für großartigen Kaffee, ein herrliches Panorama und gesundes Essen. Besondere Aufmerksamkeit erhielt die Coders.Bay im Feber 2025, als die Software-Gruppe 2.9 ihre hervorragend konzipierten und definitiv bug-befreiten Projekte präsentierte. Hugo++!",
                48.18487979280497,
                16.421012727226096,
                "https://www.codersbay.wien",
                "https://cdn.vuetifyjs.com/images/cards/sunshine.jpg"
        );


        return objectMapper.valueToTree(hardcodedPoi);
    }

    public JsonNode createNewPoi(JsonNode poiToCreate) {
        Poi newPoi = new Poi(
                poiToCreate.path("title").asText(),
                poiToCreate.path("body").asText(),
                poiToCreate.path("latitude").asDouble(),
                poiToCreate.path("longitude").asDouble(),
                poiToCreate.path("image").asText(),
                poiToCreate.path("url").asText()
                );

        poiRepositoryService.saveOrUpdatePoi(newPoi); // Speichern in die DB

        return objectMapper.valueToTree(newPoi); // Als JSON zurückgeben
    }

}
