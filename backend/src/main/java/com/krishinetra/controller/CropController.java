package com.krishinetra.controller;

import com.krishinetra.model.Crop;
import com.krishinetra.service.CropService;
import com.krishinetra.util.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/crops")
public class CropController {
    private final CropService cropService;

    public CropController(CropService cropService) {
        this.cropService = cropService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Crop>>> list() {
        return ResponseEntity.ok(ApiResponse.ok("Crops loaded.", cropService.listAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Crop>> get(@PathVariable int id) {
        return ResponseEntity.ok(ApiResponse.ok("Crop loaded.", cropService.getById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Crop>> create(@RequestBody Crop crop) {
        return ResponseEntity.ok(ApiResponse.ok("Crop created.", cropService.create(crop)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Crop>> update(@PathVariable int id, @RequestBody Crop crop) {
        return ResponseEntity.ok(ApiResponse.ok("Crop updated.", cropService.update(id, crop)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Object>> delete(@PathVariable int id) {
        cropService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Crop deleted.", null));
    }
}
