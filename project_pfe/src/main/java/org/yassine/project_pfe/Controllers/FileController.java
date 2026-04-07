package org.yassine.project_pfe.Controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.yassine.project_pfe.Services.FileStorageService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileStorageService fileStorageService;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            // Use relative path from project root
            String uploadDir = "../front_pfe/public/assets/properties";
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null ? 
                originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
            String newFilename = System.currentTimeMillis() + "_" + (int)(Math.random() * 1000) + extension;

            Path targetLocation = uploadPath.resolve(newFilename);
            Files.copy(file.getInputStream(), targetLocation, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            // Return full backend URL for the image
            String imageUrl = "http://localhost:8081/assets/properties/" + newFilename;

            return ResponseEntity.ok().body(Map.of(
                "filename", newFilename,
                "url", imageUrl,
                "path", "assets/properties/" + newFilename
            ));
        } catch (IOException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Could not store file: " + e.getMessage()));
        }
    }

    @PostMapping("/upload-multiple")
    public ResponseEntity<?> uploadMultipleFiles(@RequestParam("files") MultipartFile[] files) {
        List<Map<String, String>> results = new ArrayList<>();
        
        for (MultipartFile file : files) {
            try {
                // Use relative path from project root
                String uploadDir = "../front_pfe/public/assets/properties";
                Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
                
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                String originalFilename = file.getOriginalFilename();
                String extension = originalFilename != null ? 
                    originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
                String newFilename = System.currentTimeMillis() + "_" + (int)(Math.random() * 1000) + extension;

                Path targetLocation = uploadPath.resolve(newFilename);
                Files.copy(file.getInputStream(), targetLocation, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

                // Return full backend URL for the image
                String imageUrl = "http://localhost:8081/assets/properties/" + newFilename;

                results.add(Map.of(
                    "filename", newFilename,
                    "url", imageUrl,
                    "path", "assets/properties/" + newFilename
                ));
            } catch (IOException e) {
                results.add(Map.of("error", "Failed to upload: " + file.getOriginalFilename()));
            }
        }
        
        return ResponseEntity.ok().body(results);
    }
}
