package com.walkspring.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.walkspring.dtos.poi.PoiDeliveryDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;


@Service
public class WikipediaApiService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public WikipediaApiService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("https://de.wikipedia.org/w/api.php").build();
    }

//    public JsonNode getJsonFromApi(String query) {
//        return webClient.get()
//                .uri(uriBuilder -> uriBuilder.query(query).build())
//                .retrieve()
//                .bodyToMono(JsonNode.class)
//                .block();
//    }


    public List<String> collectNearbyArticleIDs(BigDecimal latitude, BigDecimal longitude, int radius) {
        String lat = latitude.toPlainString();
        String lon = longitude.toPlainString();
        List<String> pageIds = new ArrayList<>();

        while (pageIds.isEmpty()) {
            JsonNode nearbyArticles = webClient.get()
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

            JsonNode geosearchNode = nearbyArticles.path("query").path("geosearch");

            if (geosearchNode.isArray()) {
                geosearchNode.forEach(obj -> pageIds.add(obj.path("pageid").asText()));
            }
        }

        return pageIds;
    }

//    public JsonNode requestArticleById(String articleId) {
//        String fullQuery = "action=query&prop=extracts|coordinates|info&inprop=url&explaintext=true&exsentences=5&format=json&pageids=" + articleId;
//        return getJsonFromApi(fullQuery);
//    }

    public JsonNode hardcodedPoi() {
        PoiDeliveryDTO hardcodedPoi = new PoiDeliveryDTO(
                "Coders.Bay",
                "Die Coders.Bay Vienna ist ein wunderschöner Ort im Herzen des Gasometers. Sie ist bekannt für großartigen Kaffee, ein herrliches Panorama und gesundes Essen. Besondere Aufmerksamkeit erhielt die Coders.Bay im Feber 2025, als die Software-Gruppe 2.9 ihre hervorragend konzipierten und definitiv bug-befreiten Projekte präsentierte. Hugo++!",
                48.18487979280497,
                16.421012727226096,
                "https://www.codersbay.wien",
                "https://api.codersbay.wien/uploads/medium_workspaces_5_caa278c24d.jpg"
        );

        return objectMapper.valueToTree(hardcodedPoi);
    }

}
