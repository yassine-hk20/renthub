package org.yassine.project_pfe.Controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.yassine.project_pfe.DTO.PropertyDTO;
import org.yassine.project_pfe.Services.PropertyService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/properties")
@RequiredArgsConstructor
public class PropertyController {

    private final PropertyService propertyService;

    @GetMapping
    public ResponseEntity<List<PropertyDTO>> getAll() {
        return ResponseEntity.ok(propertyService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PropertyDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(propertyService.getById(id));
    }

    @GetMapping("/available")
    public ResponseEntity<List<PropertyDTO>> getAvailable() {
        return ResponseEntity.ok(propertyService.getAvailable());
    }

    @GetMapping("/landlord/{landlordId}")
    public ResponseEntity<List<PropertyDTO>> getByLandlord(@PathVariable Long landlordId) {
        return ResponseEntity.ok(propertyService.getByLandlord(landlordId));
    }

    @PostMapping
    public ResponseEntity<PropertyDTO> create(@RequestBody PropertyDTO dto) {
        return ResponseEntity.ok(propertyService.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PropertyDTO> update(@PathVariable Long id, @RequestBody PropertyDTO dto) {
        return ResponseEntity.ok(propertyService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        propertyService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Property deleted successfully"));
    }
}