package org.example.controller;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.*;
import java.nio.file.*;
import java.util.zip.*;

@RestController
public class FilePreviewController {

    private static final int BUFFER_SIZE = 64 * 1024; // 64KB chunks

    @GetMapping("/api/files/preview")
    public ResponseEntity<StreamingResponseBody> previewFile(@RequestParam String location,
                                                             @RequestParam String filename) {
        Path filePath = Paths.get(location, filename);

        if (!Files.exists(filePath)) {
            return ResponseEntity.notFound().build();
        }

        String extension = getFileExtension(filename);
        String contentType = getContentType(extension);

        if ("dtz".equalsIgnoreCase(extension)) {
            return streamDtzFile(filePath);
        }

        StreamingResponseBody stream = outputStream -> {
            try (InputStream inputStream = Files.newInputStream(filePath)) {
                byte[] buffer = new byte[BUFFER_SIZE];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                    outputStream.flush();
                }
            }
        };

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .body(stream);
    }

    private ResponseEntity<StreamingResponseBody> streamDtzFile(Path filePath) {
        // Check the zip has at least one entry before committing to the response
        try (ZipInputStream probe = new ZipInputStream(new FileInputStream(filePath.toFile()))) {
            ZipEntry entry = probe.getNextEntry();
            if (entry == null) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
            }
            String innerFilename = entry.getName();
            String contentType   = getContentType(getFileExtension(innerFilename));

            StreamingResponseBody stream = outputStream -> {
                try (ZipInputStream zis = new ZipInputStream(new FileInputStream(filePath.toFile()))) {
                    zis.getNextEntry(); // advance to first entry
                    byte[] buffer = new byte[BUFFER_SIZE];
                    int bytesRead;
                    while ((bytesRead = zis.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, bytesRead);
                        outputStream.flush();
                    }
                }
            };

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + innerFilename + "\"")
                    .body(stream);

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