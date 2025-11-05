package com.example.imagetools.tools.image;

import net.coobird.thumbnailator.Thumbnails;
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
 * 图片压缩服务
 */
@Service
public class ImageCompressionService {
    
    /**
     * 压缩图片
     * @param file 上传的图片文件
     * @param quality 压缩质量 (0.0-1.0)
     * @param outputFormat 输出格式
     * @return 压缩后的图片数据和相关信息
     */
    public Map<String, Object> compressImage(MultipartFile file, float quality, String outputFormat) throws IOException {
        // 读取原始图片
        BufferedImage originalImage = ImageIO.read(file.getInputStream());
        
        // 获取原始图片信息
        int originalWidth = originalImage.getWidth();
        int originalHeight = originalImage.getHeight();
        String originalFormat = getImageFormat(file.getContentType());
        
        // 如果输出格式为"original"，则使用原格式
        if ("original".equals(outputFormat)) {
            outputFormat = originalFormat;
        }
        
        // 使用Thumbnailator压缩图片
        ByteArrayOutputStream compressedImageStream = new ByteArrayOutputStream();
        
        // 转换质量参数 (0.0-1.0 转换为 0.0-1.0)
        float outputQuality = Math.max(0.1f, Math.min(1.0f, quality));
        
        // 使用Thumbnailator进行压缩
        Thumbnails.of(originalImage)
                .outputQuality(outputQuality)
                .outputFormat(outputFormat)
                .toOutputStream(compressedImageStream);
        
        byte[] compressedImageData = compressedImageStream.toByteArray();
        
        // 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("compressedImageData", compressedImageData);
        result.put("originalSize", file.getSize());
        result.put("compressedSize", compressedImageData.length);
        result.put("originalWidth", originalWidth);
        result.put("originalHeight", originalHeight);
        result.put("outputFormat", outputFormat);
        
        // 计算压缩比
        float compressionRatio = (1 - (float) compressedImageData.length / file.getSize()) * 100;
        result.put("compressionRatio", compressionRatio);
        
        return result;
    }
    
    /**
     * 根据MIME类型获取图片格式
     */
    private String getImageFormat(String mimeType) {
        if (mimeType == null) {
            return "png"; // 默认格式
        }
        
        switch (mimeType.toLowerCase()) {
            case "image/jpeg":
                return "jpeg";
            case "image/png":
                return "png";
            case "image/gif":
                return "gif";
            case "image/webp":
                return "webp";
            default:
                return "png"; // 默认格式
        }
    }
}