package com.walkspring.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.walkspring.dtos.checkin.CheckinPoiDTO;
import com.walkspring.dtos.checkin.CheckinRequestDTO;
import com.walkspring.dtos.checkin.CheckinResponseDTO;
import com.walkspring.entities.Poi;
import com.walkspring.entities.Checkin;
import com.walkspring.entities.User;
import com.walkspring.repositories.CheckinCrudRepository;
import com.walkspring.repositories.PoiCrudRepository;
import com.walkspring.repositories.UserCrudRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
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
    private final UserCrudRepository userCrudRepository;

    public CheckinService(PoiCrudRepository poiCrudRepository,
                          CheckinCrudRepository checkinCrudRepository,
                          AuthenticatedUserService authenticatedUserService, ObjectMapper jacksonObjectMapper, UserService userService, PoiService poiService, UserCrudRepository userCrudRepository) {
        this.poiCrudRepository = poiCrudRepository;
        this.checkinCrudRepository = checkinCrudRepository;
        this.authenticatedUserService = authenticatedUserService;
        this.jacksonObjectMapper = jacksonObjectMapper;
        this.userService = userService;
        this.poiService = poiService;
        this.userCrudRepository = userCrudRepository;
    }

    public CheckinResponseDTO checkinToPoi(Authentication authentication, CheckinRequestDTO checkinRequest) {
        Poi poi = checkinFromDTO(checkinRequest).getPoi();
        String note = checkinRequest.getNote();
        boolean visible = checkinRequest.isVisible();

        User user = authenticatedUserService.getAuthenticatedUser(authentication);

        if (user == null) {
            throw new RuntimeException("User not logged in");
        }

        if (!checkinCrudRepository.existsByPoiAndUser(poi, user)) {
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

        CheckinPoiDTO checkinPoiDTO = checkinPoiToPoiDTO(checkin.getPoi());

        CheckinResponseDTO dto = new CheckinResponseDTO(
                checkinPoiDTO,
                checkin.getUser().getUserId(),
                checkin.getCheckinImage() != null ? checkin.getCheckinImage().getImageId() : 0,
                checkin.getNote() != null ? checkin.getNote() : "",
                checkin.getVisitedAt(),
                checkin.isVisible()
        );

        return dto;
    }

    public CheckinPoiDTO checkinPoiToPoiDTO(Poi poi) {
        return new CheckinPoiDTO(poi.getPoiId(), poi.getTitle(), poi.getBody(), poi.getPoiImageUrl());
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

    public JsonNode checkinToPoiRequest(Authentication authentication, CheckinRequestDTO checkinRequest) {
        CheckinResponseDTO response = checkinToPoi(authentication, checkinRequest);
        return jacksonObjectMapper.valueToTree(response);
    }

    public List<CheckinResponseDTO> findCheckinsOfUser(Authentication authentication) {
        User user = authenticatedUserService.getAuthenticatedUser(authentication);
        if (user == null) {
            throw new RuntimeException("User not logged in");
        }
        List<Checkin> foundCheckins = checkinCrudRepository.findByUser(user);
        List<CheckinResponseDTO> userCheckins = new ArrayList<>();

        foundCheckins.forEach(checkin -> userCheckins.add(checkinToDTO(checkin)));

        return userCheckins;
    }

    public void deleteCheckins(Authentication authentication, Double latitude, Double longitude) {
        User user = authenticatedUserService.getAuthenticatedUser(authentication);

        if (user == null && latitude!= null && longitude != null) {
            Poi poi = poiCrudRepository.findByLatitudeAndLongitude(latitude, longitude)
                    .orElseThrow(() -> new RuntimeException("Poi not found"));
            checkinCrudRepository.deleteAllByPoi(poi);
        }

        if (latitude != null && longitude != null) {
            Poi poi = poiCrudRepository.findByLatitudeAndLongitude(latitude, longitude)
                    .orElseThrow(() -> new RuntimeException("POI not found"));

            checkinCrudRepository.deleteByPoiAndUser(poi, user);
        } else {
            checkinCrudRepository.deleteAllByUser(user);
        }
    }

    public List<CheckinResponseDTO> findCheckinsOfPoi(int poiId) {
        Poi poi = poiCrudRepository.findById(poiId)
                .orElseThrow(() -> new RuntimeException("Poi with ID " + poiId + " not found"));

        List<Checkin> foundCheckins = checkinCrudRepository.findByPoi(poi);
        List<CheckinResponseDTO> poiCheckins = new ArrayList<>();

        for (Checkin checkin : foundCheckins) {
            if (checkin.isVisible()) {
                poiCheckins.add(checkinToDTO(checkin));
            }
        }

        return poiCheckins;
    }

    public JsonNode ALTfindCheckinsOfPoi(double latitude, double longitude) {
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

// ALT:
//    public JsonNode deleteCheckinsOfPoi(double lat, double lon) {
//        Poi poiOfCheckin = poiCrudRepository.findByLatitudeAndLongitude(lat, lon);
//        checkinCrudRepository.deleteByPoi(poiOfCheckin);
//    }

}

