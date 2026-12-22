package com.krishinetra.controller;

import com.krishinetra.service.WeatherService;
import com.krishinetra.util.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {
    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> getWeather(@RequestParam("location") String location) {
        return ResponseEntity.ok(ApiResponse.ok("Weather loaded.", weatherService.getWeatherByLocation(location)));
    }

    @GetMapping("/coords")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getWeatherByCoords(@RequestParam("lat") double lat,
                                                                               @RequestParam("lon") double lon) {
        return ResponseEntity.ok(ApiResponse.ok("Weather loaded.", weatherService.getWeatherByCoordinates(lat, lon)));
    }

    @GetMapping("/suggest")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> suggestLocations(@RequestParam("q") String query) {
        return ResponseEntity.ok(ApiResponse.ok("Suggestions loaded.", weatherService.searchLocations(query)));
    }
}
