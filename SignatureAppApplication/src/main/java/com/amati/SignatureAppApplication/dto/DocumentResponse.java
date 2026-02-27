package com.amati.SignatureAppApplication.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class DocumentResponse {
    private Long id;
    private String fileName;
    private String uploadedBy;
    private LocalDateTime uploadedAt;
}
