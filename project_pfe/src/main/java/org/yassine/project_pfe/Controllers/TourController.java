package org.yassine.project_pfe.Controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.yassine.project_pfe.DTO.TourDTO;
import org.yassine.project_pfe.Services.TourService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/tours")
@RequiredArgsConstructor
public class TourController {

    private final TourService tourService;

    @GetMapping
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<List<TourDTO>> getAll() {
        return ResponseEntity.ok(tourService.getAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('admin') or @tourService.isTourParticipant(#id)")
    public ResponseEntity<TourDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(tourService.getById(id));
    }

    @GetMapping("/landlord/{landlordId}")
    @PreAuthorize("hasRole('admin') or @userService.isCurrentUser(#landlordId)")
    public ResponseEntity<List<TourDTO>> getByLandlord(@PathVariable Long landlordId) {
        return ResponseEntity.ok(tourService.getByLandlord(landlordId));
    }

    @GetMapping("/tenant/{tenantId}")
    @PreAuthorize("hasRole('admin') or @userService.isCurrentUser(#tenantId)")
    public ResponseEntity<List<TourDTO>> getByTenant(@PathVariable Long tenantId) {
        return ResponseEntity.ok(tourService.getByTenant(tenantId));
    }

    @GetMapping("/date/{date}")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<List<TourDTO>> getByDate(@PathVariable LocalDate date) {
        return ResponseEntity.ok(tourService.getByDate(date));
    }

    @PostMapping
    @PreAuthorize("hasRole('tenant') or hasRole('landlord') or hasRole('admin')")
    public ResponseEntity<TourDTO> create(@RequestBody TourDTO dto) {
        return ResponseEntity.ok(tourService.create(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('admin') or @tourService.isTourParticipant(#id)")
    public ResponseEntity<TourDTO> update(@PathVariable Long id, @RequestBody TourDTO dto) {
        return ResponseEntity.ok(tourService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('admin') or @tourService.isTourParticipant(#id)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        tourService.delete(id);
        return ResponseEntity.noContent().build();
    }
}