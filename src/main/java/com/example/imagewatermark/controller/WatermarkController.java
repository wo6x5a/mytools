package com.example.imagewatermark.controller;

import com.example.imagewatermark.dto.WatermarkRequest;
import com.example.imagewatermark.service.WatermarkService;
import com.example.imagewatermark.util.FileValidationUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/tools/watermark")
public class WatermarkController {
    
    @Autowired
    private WatermarkService watermarkService;
    
    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("watermarkRequest", new WatermarkRequest());
        return "tools/watermark";
    }
    
    @PostMapping("/api/watermark/upload")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> uploadImage(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Validate file using utility
            if (!FileValidationUtil.isValidImageFile(file)) {
                response.put("success", false);
                response.put("message", "Invalid file. Only JPG, PNG, GIF files up to 10MB are allowed");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Generate unique filename with original extension
            String originalFileName = file.getOriginalFilename();
            if (originalFileName == null || originalFileName.isEmpty()) {
                response.put("success", false);
                response.put("message", "文件名无效");
                return ResponseEntity.badRequest().body(response);
            }
            
            String fileExtension = "";
            int lastDotIndex = originalFileName.lastIndexOf(".");
            if (lastDotIndex > 0) {
                fileExtension = originalFileName.substring(lastDotIndex);
            }
            String uniqueFileName = java.util.UUID.randomUUID().toString() + fileExtension;
            
            // Save file
            String fileName = watermarkService.saveUploadedFile(file.getBytes(), uniqueFileName);
            
            response.put("success", true);
            response.put("fileName", fileName);
            response.put("originalFileName", originalFileName);
            response.put("message", "File uploaded successfully");
            
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            response.put("success", false);
            response.put("message", "Failed to upload file: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    @PostMapping(value = "/api/watermark", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Map<String, Object>> applyWatermark(
            @RequestParam("fileName") String fileName,
            @RequestBody WatermarkRequest watermarkRequest) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Read the uploaded file
            String uploadDir = "uploads";
            Path filePath = Paths.get(uploadDir, fileName);
            
            if (!Files.exists(filePath)) {
                response.put("success", false);
                response.put("message", "文件不存在");
                return ResponseEntity.badRequest().body(response);
            }
            
            byte[] imageBytes = Files.readAllBytes(filePath);
            
            // Apply watermark
            byte[] watermarkedBytes = watermarkService.addWatermark(imageBytes, watermarkRequest);
            
            // Save the watermarked image
            String watermarkedFileName = "watermarked_" + fileName;
            Path watermarkedPath = Paths.get(uploadDir, watermarkedFileName);
            Files.write(watermarkedPath, watermarkedBytes);
            
            response.put("success", true);
            response.put("watermarkedFileName", watermarkedFileName);
            response.put("message", "水印应用成功");
            
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            response.put("success", false);
            response.put("message", "应用水印失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "应用水印失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    @PostMapping("/api/watermark/direct")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> applyWatermarkDirect(
            @RequestParam("image") MultipartFile image,
            @RequestParam("text") String text,
            @RequestParam(value = "position", defaultValue = "BOTTOM_RIGHT") String position,
            @RequestParam(value = "opacity", defaultValue = "0.5") float opacity,
            @RequestParam(value = "fontSize", defaultValue = "30") int fontSize,
            @RequestParam(value = "color", defaultValue = "#FFFFFF") String color) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Validate file using utility
            if (!FileValidationUtil.isValidImageFile(image)) {
                response.put("success", false);
                response.put("message", "Invalid file. Only JPG, PNG, GIF files up to 10MB are allowed");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Apply watermark directly to the uploaded image
            byte[] imageBytes = image.getBytes();
            
            // Create watermark request
            WatermarkRequest watermarkRequest = new WatermarkRequest();
            watermarkRequest.setText(text);
            watermarkRequest.setPosition(position);
            watermarkRequest.setOpacity(opacity);
            watermarkRequest.setFontSize(fontSize);
            watermarkRequest.setColor(color);
            
            // Apply watermark
            byte[] watermarkedBytes = watermarkService.addWatermark(imageBytes, watermarkRequest);
            
            // Return the watermarked image as base64
            String base64Image = java.util.Base64.getEncoder().encodeToString(watermarkedBytes);
            
            response.put("success", true);
            response.put("image", base64Image);
            response.put("message", "Watermark applied successfully");
            
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            response.put("success", false);
            response.put("message", "Failed to apply watermark: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    @GetMapping("/api/watermark/download/{fileName}")
    @ResponseBody
    public ResponseEntity<Resource> downloadFile(@PathVariable String fileName) {
        try {
            String uploadDir = "uploads";
            Path filePath = Paths.get(uploadDir, fileName);
            
            if (!Files.exists(filePath)) {
                return ResponseEntity.notFound().build();
            }
            
            byte[] data = Files.readAllBytes(filePath);
            ByteArrayResource resource = new ByteArrayResource(data);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .contentLength(data.length)
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/api/watermark/image/{fileName}")
    @ResponseBody
    public ResponseEntity<Resource> getImage(@PathVariable String fileName) {
        try {
            String uploadDir = "uploads";
            Path filePath = Paths.get(uploadDir, fileName);
            
            if (!Files.exists(filePath)) {
                return ResponseEntity.notFound().build();
            }
            
            byte[] data = Files.readAllBytes(filePath);
            ByteArrayResource resource = new ByteArrayResource(data);
            
            // Determine content type
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }
            
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .contentLength(data.length)
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}