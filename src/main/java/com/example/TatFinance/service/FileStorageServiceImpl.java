package com.example.TatFinance.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    private final String uploadDir = "uploads/";

    public String save(MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return null;
            }

            String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();

            Path path = Paths.get(uploadDir + fileName);
            Files.createDirectories(path.getParent());

            Files.write(path, file.getBytes());

            return "/uploads/" + fileName;

        } catch (IOException e) {
            throw new RuntimeException("Ошибка загрузки файла", e);
        }

    }
}
