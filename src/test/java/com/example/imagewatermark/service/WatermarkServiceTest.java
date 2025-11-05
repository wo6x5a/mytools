package com.example.imagewatermark.service;

import com.example.imagewatermark.dto.WatermarkRequest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class WatermarkServiceTest {

    @Test
    public void testAddWatermark() throws IOException {
        // Create a test image (1x1 pixel PNG)
        Path testImagePath = Paths.get("src/test/resources/test.png");
        Files.createDirectories(testImagePath.getParent());
        
        // Create a simple 1x1 pixel PNG for testing
        byte[] pngData = new byte[] {
                (byte)0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
                0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52,
                0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x01,
                0x08, 0x02, 0x00, 0x00, 0x00, (byte)0x90, 0x77, 0x53,
                (byte)0xDE, 0x00, 0x00, 0x00, 0x0C, 0x49, 0x44, 0x41, 0x54,
                0x08, (byte)0xD7, 0x63, (byte)0xF8, (byte)0x0F, 0x00, 0x00, 0x01,
                0x00, 0x01, (byte)0xCC, (byte)0x9D, (byte)0xB4, (byte)0x1C,
                0x00, 0x00, 0x00, 0x00, 0x49, 0x45, 0x4E, 0x44,
                (byte)0xAE, 0x42, 0x60, (byte)0x82
        };
        Files.write(testImagePath, pngData);
        
        // Create a WatermarkService instance
        WatermarkService watermarkService = new WatermarkService();
        
        // Create a watermark request
        WatermarkRequest request = new WatermarkRequest();
        request.setText("Test Watermark");
        request.setFontName("Arial");
        request.setFontSize(20);
        request.setColor("FFFFFF");
        request.setOpacity(0.7);
        request.setPosition("CENTER");
        
        // Read the test image
        byte[] imageBytes = Files.readAllBytes(testImagePath);
        
        // Apply watermark
        byte[] watermarkedBytes = watermarkService.addWatermark(imageBytes, request);
        
        // Verify that the watermark was applied (output should be larger than input)
        assertNotNull(watermarkedBytes);
        assertTrue(watermarkedBytes.length > imageBytes.length);
        
        // Clean up
        Files.deleteIfExists(testImagePath);
    }
}