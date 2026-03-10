package org.example.controller;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.io.*;
import java.nio.file.*;
import java.util.zip.*;

@RestController
public class FilePreviewController {

    // TEST MODE — sends entire file at once (no chunking)
    // To restore chunking, revert to StreamingResponseBody implementation

    @GetMapping("/api/files/preview")
    public ResponseEntity<Resource> previewFile(@RequestParam String location,
                                                @RequestParam String filename) {
        Path filePath = Paths.get(location, filename);

        if (!Files.exists(filePath)) {
            return ResponseEntity.notFound().build();
        }

        String extension  = getFileExtension(filename);
        String contentType = getContentType(extension);

        if ("dtz".equalsIgnoreCase(extension)) {
            return streamDtzFile(filePath);
        }

        // Entire file loaded and sent at once — no chunking
        Resource resource = new FileSystemResource(filePath);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .body(resource);
    }

    private ResponseEntity<Resource> streamDtzFile(Path filePath) {
        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(filePath.toFile()))) {
            ZipEntry entry = zis.getNextEntry();
            if (entry == null) return ResponseEntity.status(HttpStatus.NO_CONTENT).build();

            String innerFilename = entry.getName();
            String contentType   = getContentType(getFileExtension(innerFilename));

            // Read entire decompressed content into memory at once
            byte[] allBytes = zis.readAllBytes();
            Resource resource = new org.springframework.core.io.ByteArrayResource(allBytes);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + innerFilename + "\"")
                    .body(resource);

        } catch (ZipException e) {
            return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).build();
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    private String getContentType(String extension) {
        switch (extension.toLowerCase()) {
            case "pdf":  return "application/pdf";
            case "json": return "application/json";
            case "xml":  return "application/xml";
            case "dat":
            case "txt":
            case "log":
            case "csv":
            default:     return "text/plain";
        }
    }

    private String getFileExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        return lastDot > 0 ? filename.substring(lastDot + 1) : "";
    }
}