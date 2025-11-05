package com.example.imagetools.controller;

import com.example.imagetools.tools.image.ImageFormatConverterService;
import com.example.imagewatermark.util.FileValidationUtil;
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
 * 图片格式转换控制器
 */
@RestController
@RequestMapping("/api/image-format-converter")
public class ImageFormatConverterController {
    
    @Autowired
    private ImageFormatConverterService imageFormatConverterService;
    
    /**
     * 转换图片格式
     */
    @PostMapping("/convert")
    public ResponseEntity<?> convertImageFormat(
            @RequestParam("file") MultipartFile file,
            @RequestParam("outputFormat") String outputFormat,
            @RequestParam(value = "quality", required = false, defaultValue = "0.8") float quality) {
        
        try {
            // 验证文件
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(createErrorResponse("请选择图片文件"));
            }
            
            // 使用FileValidationUtil验证文件类型和大小
            if (!FileValidationUtil.isValidImageFile(file)) {
                return ResponseEntity.badRequest().body(createErrorResponse("不支持的文件类型或文件过大。仅支持JPG、PNG、GIF格式，大小不超过10MB"));
            }
            
            // 验证输出格式
            if (!isValidFormat(outputFormat)) {
                return ResponseEntity.badRequest().body(createErrorResponse("不支持的输出格式: " + outputFormat));
            }
            
            // 转换图片格式
            Map<String, Object> result = imageFormatConverterService.convertImageFormat(file, outputFormat, quality);
            
            // 创建响应头
            String filename = "converted_" + file.getOriginalFilename();
            filename = changeFileExtension(filename, outputFormat);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", filename);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(result.get("convertedImageData"));
            
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("图片处理失败: " + e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("服务器内部错误: " + e.getMessage()));
        }
    }
    
    /**
     * 获取转换信息（不返回图片数据）
     */
    @PostMapping("/info")
    public ResponseEntity<?> getConversionInfo(
            @RequestParam("file") MultipartFile file,
            @RequestParam("outputFormat") String outputFormat,
            @RequestParam(value = "quality", required = false, defaultValue = "0.8") float quality) {
        
        try {
            // 验证文件
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(createErrorResponse("请选择图片文件"));
            }
            
            // 使用FileValidationUtil验证文件类型和大小
            if (!FileValidationUtil.isValidImageFile(file)) {
                return ResponseEntity.badRequest().body(createErrorResponse("不支持的文件类型或文件过大。仅支持JPG、PNG、GIF格式，大小不超过10MB"));
            }
            
            // 验证输出格式
            if (!isValidFormat(outputFormat)) {
                return ResponseEntity.badRequest().body(createErrorResponse("不支持的输出格式: " + outputFormat));
            }
            
            // 转换图片格式
            Map<String, Object> result = imageFormatConverterService.convertImageFormat(file, outputFormat, quality);
            
            // 移除图片数据，只返回信息
            result.remove("convertedImageData");
            
            return ResponseEntity.ok(createSuccessResponse(result));
            
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("图片处理失败: " + e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("服务器内部错误: " + e.getMessage()));
        }
    }
    
    /**
     * 验证格式是否有效
     */
    private boolean isValidFormat(String format) {
        if (format == null || format.trim().isEmpty()) {
            return false;
        }
        
        String lowerCaseFormat = format.toLowerCase();
        // 仅支持FileValidationUtil中定义的格式
        return "jpeg".equals(lowerCaseFormat) || 
               "jpg".equals(lowerCaseFormat) || 
               "png".equals(lowerCaseFormat) || 
               "gif".equals(lowerCaseFormat);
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