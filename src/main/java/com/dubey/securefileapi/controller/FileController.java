package com.dubey.securefileapi.controller;

import com.dubey.securefileapi.dto.StoredFileDto;
import com.dubey.securefileapi.entity.StoredFile;
import com.dubey.securefileapi.repository.StoredFileRepository;
import com.dubey.securefileapi.service.FileStorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/secure/files")
public class FileController {

    private final FileStorageService fileStorageService;
    private final StoredFileRepository storedFileRepository;

    public FileController(FileStorageService fileStorageService, StoredFileRepository storedFileRepository) {
        this.fileStorageService = fileStorageService;
        this.storedFileRepository = storedFileRepository;
    }

    @PostMapping("/upload")
    public StoredFileDto upload(
            @RequestParam("file") MultipartFile file,
            Authentication authentication
    ) throws IOException {
        return fileStorageService.upload(file, authentication);
    }

    @GetMapping
    public List<StoredFileDto> myFiles(Authentication authentication) {
        return fileStorageService.findMyFiles(authentication);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(
            @PathVariable Long id,
            Authentication authentication
    ) throws IOException {
        Resource resource = fileStorageService.download(id, authentication);

        StoredFile storedFile = storedFileRepository.findByIdAndOwnerUsername(id, authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Archivo no encontrado"));

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(storedFile.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + storedFile.getOriginalFilename() + "\"")
                .body(resource);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            Authentication authentication
    ) throws IOException {
        fileStorageService.delete(id, authentication);
        return ResponseEntity.noContent().build();
    }
}