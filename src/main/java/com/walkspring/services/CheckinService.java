package com.walkspring.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.walkspring.dtos.checkin.CheckinRequestDTO;
import com.walkspring.dtos.checkin.CheckinResponseDTO;
import com.walkspring.entities.Poi;
import com.walkspring.entities.Checkin;
import com.walkspring.entities.User;
import com.walkspring.enums.CheckinStatus;
import com.walkspring.repositories.CheckinCrudRepository;
import com.walkspring.repositories.PoiCrudRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service

public class CheckinService {

    private final PoiCrudRepository poiCrudRepository;
    private final CheckinCrudRepository checkinCrudRepository;
    private final AuthenticatedUserService authenticatedUserService;
    private final ObjectMapper jacksonObjectMapper;

    public CheckinService(PoiCrudRepository poiCrudRepository,
                          CheckinCrudRepository checkinCrudRepository,
                          AuthenticatedUserService authenticatedUserService, ObjectMapper jacksonObjectMapper) {
        this.poiCrudRepository = poiCrudRepository;
        this.checkinCrudRepository = checkinCrudRepository;
        this.authenticatedUserService = authenticatedUserService;
        this.jacksonObjectMapper = jacksonObjectMapper;
    }

    @Transactional
    public CheckinResponseDTO checkinToPoi(CheckinRequestDTO checkinRequest) {
        Poi poi = fromDTO(checkinRequest).getPoi();

//       Alt:
//        Poi poi = poiCrudRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Poi not found"));

        User user = authenticatedUserService.getAuthenticatedUser();

        if (!checkinCrudRepository.existsByUserAndPoi(user, poi)) {
            Checkin checkin = new Checkin();
            checkin.setUser(user);
            checkin.setPoi(poi);
            checkinCrudRepository.save(checkin);
            return toDTO(checkin);
        } else throw new RuntimeException("Checkin for this poi is already in use.");
    }

    public CheckinResponseDTO toDTO(Checkin checkin) {
        CheckinResponseDTO dto = new CheckinResponseDTO(
                checkin.getPoi(),
                checkin.getUser(),
                checkin.getNote(),
                checkin.getVisitedAt(),
                checkin.getVisibility()
        );
        return dto;
    }

    public Checkin fromDTO(CheckinRequestDTO dto) {
        Poi poi = poiCrudRepository.findByLatitudeAndLongitude(dto.getLatitude(), dto.getLongitude())
                .orElseThrow(() -> new RuntimeException("Poi not found"));
        Checkin checkin = new Checkin(
                poi,
                dto.getNote(),
                CheckinStatus.UNDISCLOSED
        );

        if (dto.isVisible()) {
            checkin.setVisibility(CheckinStatus.DISCLOSED);
        }
        return checkin;
    }

    public JsonNode checkinToPoiRequest(CheckinRequestDTO checkinRequest) {
//        CheckinRequestDTO checkinRequest = new CheckinRequestDTO(
//                checkin.getLatitude(),
//                checkin.getLongitude(),
//                checkin.getNote()
//                CheckinStatus.UNDISCLOSED
//        );
//
//        if (checkin.getVisibility()) {
//            checkinRequest.setVisibility(CheckinStatus.DISCLOSED);
//        }

        CheckinResponseDTO response = checkinToPoi(checkinRequest);

        return jacksonObjectMapper.valueToTree(response);
    }

}

