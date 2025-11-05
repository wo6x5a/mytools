package com.example.imagewatermark.service;

import com.example.imagewatermark.config.WatermarkConfig;
import com.example.imagewatermark.dto.WatermarkRequest;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class WatermarkService {
    
    @Autowired
    private WatermarkConfig watermarkConfig;
    
    public String saveUploadedFile(byte[] bytes, String fileName) throws IOException {
        String uploadDir = watermarkConfig.getUploadDir();
        
        // Extract the file extension from the fileName
        String fileExtension = FilenameUtils.getExtension(fileName);
        
        // Ensure the file extension is valid
        if (fileExtension == null || fileExtension.isEmpty()) {
            fileExtension = "jpg"; // Default to jpg if no extension
        }
        
        // Use the provided fileName directly (it should already include the extension)
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        
        Path filePath = uploadPath.resolve(fileName);
        Files.write(filePath, bytes);
        
        return fileName;
    }
    
    public byte[] addWatermark(byte[] imageBytes, WatermarkRequest watermarkRequest) throws IOException {
        BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(imageBytes));
        
        // Create a new image with transparency support
        BufferedImage watermarkedImage = new BufferedImage(
                originalImage.getWidth(), 
                originalImage.getHeight(), 
                BufferedImage.TYPE_INT_ARGB);
        
        Graphics2D g2d = (Graphics2D) watermarkedImage.getGraphics();
        
        // Enable anti-aliasing for better text rendering
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        // Draw the original image
        g2d.drawImage(originalImage, 0, 0, null);
        
        // Set watermark properties
        String text = watermarkRequest.getText() != null ? watermarkRequest.getText() : watermarkConfig.getDefaultText();
        String fontName = watermarkRequest.getFontName() != null ? watermarkRequest.getFontName() : "Arial";
        int fontSize = watermarkRequest.getFontSize() > 0 ? watermarkRequest.getFontSize() : watermarkConfig.getDefaultFontSize();
        String colorStr = watermarkRequest.getColor() != null ? watermarkRequest.getColor() : watermarkConfig.getDefaultColor();
        double opacity = watermarkRequest.getOpacity() > 0 ? watermarkRequest.getOpacity() : watermarkConfig.getDefaultOpacity();
        String watermarkType = watermarkRequest.getWatermarkType() != null ? watermarkRequest.getWatermarkType() : "single";
        
        // Parse color
        Color color;
        try {
            // Remove # if it exists, then add it back for consistent parsing
            String cleanColorStr = colorStr.startsWith("#") ? colorStr.substring(1) : colorStr;
            color = Color.decode("#" + cleanColorStr);
        } catch (NumberFormatException e) {
            color = Color.WHITE;
        }
        
        // Set font and color with transparency
        // 使用支持中文的字体，按优先级尝试
        Font font = null;
        String[] chineseFonts = {"Microsoft YaHei", "SimHei", "SimSun", "宋体", "黑体", "微软雅黑"};
        
        // 如果用户选择的是西文字体，优先使用，但如果不支持中文则fallback到中文字体
        Font userFont = new Font(fontName, Font.BOLD, fontSize);
        if (userFont.canDisplayUpTo(text) == -1) {
            // 用户字体可以显示所有字符
            font = userFont;
        } else {
            // 尝试使用中文字体
            for (String chineseFont : chineseFonts) {
                Font testFont = new Font(chineseFont, Font.BOLD, fontSize);
                if (testFont.canDisplayUpTo(text) == -1) {
                    font = testFont;
                    break;
                }
            }
            // 如果所有中文字体都不可用，使用系统默认字体
            if (font == null) {
                font = new Font(Font.SANS_SERIF, Font.BOLD, fontSize);
            }
        }
        
        g2d.setFont(font);
        g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)(opacity * 255)));
        
        // Check watermark type
        if ("full".equals(watermarkType)) {
            // 满图水印
            drawFullWatermark(g2d, text, originalImage.getWidth(), originalImage.getHeight(), watermarkRequest.getDensity());
        } else {
            // 单个水印
            drawSingleWatermark(g2d, text, originalImage.getWidth(), originalImage.getHeight(), watermarkRequest.getPosition());
        }
        
        g2d.dispose();
        
        // Convert to byte array
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        // Use PNG format for watermarked images to preserve transparency
        ImageIO.write(watermarkedImage, "png", baos);
        
        return baos.toByteArray();
    }
    
    private void drawSingleWatermark(Graphics2D g2d, String text, int imageWidth, int imageHeight, String position) {
        FontMetrics fontMetrics = g2d.getFontMetrics();
        int textWidth = fontMetrics.stringWidth(text);
        int textHeight = fontMetrics.getHeight();
        
        int x, y;
        position = position != null ? position : "BOTTOM_RIGHT";
        
        switch (position) {
            case "TOP_LEFT":
                x = 20;
                y = textHeight;
                break;
            case "TOP_CENTER":
                x = (imageWidth - textWidth) / 2;
                y = textHeight + 20;
                break;
            case "TOP_RIGHT":
                x = imageWidth - textWidth - 20;
                y = textHeight;
                break;
            case "CENTER":
                x = (imageWidth - textWidth) / 2;
                y = (imageHeight + textHeight) / 2;
                break;
            case "BOTTOM_LEFT":
                x = 20;
                y = imageHeight - 20;
                break;
            case "BOTTOM_CENTER":
                x = (imageWidth - textWidth) / 2;
                y = imageHeight - 20;
                break;
            case "BOTTOM_RIGHT":
            default:
                x = imageWidth - textWidth - 20;
                y = imageHeight - 20;
                break;
        }
        
        g2d.drawString(text, x, y);
    }
    
    private void drawFullWatermark(Graphics2D g2d, String text, int imageWidth, int imageHeight, int density) {
        FontMetrics fontMetrics = g2d.getFontMetrics();
        int textWidth = fontMetrics.stringWidth(text);
        int textHeight = fontMetrics.getHeight();
        
        // 密度转换：1-10 范围，数值越小越密集
        // 计算间距：密度越小，间距越小（水印越密集）
        int spacingMultiplier = Math.max(1, density); // 确保至少为1
        int xSpacing = textWidth + (spacingMultiplier * 50);
        int ySpacing = textHeight + (spacingMultiplier * 50);
        
        // 旋转角度（45度）
        double angle = Math.toRadians(-45);
        
        // 计算旋转后的边界，确保覆盖整个图片
        double diagonal = Math.sqrt(imageWidth * imageWidth + imageHeight * imageHeight);
        
        // 从负坐标开始，确保旋转后能覆盖整个图片
        int startX = (int) (-diagonal / 2);
        int startY = (int) (-diagonal / 2);
        int endX = (int) (diagonal * 1.5);
        int endY = (int) (diagonal * 1.5);
        
        // 平铺水印
        for (int y = startY; y < endY; y += ySpacing) {
            for (int x = startX; x < endX; x += xSpacing) {
                // 创建新的Graphics2D对象以应用旋转
                Graphics2D g2dCopy = (Graphics2D) g2d.create();
                
                // 移动到水印位置
                g2dCopy.translate(x + textWidth / 2, y + textHeight / 2);
                // 旋转
                g2dCopy.rotate(angle);
                // 绘制文字（相对于旋转后的坐标系）
                g2dCopy.drawString(text, -textWidth / 2, textHeight / 4);
                
                g2dCopy.dispose();
            }
        }
    }
    
    public File getWatermarkedImageFile(String fileName) throws IOException {
        String uploadDir = watermarkConfig.getUploadDir();
        Path filePath = Paths.get(uploadDir, fileName);
        return filePath.toFile();
    }
}