package com.dubey.securefileapi.service;

import com.dubey.securefileapi.dto.StoredFileDto;
import com.dubey.securefileapi.entity.StoredFile;
import com.dubey.securefileapi.exception.FileValidationException;
import com.dubey.securefileapi.exception.ResourceNotFoundException;
import com.dubey.securefileapi.repository.StoredFileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "png", "jpg", "jpeg");

    private final StoredFileRepository storedFileRepository;
    private final Path uploadPath;
    private final long maxSizeBytes;

    public FileStorageService(
            StoredFileRepository storedFileRepository,
            @Value("${file.upload-dir}") String uploadDir,
            @Value("${file.max-size-bytes}") long maxSizeBytes
    ) throws IOException {
        this.storedFileRepository = storedFileRepository;
        this.uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.maxSizeBytes = maxSizeBytes;
        Files.createDirectories(this.uploadPath);
    }

    public StoredFileDto upload(MultipartFile file, Authentication authentication) throws IOException {
        validateFile(file);

        String originalFilename = Path.of(file.getOriginalFilename()).getFileName().toString();
        String extension = getExtension(originalFilename);

        String storedFilename = UUID.randomUUID() + "." + extension;
        Path targetPath = uploadPath.resolve(storedFilename).normalize();

        if (!targetPath.startsWith(uploadPath)) {
            throw new FileValidationException("Ruta de archivo inválida");
        }

        Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

        StoredFile storedFile = new StoredFile();
        storedFile.setOriginalFilename(originalFilename);
        storedFile.setStoredFilename(storedFilename);
        storedFile.setContentType(file.getContentType() != null ? file.getContentType() : "application/octet-stream");
        storedFile.setSize(file.getSize());
        storedFile.setOwnerUsername(authentication.getName());
        storedFile.setUploadedAt(OffsetDateTime.now(ZoneOffset.UTC));

        StoredFile saved = storedFileRepository.save(storedFile);

        return toDto(saved);
    }

    public List<StoredFileDto> findMyFiles(Authentication authentication) {
        return storedFileRepository.findByOwnerUsername(authentication.getName())
                .stream()
                .map(this::toDto)
                .toList();
    }

    public Resource download(Long id, Authentication authentication) throws MalformedURLException {
        StoredFile file = storedFileRepository.findByIdAndOwnerUsername(id, authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Archivo no encontrado"));

        Path filePath = uploadPath.resolve(file.getStoredFilename()).normalize();

        if (!filePath.startsWith(uploadPath)) {
            throw new FileValidationException("Ruta de archivo inválida");
        }

        if (!Files.exists(filePath)) {
            throw new ResourceNotFoundException("El archivo físico no existe");
        }

        Resource resource = new UrlResource(filePath.toUri());

        if (!resource.exists() || !resource.isReadable()) {
            throw new ResourceNotFoundException("No se pudo leer el archivo");
        }

        return resource;
    }

    public void delete(Long id, Authentication authentication) throws IOException {
        StoredFile file = storedFileRepository.findByIdAndOwnerUsername(id, authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Archivo no encontrado"));

        Path filePath = uploadPath.resolve(file.getStoredFilename()).normalize();

        if (!filePath.startsWith(uploadPath)) {
            throw new FileValidationException("Ruta de archivo inválida");
        }

        Files.deleteIfExists(filePath);
        storedFileRepository.delete(file);
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new FileValidationException("El archivo está vacío");
        }

        if (file.getSize() > maxSizeBytes) {
            throw new FileValidationException("El archivo supera el tamaño máximo permitido");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isBlank()) {
            throw new FileValidationException("Nombre de archivo inválido");
        }

        String extension = getExtension(originalFilename);
        if (!ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new FileValidationException("Tipo de archivo no permitido");
        }
    }

    private String getExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        if (lastDot == -1 || lastDot == filename.length() - 1) {
            throw new FileValidationException("El archivo no tiene una extensión válida");
        }
        return filename.substring(lastDot + 1);
    }

    private StoredFileDto toDto(StoredFile file) {
        return new StoredFileDto(
                file.getId(),
                file.getOriginalFilename(),
                file.getContentType(),
                file.getSize(),
                file.getOwnerUsername(),
                file.getUploadedAt()
        );
    }
}