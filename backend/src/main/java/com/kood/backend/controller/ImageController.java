package com.kood.backend.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.kood.backend.security.UserDetailsImpl;
import com.kood.backend.service.ImageProcessingService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;

@RestController
@RequestMapping("/api/image")
public class ImageController {

    private final ImageProcessingService imageProcessingService;

    public ImageController(ImageProcessingService imageProcessingService) {
        this.imageProcessingService = imageProcessingService;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadImage(@AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestPart("file") MultipartFile file) {
        String createdImageName = imageProcessingService.processAndSaveImage(file);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Created profile Image: " + createdImageName);
    }

    @PatchMapping("/update")
    public ResponseEntity<String> updateImage(@AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestPart("file") MultipartFile file) {
        String createdImageName = imageProcessingService.updateImage(userDetails.getId(), file);
        return ResponseEntity.status(HttpStatus.OK)
                .body("Created profile Image: " + createdImageName);
    }

    @DeleteMapping("/delete")
    public ResponseEntity<String> deleteImage(@AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam String imageName) {
        imageProcessingService.deleteImage(imageName);
        return ResponseEntity.status(HttpStatus.OK)
                .body("Image has been deleted");
    }
}
