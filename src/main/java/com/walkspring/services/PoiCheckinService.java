package com.walkspring.services;

import com.walkspring.entities.Poi;
import com.walkspring.entities.User;
import com.walkspring.repositories.CheckinCrudRepository;
import com.walkspring.repositories.PoiCrudRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor

public class PoiCheckinService {

    private final PoiCrudRepository poiCrudRepository;
    private final CheckinCrudRepository checkinCrudRepository;
    private final AuthenticatedUserService authenticatedUserService;

    public PoiCheckinService(PoiCrudRepository poiCrudRepository, CheckinCrudRepository checkinCrudRepository, AuthenticatedUserService authenticatedUserService) {
        this.poiCrudRepository = poiCrudRepository;
        this.checkinCrudRepository = checkinCrudRepository;
        this.authenticatedUserService = authenticatedUserService;
    }

    public Poi checkinToPoi(int id) {
        Poi poi = poiCrudRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Poi not found"));

        User user = authenticatedUserService.getAuthenticatedUser();

        /*
             if (!upeRepository.existsByUserAndPoi(user, poi)) {
            UPE upe = new UPE();
            upe.setUser(user);
            upe.setPoi(poi);
            upe.setTimestamp(LocalDateTime.now());
            upeRepository.save(upe);
        }

        return poi;
         */


        }


    }

}
