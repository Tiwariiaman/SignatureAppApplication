package com.amati.SignatureAppApplication.service;

import com.amati.SignatureAppApplication.dto.DocumentResponse;
import com.amati.SignatureAppApplication.model.Document;
import com.amati.SignatureAppApplication.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DocumentService {

    private final DocumentRepository documentRepo;

    private final String UPLOAD_DIR = "uploads/";

    public String uploadFile(MultipartFile file, String userEmail) throws IOException {

        // Create unique filename
        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path filePath = Paths.get(UPLOAD_DIR + fileName);

        // Save file
        Files.createDirectories(filePath.getParent());
        Files.write(filePath, file.getBytes());

        // Save metadata
        Document doc = new Document();
        doc.setFileName(fileName);
        doc.setFilePath(filePath.toString());
        doc.setUploadedBy(userEmail);
        doc.setUploadedAt(LocalDateTime.now());

        documentRepo.save(doc);

        return "File uploaded successfully!";
    }


    public List<DocumentResponse> getAllDocuments() {
        List<Document> docs = documentRepo.findAll();

        return docs.stream()
                .map(doc -> new DocumentResponse(
                        doc.getId(),
                        doc.getFileName(),
                        doc.getUploadedBy(),
                        doc.getUploadedAt()
                ))
                .toList();
    }

    public UrlResource downloadFile(Long id) throws MalformedURLException {
        Document doc = documentRepo.findById(Math.toIntExact(id))
                .orElseThrow(() -> new RuntimeException("Document not found"));

        Path path = Paths.get(doc.getFilePath());
        return new UrlResource(path.toUri());
    }
}