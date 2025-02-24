package com.walkspring.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.walkspring.dtos.checkin.CheckinRequestDTO;
import com.walkspring.dtos.checkin.CheckinResponseDTO;
import com.walkspring.entities.Poi;
import com.walkspring.entities.Checkin;
import com.walkspring.entities.User;
import com.walkspring.repositories.CheckinCrudRepository;
import com.walkspring.repositories.PoiCrudRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;


@Service

public class CheckinService {

    private final PoiCrudRepository poiCrudRepository;
    private final CheckinCrudRepository checkinCrudRepository;
    private final AuthenticatedUserService authenticatedUserService;
    private final ObjectMapper jacksonObjectMapper;
    private final UserService userService;
    private final PoiService poiService;

    public CheckinService(PoiCrudRepository poiCrudRepository,
                          CheckinCrudRepository checkinCrudRepository,
                          AuthenticatedUserService authenticatedUserService, ObjectMapper jacksonObjectMapper, UserService userService, PoiService poiService) {
        this.poiCrudRepository = poiCrudRepository;
        this.checkinCrudRepository = checkinCrudRepository;
        this.authenticatedUserService = authenticatedUserService;
        this.jacksonObjectMapper = jacksonObjectMapper;
        this.userService = userService;
        this.poiService = poiService;
    }

    @Transactional
    public CheckinResponseDTO checkinToPoi(CheckinRequestDTO checkinRequest) {
        Poi poi = checkinFromDTO(checkinRequest).getPoi();
        String note = checkinRequest.getNote();
        boolean visible = checkinRequest.isVisible();

//       Alt:
//        Poi poi = poiCrudRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Poi not found"));

        User user = authenticatedUserService.getAuthenticatedUser();

        if (user == null) {
            throw new RuntimeException("User not logged in");
        }

        if (!checkinCrudRepository.existsByUserAndPoi(user, poi)) {
            Checkin checkin = new Checkin();
            checkin.setUser(user);
            checkin.setPoi(poi);
            checkin.setNote(note);
            checkin.setVisible(visible);
            checkinCrudRepository.save(checkin);
            return checkinToDTO(checkin);
        } else throw new RuntimeException("Checkin for this POI is already in use.");
    }

    public CheckinResponseDTO checkinToDTO(Checkin checkin) {
        CheckinResponseDTO dto = new CheckinResponseDTO(
                poiService.poiToDelivery(checkin.getPoi()),
                // Hier wird statt des kompletten Users (mit ID, Token etc.) nur ein minimales DTO zurückgegeben:
                userService.userToDTO(checkin.getUser()),
                checkin.getNote(),
                checkin.getVisitedAt(),
                checkin.isVisible()
        );
        return dto;
    }

    public Checkin checkinFromDTO(CheckinRequestDTO dto) {
        Poi poi = poiCrudRepository.findByLatitudeAndLongitude(dto.getLatitude(), dto.getLongitude())
                .orElseThrow(() -> new RuntimeException("Poi not found"));
        Checkin checkin = new Checkin(
                poi,
                dto.getNote(),
                dto.isVisible()
        );
        return checkin;
    }

    public JsonNode checkinToPoiRequest(CheckinRequestDTO checkinRequest) {
        CheckinResponseDTO response = checkinToPoi(checkinRequest);
        return jacksonObjectMapper.valueToTree(response);
    }

    public JsonNode findCheckinsOfUser() {
        User user = authenticatedUserService.getAuthenticatedUser();
        if (user == null) {
            throw new RuntimeException("User not logged in");
        }
        List<Checkin> foundCheckins = checkinCrudRepository.findByUser(user);
        List<CheckinResponseDTO> userCheckins = new ArrayList<>();

        if (!foundCheckins.isEmpty()) {
            foundCheckins.forEach(obj -> userCheckins.add(checkinToDTO(obj)));
        }
        return jacksonObjectMapper.valueToTree(userCheckins);
    }

    public JsonNode findCheckinsOfPoi(double latitude, double longitude) {
        Poi poi = poiCrudRepository.findByLatitudeAndLongitude(latitude, longitude)
                .orElseThrow(() -> new RuntimeException("Poi by coordinates not found"));

        List<Checkin> foundCheckins = checkinCrudRepository.findByPoi(poi);
        List<CheckinResponseDTO> poiCheckins = new ArrayList<>();

        for (Checkin checkin : foundCheckins) {
            if (checkin.isVisible()) {
                poiCheckins.add(checkinToDTO(checkin));
            }
        }

        return jacksonObjectMapper.valueToTree(poiCheckins);
    }

}

