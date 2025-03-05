package com.walkspring.controller;


import com.walkspring.repositories.CheckinCrudRepository;
import com.walkspring.repositories.ImageCrudRepository;
import com.walkspring.repositories.PoiCrudRepository;
import com.walkspring.services.AuthenticatedUserService;
import com.walkspring.services.ImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/api/uploads")
@RequiredArgsConstructor
public class ImageController {

    private final ImageCrudRepository imageCrudRepository;
    private final AuthenticatedUserService authenticatedUserService;
    private final PoiCrudRepository poiCrudRepository;
    private final CheckinCrudRepository checkinCrudRepository;
    private final ImageService imageService;

    @Value("${file.upload-dir}")
    private String uploadDir;

    @GetMapping("/uploads/test")
    public ResponseEntity<String> testEndpoint() {
        return ResponseEntity.ok("Controller funktioniert!");
    }

    @GetMapping("/test-upload")
    public ResponseEntity<String> testAlternativeEndpoint() {
        return ResponseEntity.ok("Alternative Mapping funktioniert!");
    }


    @PostMapping("/images/{poiId}")
    public ResponseEntity<String> uploadImage(@RequestParam("file") MultipartFile file, @PathVariable int poiId, Authentication authentication) {
        String contentType = file.getContentType();
        System.out.println("contentType: " + contentType);
        if (!contentType.equals("image/jpeg") && !contentType.equals("image/png")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Only JPEG or PNG images are allowed");
        }
        try {
            // Save the file to the directory
            String filePath = imageService.saveImage(file, poiId);
            imageService.saveImageEntity(filePath,poiId, authentication);
            return ResponseEntity.ok("Image uploaded successfully: " + filePath);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error uploading image");
        }




    }


    @GetMapping("/images/{filename}")
    public ResponseEntity<Resource> getImage(@PathVariable String filename) {
        try {
            Path filePath = Paths.get(uploadDir).resolve(filename);
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.IMAGE_JPEG)
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (MalformedURLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}