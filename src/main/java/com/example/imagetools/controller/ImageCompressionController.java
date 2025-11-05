package com.example.imagetools.controller;

import com.example.imagetools.tools.image.ImageCompressionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 图片压缩控制器
 */
@RestController
@RequestMapping("/api/image-compression")
public class ImageCompressionController {
    
    @Autowired
    private ImageCompressionService imageCompressionService;
    
    /**
     * 压缩图片
     */
    @PostMapping("/compress")
    public ResponseEntity<?> compressImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "quality", defaultValue = "0.8") float quality,
            @RequestParam(value = "outputFormat", defaultValue = "original") String outputFormat) {
        
        try {
            // 验证文件
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(createErrorResponse("请选择图片文件"));
            }
            
            // 验证质量参数
            if (quality < 0.0f || quality > 1.0f) {
                return ResponseEntity.badRequest().body(createErrorResponse("压缩质量必须在0.0到1.0之间"));
            }
            
            // 压缩图片
            Map<String, Object> result = imageCompressionService.compressImage(file, quality, outputFormat);
            
            // 创建响应头
            String filename = "compressed_" + file.getOriginalFilename();
            if (!"original".equals(outputFormat)) {
                filename = changeFileExtension(filename, outputFormat);
            }
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", filename);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(result.get("compressedImageData"));
            
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("图片处理失败: " + e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }
    
    /**
     * 获取压缩信息（不返回图片数据）
     */
    @PostMapping("/info")
    public ResponseEntity<?> getCompressionInfo(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "quality", defaultValue = "0.8") float quality,
            @RequestParam(value = "outputFormat", defaultValue = "original") String outputFormat) {
        
        try {
            // 验证文件
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(createErrorResponse("请选择图片文件"));
            }
            
            // 验证质量参数
            if (quality < 0.0f || quality > 1.0f) {
                return ResponseEntity.badRequest().body(createErrorResponse("压缩质量必须在0.0到1.0之间"));
            }
            
            // 压缩图片
            Map<String, Object> result = imageCompressionService.compressImage(file, quality, outputFormat);
            
            // 移除图片数据，只返回信息
            result.remove("compressedImageData");
            
            return ResponseEntity.ok(createSuccessResponse(result));
            
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("图片处理失败: " + e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }
    
    /**
     * 创建错误响应
     */
    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        return response;
    }
    
    /**
     * 创建成功响应
     */
    private Map<String, Object> createSuccessResponse(Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", data);
        return response;
    }
    
    /**
     * 更改文件扩展名
     */
    private String changeFileExtension(String filename, String newExtension) {
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex > 0) {
            return filename.substring(0, dotIndex) + "." + newExtension;
        }
        return filename + "." + newExtension;
    }
}