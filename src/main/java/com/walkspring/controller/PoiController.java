package com.walkspring.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.walkspring.services.WikipediaApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/api")
public class PoiController {

    @Autowired
    private WikipediaApiService wikipediaApiService;
    private ObjectMapper objectMapper = new ObjectMapper();

    @GetMapping("/codersbay")
    public ResponseEntity<JsonNode> getCodersbay() {
        try {
            JsonNode hardJason = wikipediaApiService.hardcodedPoi();
            return ResponseEntity.ok(hardJason);
        } catch (Exception e) {
            ObjectNode errorJson = new ObjectMapper().createObjectNode();
            errorJson.put("error", "Fehler: " + e.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorJson);
        }
    }

}
