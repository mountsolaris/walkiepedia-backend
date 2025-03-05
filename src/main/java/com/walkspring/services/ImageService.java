package com.walkspring.services;

import com.walkspring.entities.*;
import com.walkspring.repositories.CheckinCrudRepository;
import com.walkspring.repositories.ImageCrudRepository;
import com.walkspring.repositories.PoiCrudRepository;
import com.walkspring.repositories.UserCrudRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
@RequiredArgsConstructor
public class ImageService {

    private final ImageCrudRepository imageCrudRepository;
    private final UserService userService;
    private final AuthenticatedUserService authenticatedUserService;
    private final PoiCrudRepository poiCrudRepository;
    private final UserCrudRepository userCrudRepository;
    private final CheckinCrudRepository checkinCrudRepository;



    @Value("${file.upload-dir}")
    private String uploadDir;


    public String saveImage(MultipartFile file, int poiId) throws IOException {
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String fileName = file.getOriginalFilename();
        Path filePath = uploadPath.resolve(poiId + "_" + fileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return filePath.toString();
    }

    public void saveImageEntity(String filepath,int poiId, Authentication authentication){
        Image image = new Image();
        image.setPath(filepath);

        User user = authenticatedUserService.getAuthenticatedUser(authentication);
        Poi poi = poiCrudRepository.findById(poiId).orElseThrow(() -> new RuntimeException("Poi with id " + poiId + " not found"));

        Checkin checkin = checkinCrudRepository.findById(new Checkin_PK(poi, user)).orElseThrow(() -> new RuntimeException("Checkin with id " + poiId + " not found"));

        image.setCheckin(checkin);

        imageCrudRepository.save(image);
    }

    // IMAGE FÜR POI SPEICHERN

    public void savePoiImage(String filepath, int poiId) {
        Poi poi = poiCrudRepository.findById(poiId)
                .orElseThrow(() -> new RuntimeException("Poi with id " + poiId + " not found"));

        Image image = new Image();
        image.setPath(filepath);
        image.setPoi(poi);
        imageCrudRepository.save(image);
    }

    // IMAGE FÜR USER SPEICHERN

    public void saveUserImage(String filepath, Authentication authentication) {
        User user = authenticatedUserService.getAuthenticatedUser(authentication);
        Image image = new Image();
        image.setPath(filepath);
        image.setUser(user);
    }

}
