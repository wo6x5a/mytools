package com.example.imagetools.tools.watermark;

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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * 水印工具控制器
 */
@Controller
@RequestMapping("/tools/watermark")
public class WatermarkToolController {
    
    @Autowired
    private WatermarkService watermarkService;
    
    /**
     * 水印工具页面
     */
    @GetMapping("")
    public String watermarkPage() {
        return "tools/watermark";
    }
    
    /**
     * 上传图片
     */
    @PostMapping("/upload")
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
            String fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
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
    
    /**
     * 应用水印
     */
    @PostMapping("/apply")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> applyWatermark(
            @RequestParam("fileName") String fileName,
            @RequestBody WatermarkRequest watermarkRequest) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Read the original image
            String uploadDir = "uploads";
            Path filePath = Paths.get(uploadDir, fileName);
            byte[] imageBytes = Files.readAllBytes(filePath);
            
            // Apply watermark
            byte[] watermarkedBytes = watermarkService.addWatermark(imageBytes, watermarkRequest);
            
            // Save watermarked image with PNG extension to preserve transparency
            String originalBaseName = fileName.contains(".") ? 
                fileName.substring(0, fileName.lastIndexOf('.')) : fileName;
            String watermarkedFileName = "watermarked_" + originalBaseName + ".png";
            watermarkService.saveUploadedFile(watermarkedBytes, watermarkedFileName);
            
            response.put("success", true);
            response.put("watermarkedFileName", watermarkedFileName);
            response.put("message", "Watermark applied successfully");
            
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            response.put("success", false);
            response.put("message", "Failed to apply watermark: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 下载文件
     */
    @GetMapping("/download/{fileName}")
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
    
    /**
     * 获取图片预览
     */
    @GetMapping("/image/{fileName}")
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