package com.example.new_market_spring_main.controllers;

import com.example.new_market_spring_main.models.Floor;
import com.example.new_market_spring_main.services.FloorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/floors")
@CrossOrigin(
        origins = "http://localhost:3000",
        allowCredentials = "true"
)


public class FloorController {

    @Autowired
    private  FloorService floorService;


    @GetMapping
    public List<Floor> getAllFloors() {
        return floorService.getAllFloors();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Floor> getFloorById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(floorService.getFloorById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/market/{marketId}")
    public List<Floor> getFloorsByMarketId(@PathVariable Long marketId) {
        return floorService.getFloorsByMarketId(marketId);
    }

    @PostMapping("/market/{marketId}")
    public ResponseEntity<Floor> createFloor(@PathVariable Long marketId, @RequestBody Floor floor) {
        try {
            return ResponseEntity.ok(floorService.createFloor(marketId, floor));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Floor> updateFloor(@PathVariable Long id, @RequestBody Floor floor) {
        try {
            return ResponseEntity.ok(floorService.updateFloor(id, floor));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFloor(@PathVariable Long id) {
        try {
            floorService.deleteFloor(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
