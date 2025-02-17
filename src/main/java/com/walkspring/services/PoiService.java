package com.walkspring.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.walkspring.dtos.poi.PoiCollectionDTO;
import com.walkspring.dtos.poi.PoiCreationDTO;
import com.walkspring.dtos.poi.PoiDeliveryDTO;
import com.walkspring.entities.Poi;
import com.walkspring.repositories.PoiCrudRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;


@Service
public class PoiService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public PoiService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("https://de.wikipedia.org/w/api.php").build();
    }

    @Autowired
    PoiCrudRepository poiCrudRepository;

    private List<Poi> nearbyPoiInDatabase(double lat, double lon, int r) {
        double rKm = (double) r / 1000;
        return poiCrudRepository.findPoisNearLocation(lat, lon, rKm);
    }

    private JsonNode fetchNearbyArticles(double lat, double lon, int radius) {
        try {
            return webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .queryParam("action", "query")
                            .queryParam("format", "json")
                            .queryParam("list", "geosearch")
                            .queryParam("gslimit", 50)
                            .queryParam("gscoord", lat + "|" + lon)
                            .queryParam("gsradius", radius)
                            .build()
                    )
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();
        } catch (Exception e) {
            System.err.println(e.getMessage());
            return (JsonNodeFactory.instance.objectNode().put("error", "Fehler beim Abrufen."));
        }
    }

    private JsonNode fetchArticleById(String id) {
        try {
            return webClient.get()
                    .uri(uriBuilder -> uriBuilder
                                    .queryParam("action", "query")
                                    .queryParam("format", "json")
                                    .queryParam("prop", "extracts|coordinates|info|pageimages")
                                    .queryParam("pithumbsize", 500)
                                    .queryParam("inprop", "url")
                                    .queryParam("explaintext", "true")
                                    .queryParam("exsentences", 5)
                                    .queryParam("exintro", 1)
//                            .queryParam("exchars", 1000)
                                    .queryParam("pageids", id)
                                    .build()
                    )
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();
        } catch (Exception e) {
            System.err.println(e.getMessage());
            return null;
        }
    }

    public List<PoiCollectionDTO> collectNearbyArticles(double lat, double lon, int radius) {
        List<PoiCollectionDTO> nearbyArticles = new ArrayList<>();
        int maxRadius = 1000;

        do {
            JsonNode nearbyArticlesNode = fetchNearbyArticles(lat, lon, radius);

            if (nearbyArticlesNode == null) {
                throw new RuntimeException("Error fetching nearby articles");
            }

            JsonNode geosearchNode = nearbyArticlesNode.path("query").path("geosearch");

            if (geosearchNode.isArray() && geosearchNode.size() > 0) {
                geosearchNode.forEach(obj -> {
                    if (obj.has("pageid") && obj.has("title") && obj.has("lat") && obj.has("lon")) {
                        nearbyArticles.add(new PoiCollectionDTO(
                                obj.path("pageid").asText(),
                                obj.path("title").asText(),
                                obj.path("lat").asDouble(),
                                obj.path("lon").asDouble()
                        ));
                    }
                });
            } else if (radius <= maxRadius) {
                radius += 20;
            } else {
                break;
            }
        } while (nearbyArticles.isEmpty());

        return nearbyArticles;
    }

    public void saveCollectionToDatabase(List<PoiCollectionDTO> collection) {
        List<Poi> newPois = new ArrayList<>();

        if (collection.size() > 0) {
            for (PoiCollectionDTO collectionItem : collection) {
                Poi poi = new Poi(
                        collectionItem.getPageid(),
                        collectionItem.getTitle(),
                        collectionItem.getLatitude(),
                        collectionItem.getLongitude()
                );

                if (!poiCrudRepository.existsByIdAtSource(poi.getIdAtSource())) {
                    newPois.add(poi);
                }
            }
            if (!newPois.isEmpty()) {
                poiCrudRepository.saveAll(newPois);
            }
        } else throw new RuntimeException("Error saving empty collection");
    }

    public String getRandomPageIdFromCollection(List<PoiCollectionDTO> poiCollection) {
        if (poiCollection.size() > 0) {
            int x = (int) (Math.random() * poiCollection.size());
            PoiCollectionDTO randomPoi = poiCollection.get(x);
            return randomPoi.getPageid();
        } else throw new RuntimeException("Cannot create Random from empty article list");
    }

    public JsonNode getRandomPoiByCoordinates(double lat, double lon) {
        List<PoiCollectionDTO> poiCollection = collectNearbyArticles(lat, lon, 200);
        String randomPageId = getRandomPageIdFromCollection(poiCollection);
        saveCollectionToDatabase(poiCollection);
        JsonNode randomPoi = fetchArticleById(randomPageId);
        return deliverCoreValues(randomPoi, randomPageId, lat, lon);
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

    public JsonNode deliverCoreValues(JsonNode json, String pageId, double latitude, double longitude) {
        PoiDeliveryDTO coreValues = new PoiDeliveryDTO(
                json.path("query").path("pages").path(pageId).path("title").asText(),
                pageId,
                json.path("query").path("pages").path(pageId).path("extract").asText().replace("\n", " "),
                latitude,
                longitude,
                json.path("query").path("pages").path(pageId).path("canonicalurl").asText(),
                json.path("query").path("pages").path(pageId).path("thumbnail").path("source").asText()
        );
        return objectMapper.valueToTree(coreValues);
    }


    public Poi createAndSavePoiToDatabase(PoiCreationDTO userGeneratedPoi) {
        Poi poi = new Poi(
                userGeneratedPoi.getTitle(),
                userGeneratedPoi.getBody(),
                userGeneratedPoi.getLatitude(),
                userGeneratedPoi.getLongitude()
        );

        String hasUrl = userGeneratedPoi.getUrl();
        String hasImage = userGeneratedPoi.getImageUrl();

        if (!hasUrl.isEmpty()) {
            poi.setUrl(hasUrl);
        }
        if (!hasImage.isEmpty()) {
            poi.setPoi_image(hasImage);
        }

        poiCrudRepository.save(poi);
    }

    public JsonNode userGeneratedPoi(Poi poi) {
        PoiDeliveryDTO values = new PoiDeliveryDTO(
                poi.getTitle(),
                "",
                poi.getBody(),
                poi.getLatitude(),
                poi.getLongitude(),
                poi.getUrl(),
                poi.getPoi_image()
        );

        return objectMapper.valueToTree(values);
    }


}
