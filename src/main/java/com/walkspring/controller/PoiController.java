package com.walkspring.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.walkspring.services.PoiApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/api")
public class PoiController {

    @Autowired
    private PoiApiService poiApiService;
    private ObjectMapper objectMapper = new ObjectMapper();

    @GetMapping("/codersbay")
    public ResponseEntity<JsonNode> getCodersbay() {
        try {
            JsonNode hardJason = poiApiService.hardcodedPoi();
            return ResponseEntity.ok(hardJason);
        } catch (Exception e) {
            ObjectNode errorJson = new ObjectMapper().createObjectNode();
            errorJson.put("error", "Fehler: " + e.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorJson);
        }
    }

    @GetMapping("/random")
    public ResponseEntity<JsonNode> getRandom(@RequestParam double lat, @RequestParam double lon) {
        try {
            JsonNode randomJson = poiApiService.getRandomPoiByCoordinates(lat, lon);
            return ResponseEntity.ok(randomJson);
        } catch (Exception e) {
            ObjectNode errorJson = new ObjectMapper().createObjectNode();
            errorJson.put("error", "Fehler: " + e.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorJson);
        }
    }

}
