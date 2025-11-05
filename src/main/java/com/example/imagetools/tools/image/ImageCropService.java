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
 * 图片裁剪服务
 */
@Service
public class ImageCropService {
    
    /**
     * 裁剪图片
     * @param file 上传的图片文件
     * @param x 裁剪起始X坐标
     * @param y 裁剪起始Y坐标
     * @param width 裁剪宽度
     * @param height 裁剪高度
     * @param outputFormat 输出格式
     * @return 裁剪后的图片数据和相关信息
     */
    public Map<String, Object> cropImage(MultipartFile file, int x, int y, int width, int height, String outputFormat) throws IOException {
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
        
        // 验证裁剪区域
        if (x < 0 || y < 0 || width <= 0 || height <= 0 || 
            x + width > originalWidth || y + height > originalHeight) {
            throw new IllegalArgumentException("无效的裁剪区域");
        }
        
        // 裁剪图片
        BufferedImage croppedImage = originalImage.getSubimage(x, y, width, height);
        
        // 转换为输出格式
        ByteArrayOutputStream croppedImageStream = new ByteArrayOutputStream();
        ImageIO.write(croppedImage, outputFormat, croppedImageStream);
        
        byte[] croppedImageData = croppedImageStream.toByteArray();
        
        // 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("croppedImageData", croppedImageData);
        result.put("originalSize", file.getSize());
        result.put("croppedSize", croppedImageData.length);
        result.put("originalWidth", originalWidth);
        result.put("originalHeight", originalHeight);
        result.put("croppedWidth", width);
        result.put("croppedHeight", height);
        result.put("outputFormat", outputFormat);
        result.put("cropX", x);
        result.put("cropY", y);
        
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