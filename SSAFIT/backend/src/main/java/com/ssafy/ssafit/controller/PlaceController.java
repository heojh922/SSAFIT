package com.ssafy.ssafit.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.ssafit.model.dto.PlaceDto;
import com.ssafy.ssafit.service.PlaceService;

@RestController
@RequestMapping("/places")
public class PlaceController {
    
    private final PlaceService placeService;
    
    public PlaceController(PlaceService placeService) {
        this.placeService = placeService;
    }
    
    @GetMapping
    public ResponseEntity<List<PlaceDto>> getAllPlaces() {
        return ResponseEntity.ok(placeService.getAllPlaces());
    }
    
    @GetMapping("/category/{category}")
    public ResponseEntity<List<PlaceDto>> getPlacesByCategory(@PathVariable String category) {
        return ResponseEntity.ok(placeService.getPlacesByCategory(category));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<PlaceDto> getPlaceById(@PathVariable Long id) {
        return ResponseEntity.ok(placeService.getPlaceById(id));
    }
    
    @PostMapping
    public ResponseEntity<PlaceDto> createPlace(@RequestBody PlaceDto placeDto) {
        return ResponseEntity.ok(placeService.createPlace(placeDto));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<PlaceDto> updatePlace(@PathVariable Long id, @RequestBody PlaceDto placeDto) {
        return ResponseEntity.ok(placeService.updatePlace(id, placeDto));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlace(@PathVariable Long id) {
        placeService.deletePlace(id);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<PlaceDto>> searchPlaces(@RequestParam String keyword) {
        return ResponseEntity.ok(placeService.searchPlaces(keyword));
    }
    
    @GetMapping("/naver/search")
    public ResponseEntity<List<PlaceDto>> searchPlacesFromNaver(
            @RequestParam String query,
            @RequestParam(defaultValue = "1") int page) {
        return ResponseEntity.ok(placeService.searchPlacesFromNaver(query, page));
    }
}
