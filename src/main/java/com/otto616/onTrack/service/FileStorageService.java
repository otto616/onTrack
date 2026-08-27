package com.otto616.onTrack.service;

import com.otto616.onTrack.models.ChecklistDocument;
import com.otto616.onTrack.models.DocumentVersion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
public class FileStorageService {

    private static final Logger log = LoggerFactory.getLogger(FileStorageService.class);
    private static final String UPLOAD_DIR = "uploads/";

    public String store(MultipartFile file, String prefix) throws IOException {
        Files.createDirectories(Paths.get(UPLOAD_DIR));
        String uniquePrefix = System.currentTimeMillis() + "_";
        String storedFileName = prefix + "_" + uniquePrefix + file.getOriginalFilename();
        Path path = Paths.get(UPLOAD_DIR + storedFileName);
        Files.write(path, file.getBytes());
        return storedFileName;
    }

    public void deleteIfPresent(String fileName) {
        if (fileName == null || fileName.isBlank()) return;
        try {
            Files.deleteIfExists(Paths.get(UPLOAD_DIR + fileName));
        } catch (IOException e) {
            log.warn("No s'ha pogut esborrar el fitxer '{}' de la carpeta uploads/", fileName, e);
        }
    }

    public void deleteVersions(List<DocumentVersion> versions) {
        if (versions == null) return;
        for (DocumentVersion v : versions) {
            deleteIfPresent(v.getFileName());
        }
    }

    public void deleteChecklistDocuments(List<ChecklistDocument> docs) {
        if (docs == null) return;
        for (ChecklistDocument doc : docs) {
            deleteVersions(doc.getVersions());
        }
    }
}
