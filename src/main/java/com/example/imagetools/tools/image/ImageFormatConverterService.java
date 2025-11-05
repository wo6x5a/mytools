package com.example.imagetools.tools.image;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 图片格式转换服务
 */
@Service
public class ImageFormatConverterService {
    
    /**
     * 转换图片格式
     * @param file 上传的图片文件
     * @param outputFormat 输出格式
     * @param quality 图片质量 (0.0-1.0)，仅对JPEG格式有效
     * @return 转换后的图片数据和相关信息
     */
    public Map<String, Object> convertImageFormat(MultipartFile file, String outputFormat, float quality) throws IOException {
        // 读取原始图片
        BufferedImage originalImage = ImageIO.read(file.getInputStream());
        
        if (originalImage == null) {
            throw new IOException("无法读取图片文件，可能文件已损坏或格式不支持");
        }
        
        // 获取原始图片信息
        int originalWidth = originalImage.getWidth();
        int originalHeight = originalImage.getHeight();
        String originalFormat = getImageFormat(file.getContentType());
        
        // 如果输出格式与原格式相同，直接返回原数据
        if (outputFormat.equalsIgnoreCase(originalFormat)) {
            Map<String, Object> result = new HashMap<>();
            result.put("convertedImageData", file.getBytes());
            result.put("originalSize", file.getSize());
            result.put("convertedSize", file.getSize());
            result.put("originalWidth", originalWidth);
            result.put("originalHeight", originalHeight);
            result.put("originalFormat", originalFormat);
            result.put("outputFormat", outputFormat);
            result.put("formatChanged", false);
            
            return result;
        }
        
        // 转换图片格式
        ByteArrayOutputStream convertedImageStream = new ByteArrayOutputStream();
        boolean writeSuccess;
        
        // 对于JPEG格式，使用压缩质量
        if ("jpeg".equalsIgnoreCase(outputFormat) || "jpg".equalsIgnoreCase(outputFormat)) {
            // 获取ImageWriter并设置压缩质量
            javax.imageio.ImageWriter writer = javax.imageio.ImageIO.getImageWritersByFormatName(outputFormat).next();
            javax.imageio.ImageWriteParam writeParam = writer.getDefaultWriteParam();
            
            if (writeParam.canWriteCompressed()) {
                writeParam.setCompressionMode(javax.imageio.ImageWriteParam.MODE_EXPLICIT);
                writeParam.setCompressionQuality(quality);
            }
            
            try (javax.imageio.stream.ImageOutputStream imageOutputStream = javax.imageio.ImageIO.createImageOutputStream(convertedImageStream)) {
                writer.setOutput(imageOutputStream);
                writer.write(null, new javax.imageio.IIOImage(originalImage, null, null), writeParam);
                writeSuccess = true;
            } finally {
                writer.dispose();
            }
        } else {
            // 对于其他格式，使用默认方式
            writeSuccess = ImageIO.write(originalImage, outputFormat, convertedImageStream);
        }
        
        if (!writeSuccess) {
            throw new IOException("无法将图片转换为 " + outputFormat + " 格式");
        }
        
        byte[] convertedImageData = convertedImageStream.toByteArray();
        
        // 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("convertedImageData", convertedImageData);
        result.put("originalSize", file.getSize());
        result.put("convertedSize", convertedImageData.length);
        result.put("originalWidth", originalWidth);
        result.put("originalHeight", originalHeight);
        result.put("originalFormat", originalFormat);
        result.put("outputFormat", outputFormat);
        result.put("formatChanged", true);
        
        // 计算文件大小变化
        long sizeDifference = convertedImageData.length - file.getSize();
        float sizeChangePercent = (float) sizeDifference / file.getSize() * 100;
        result.put("sizeDifference", sizeDifference);
        result.put("sizeChangePercent", sizeChangePercent);
        
        return result;
    }
    
    /**
     * 根据MIME类型获取图片格式
     * @param mimeType MIME类型
     * @return 图片格式
     */
    private String getImageFormat(String mimeType) {
        if (mimeType == null) {
            return "unknown";
        }
        
        switch (mimeType.toLowerCase()) {
            case "image/jpeg":
                return "jpeg";
            case "image/jpg":
                return "jpg";
            case "image/png":
                return "png";
            case "image/gif":
                return "gif";
            default:
                return "unknown";
        }
    }
}