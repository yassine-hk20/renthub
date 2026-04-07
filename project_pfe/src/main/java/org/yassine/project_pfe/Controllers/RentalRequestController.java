package org.yassine.project_pfe.Controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.yassine.project_pfe.DTO.RentalRequestDTO;
import org.yassine.project_pfe.Entities.RentalRequest;
import org.yassine.project_pfe.Services.RentalRequestService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rental-requests")
@RequiredArgsConstructor
public class RentalRequestController {

    private final RentalRequestService rentalRequestService;

    @PostMapping("/submit")
    public ResponseEntity<?> submitRequest(
            @RequestParam Long propertyId,
            @RequestParam Long tenantId,
            @RequestBody Map<String, String> body) {
        String message = body.getOrDefault("message", "");
        RentalRequest request = rentalRequestService.submitRequest(propertyId, tenantId, message);
        return ResponseEntity.ok(Map.of(
                "message", "Request submitted successfully",
                "request", rentalRequestService.toDTO(request)
        ));
    }

    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<List<RentalRequestDTO>> getRequestsByTenant(@PathVariable Long tenantId) {
        return ResponseEntity.ok(rentalRequestService.getRequestDTOsByTenant(tenantId));
    }

    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<RentalRequestDTO>> getRequestsByOwner(@PathVariable Long ownerId) {
        return ResponseEntity.ok(rentalRequestService.getRequestDTOsByOwner(ownerId));
    }

    @PostMapping("/{requestId}/accept")
    public ResponseEntity<?> acceptRequest(
            @PathVariable Long requestId,
            @RequestParam Long ownerId) {
        RentalRequest request = rentalRequestService.acceptRequest(requestId, ownerId);
        return ResponseEntity.ok(Map.of(
                "message", "Request accepted",
                "request", rentalRequestService.toDTO(request)
        ));
    }

    @PostMapping("/{requestId}/reject")
    public ResponseEntity<?> rejectRequest(
            @PathVariable Long requestId,
            @RequestParam Long ownerId) {
        RentalRequest request = rentalRequestService.rejectRequest(requestId, ownerId);
        return ResponseEntity.ok(Map.of(
                "message", "Request rejected",
                "request", rentalRequestService.toDTO(request)
        ));
    }
}
