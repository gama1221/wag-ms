package com.pulse.wag.controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@RestController
@RequestMapping("/api/gifs")
public class GifController {

    @Value("${giphy.api.key:demo_key}")
    private String giphyApiKey;

    private final RestTemplate restTemplate;

    public GifController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @GetMapping("/search")
    public ResponseEntity<Map> searchGifs(@RequestParam String q, @RequestParam(defaultValue = "25") int limit) {
        // Using Giphy API (you can replace with Tenor or other GIF APIs)
        String url = String.format("https://api.giphy.com/v1/gifs/search?api_key=%s&q=%s&limit=%d", 
                giphyApiKey, q, limit);
        
        try {
            Map response = restTemplate.getForObject(url, Map.class);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            // Fallback: return empty results if API fails
            return ResponseEntity.ok(Map.of("data", new Object[0]));
        }
    }

    @GetMapping("/trending")
    public ResponseEntity<Map> getTrendingGifs(@RequestParam(defaultValue = "25") int limit) {
        String url = String.format("https://api.giphy.com/v1/gifs/trending?api_key=%s&limit=%d", 
                giphyApiKey, limit);
        
        try {
            Map response = restTemplate.getForObject(url, Map.class);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("data", new Object[0]));
        }
    }
}

