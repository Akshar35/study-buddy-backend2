package com.studybuddy.controller;

import com.studybuddy.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @PostMapping
    public ResponseEntity<Map<String, String>> chat(@RequestBody ChatRequest request) {
        try {
            // Check if context exists
            if (FileController.uploadedContext.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Please upload a PDF file first!");
                return ResponseEntity.status(400).body(error);
            }

            // Use stored context from uploaded file
            String response = chatService.getChatResponse(
                    request.getMessage(),
                    FileController.uploadedContext
            );

            Map<String, String> result = new HashMap<>();
            result.put("reply", response);

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Chat failed: " + e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }
}

class ChatRequest {
    private String message;

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}

