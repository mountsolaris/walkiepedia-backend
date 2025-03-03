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
import com.walkspring.repositories.UserCrudRepository;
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
        CheckinResponseDTO dto = new CheckinResponseDTO(
                checkin.getPoi().getTitle(),
                checkin.getUser().getUsername(),
                checkin.getCheckinImage() != null ? checkin.getCheckinImage().getImageId() : 0,
                checkin.getNote() != null ? checkin.getNote() : "",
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

    public void deleteCheckins(String username, Double latitude, Double longitude) {
        User user;
        if (username == null) {
            user = authenticatedUserService.getAuthenticatedUser();
        } else {
            user = userCrudRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
        }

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

// ALT:
//    public JsonNode deleteCheckinsOfPoi(double lat, double lon) {
//        Poi poiOfCheckin = poiCrudRepository.findByLatitudeAndLongitude(lat, lon);
//        checkinCrudRepository.deleteByPoi(poiOfCheckin);
//    }

}

