package com.kood.backend.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.kood.backend.security.UserDetailsImpl;
import com.kood.backend.service.ImageProcessingService;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;

@RestController
@RequestMapping("/api/image")
public class ImageController {

    private final ImageProcessingService imageProcessingService;

    public ImageController(ImageProcessingService imageProcessingService) {
        this.imageProcessingService = imageProcessingService;
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> uploadImage(@AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestPart("profilePicture") MultipartFile file) {
        String createdImageName = imageProcessingService.processAndSaveImage(file);
        Map<String, String> response = new HashMap<>();
        response.put("imageName", createdImageName);
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }

    @PutMapping("/update")
    public ResponseEntity<Map<String, String>> updateImage(@AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestPart("profilePicture") MultipartFile file) {
        String createdImageName = imageProcessingService.updateImage(userDetails.getId(), file);
        Map<String, String> response = new HashMap<>();
        response.put("imageName", createdImageName);
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }

    @DeleteMapping("/delete")
    public ResponseEntity<Map<String, String>> deleteImage(@AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam String imageName) {
        imageProcessingService.deleteImage(imageName);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Image has been deleted");
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }
}
