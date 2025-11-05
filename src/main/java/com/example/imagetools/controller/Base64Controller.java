package com.example.imagetools.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Base64编解码控制器
 */
@Controller
@RequestMapping("/tools/base64")
public class Base64Controller {
    
    /**
     * Base64工具页面
     */
    @GetMapping("")
    public String base64Page() {
        return "tools/base64";
    }
    
    /**
     * Base64编码
     */
    @PostMapping("/encode")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> encode(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String input = request.get("input");
            if (input == null || input.isEmpty()) {
                response.put("success", false);
                response.put("message", "输入内容不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            String encoded = Base64.getEncoder().encodeToString(input.getBytes("UTF-8"));
            
            response.put("success", true);
            response.put("result", encoded);
            response.put("message", "编码成功");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "编码失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Base64解码
     */
    @PostMapping("/decode")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> decode(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String input = request.get("input");
            if (input == null || input.isEmpty()) {
                response.put("success", false);
                response.put("message", "输入内容不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            byte[] decoded = Base64.getDecoder().decode(input);
            String result = new String(decoded, "UTF-8");
            
            response.put("success", true);
            response.put("result", result);
            response.put("message", "解码成功");
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", "无效的Base64格式");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "解码失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}