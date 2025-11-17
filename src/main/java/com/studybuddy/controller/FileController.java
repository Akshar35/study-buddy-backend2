package com.studybuddy.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
public class FileController {

    // Store uploaded context in memory
    public static String uploadedContext = "";

    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> uploadFile(
            @RequestParam("file") MultipartFile file) {

        PDDocument document = null;
        try {
            // Save to temp file
            File tempFile = File.createTempFile("upload-", ".pdf");
            file.transferTo(tempFile);

            // Load PDF
            document = PDDocument.load(tempFile);

            // Extract text
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);

            // Store context for future chat requests
            uploadedContext = text;

            // Clean up
            tempFile.delete();

            // Return response
            Map<String, String> response = new HashMap<>();
            response.put("message", "File uploaded successfully! You can now ask questions.");
            response.put("fileName", file.getOriginalFilename());
            response.put("textLength", String.valueOf(text.length()));

            if (text.length() > 0) {
                response.put("preview", text.substring(0, Math.min(200, text.length())));
            } else {
                response.put("preview", "No text extracted (might be image-based PDF)");
            }

            return ResponseEntity.ok(response);

        } catch (IOException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to process PDF: " + e.getMessage());
            return ResponseEntity.status(500).body(error);

        } finally {
            if (document != null) {
                try {
                    document.close();
                } catch (IOException e) {
                    // Ignore
                }
            }
        }
    }

    @GetMapping("/test")
    public String test() {
        return "API is working! 🚀";
    }

    @GetMapping("/context")
    public ResponseEntity<Map<String, String>> getContext() {
        Map<String, String> response = new HashMap<>();
        response.put("hasContext", uploadedContext.isEmpty() ? "false" : "true");
        response.put("contextLength", String.valueOf(uploadedContext.length()));
        return ResponseEntity.ok(response);
    }
}