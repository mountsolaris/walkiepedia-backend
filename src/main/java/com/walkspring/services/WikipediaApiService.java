package com.walkspring.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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

    public JsonNode getJsonFromApi(String query) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder.query(query).build())
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();
    }


    public List<String> collectNearbyArticleIDs(BigDecimal latitude, BigDecimal longitude) {
        String lat = latitude.toPlainString();
        String lon = longitude.toPlainString();
        int radius = 50;
        int maxRadius = 200;
        List<String> pageIds = new ArrayList<>();

        while (pageIds.isEmpty() && radius < maxRadius) {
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
            radius += 10;
        }

        return pageIds;
    }

    public JsonNode requestArticleById(String articleId) {
        String fullQuery = "action=query&prop=extracts|coordinates|info&inprop=url&explaintext=true&exsentences=5&format=json&pageids=" + articleId;
        return getJsonFromApi(fullQuery);
    }

}
