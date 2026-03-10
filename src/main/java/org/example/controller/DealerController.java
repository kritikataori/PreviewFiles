package org.example.controller;

import org.example.model.FileMetadata;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/dealers")
public class DealerController {

    @Value("${mock.data.root}")
    private String mockRoot;

    private static final Set<String> KNOWN_DEALERS = Set.of("D10042", "D10043", "D10044", "D10045");

    @GetMapping("/search")
    public ResponseEntity<?> search(@RequestParam String dealerId) {
        String id = dealerId.trim().toUpperCase();

        if (!KNOWN_DEALERS.contains(id)) {
            return ResponseEntity.status(404).body(Map.of("error", "Dealer not found: " + id));
        }

        Path dealerDir = Paths.get(mockRoot, id);

        if (!Files.exists(dealerDir)) {
            return ResponseEntity.status(404).body(Map.of("error", "No files found for dealer: " + id));
        }

        try {
            List<FileMetadata> files = Files.list(dealerDir)
                    .filter(Files::isRegularFile)
                    .map(path -> {
                        String filename = path.getFileName().toString();
                        long size = 0;
                        try { size = Files.size(path); } catch (IOException ignored) {}
                        return new FileMetadata(
                                filename,
                                dealerDir.toString(),
                                size,
                                getExtension(filename),
                                getLastModified(path)
                        );
                    })
                    .sorted(Comparator.comparing(FileMetadata::getFilename))
                    .collect(Collectors.toList());

            return ResponseEntity.ok(Map.of(
                    "dealerId", id,
                    "fileCount", files.size(),
                    "files", files
            ));

        } catch (IOException e) {
            return ResponseEntity.status(500).body(Map.of("error", "Failed to list files"));
        }
    }

    private String getExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        return dot > 0 ? filename.substring(dot + 1).toLowerCase() : "unknown";
    }

    private String getLastModified(Path path) {
        try {
            return Files.getLastModifiedTime(path).toInstant().toString().substring(0, 10);
        } catch (IOException e) {
            return "unknown";
        }
    }
}
