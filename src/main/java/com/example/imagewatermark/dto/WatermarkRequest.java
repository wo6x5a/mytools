package com.example.imagewatermark.dto;

public class WatermarkRequest {
    
    private String text;
    private String fontName;
    private int fontSize;
    private String color;
    private double opacity;
    private String position;
    private String watermarkType; // "single" or "full"
    private int density; // 密度 (1-10)，数值越小水印越密集
    
    public WatermarkRequest() {
    }
    
    public WatermarkRequest(String text, String fontName, int fontSize, String color, double opacity, String position) {
        this.text = text;
        this.fontName = fontName;
        this.fontSize = fontSize;
        this.color = color;
        this.opacity = opacity;
        this.position = position;
        this.watermarkType = "single"; // 默认单个水印
        this.density = 5; // 默认密度为中等
    }
    
    public String getText() {
        return text;
    }
    
    public void setText(String text) {
        this.text = text;
    }
    
    public String getFontName() {
        return fontName;
    }
    
    public void setFontName(String fontName) {
        this.fontName = fontName;
    }
    
    public int getFontSize() {
        return fontSize;
    }
    
    public void setFontSize(int fontSize) {
        this.fontSize = fontSize;
    }
    
    public String getColor() {
        return color;
    }
    
    public void setColor(String color) {
        this.color = color;
    }
    
    public double getOpacity() {
        return opacity;
    }
    
    public void setOpacity(double opacity) {
        this.opacity = opacity;
    }
    
    public String getPosition() {
        return position;
    }
    
    public void setPosition(String position) {
        this.position = position;
    }
    
    public String getWatermarkType() {
        return watermarkType;
    }
    
    public void setWatermarkType(String watermarkType) {
        this.watermarkType = watermarkType;
    }
    
    public int getDensity() {
        return density;
    }
    
    public void setDensity(int density) {
        this.density = density;
    }
}