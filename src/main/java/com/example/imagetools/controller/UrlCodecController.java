package com.example.imagetools.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

/**
 * URL编解码控制器
 */
@Controller
@RequestMapping("/tools/url-codec")
public class UrlCodecController {
    
    /**
     * URL编解码工具页面
     */
    @GetMapping("")
    public String urlCodecPage() {
        return "tools/url-codec";
    }
    
    /**
     * URL编码
     */
    @PostMapping("/encode")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> encode(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String input = request.get("input");
            String charset = request.getOrDefault("charset", "UTF-8");
            
            if (input == null || input.isEmpty()) {
                response.put("success", false);
                response.put("message", "输入内容不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            String encoded = URLEncoder.encode(input, charset);
            
            response.put("success", true);
            response.put("result", encoded);
            response.put("message", "编码成功");
            response.put("charset", charset);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "编码失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * URL解码
     */
    @PostMapping("/decode")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> decode(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String input = request.get("input");
            String charset = request.getOrDefault("charset", "UTF-8");
            
            if (input == null || input.isEmpty()) {
                response.put("success", false);
                response.put("message", "输入内容不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            String decoded = URLDecoder.decode(input, charset);
            
            response.put("success", true);
            response.put("result", decoded);
            response.put("message", "解码成功");
            response.put("charset", charset);
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", "无效的URL编码格式");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "解码失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 批量处理URL参数
     */
    @PostMapping("/parse-params")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> parseParams(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String input = request.get("input");
            if (input == null || input.isEmpty()) {
                response.put("success", false);
                response.put("message", "输入内容不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            Map<String, String> params = new HashMap<>();
            
            // 处理URL参数
            if (input.contains("?")) {
                String queryString = input.substring(input.indexOf("?") + 1);
                String[] pairs = queryString.split("&");
                
                for (String pair : pairs) {
                    String[] keyValue = pair.split("=", 2);
                    if (keyValue.length == 2) {
                        String key = URLDecoder.decode(keyValue[0], "UTF-8");
                        String value = URLDecoder.decode(keyValue[1], "UTF-8");
                        params.put(key, value);
                    } else if (keyValue.length == 1) {
                        String key = URLDecoder.decode(keyValue[0], "UTF-8");
                        params.put(key, "");
                    }
                }
            }
            
            response.put("success", true);
            response.put("params", params);
            response.put("message", "解析成功");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "解析失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}