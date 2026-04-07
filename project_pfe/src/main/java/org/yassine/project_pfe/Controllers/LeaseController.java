package org.yassine.project_pfe.Controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.yassine.project_pfe.DTO.LeaseResponseDTO;
import org.yassine.project_pfe.Entities.Lease;
import org.yassine.project_pfe.Services.LeaseService;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/leases")
@RequiredArgsConstructor
public class LeaseController {

    private final LeaseService leaseService;

    @PostMapping("/generate/{rentalRequestId}")
    public ResponseEntity<Lease> generateContract(@PathVariable Long rentalRequestId) {
        return ResponseEntity.ok(leaseService.generateContract(rentalRequestId));
    }

    @PostMapping("/{leaseId}/send")
    public ResponseEntity<Lease> sendToTenant(
            @PathVariable Long leaseId,
            @RequestParam Long ownerId) {
        return ResponseEntity.ok(leaseService.sendToTenant(leaseId, ownerId));
    }

    @PutMapping("/{leaseId}/dates")
    public ResponseEntity<LeaseResponseDTO> updateLeaseDates(
            @PathVariable Long leaseId,
            @RequestParam Long ownerId,
            @RequestParam LocalDate startDate) {
        return ResponseEntity.ok(leaseService.updateLeaseDates(leaseId, ownerId, startDate));
    }

    @PostMapping("/{leaseId}/accept")
    public ResponseEntity<Lease> tenantAccept(
            @PathVariable Long leaseId,
            @RequestParam Long tenantId,
            @RequestBody Map<String, String> body) {
        String signature = body.getOrDefault("signature", "");
        return ResponseEntity.ok(leaseService.tenantAcceptContract(leaseId, tenantId, signature));
    }

    @PostMapping("/{leaseId}/confirm-payment")
    public ResponseEntity<Lease> ownerConfirmPayment(
            @PathVariable Long leaseId,
            @RequestParam Long ownerId,
            @RequestParam String proofUrl,
            @RequestParam String comment) {
        return ResponseEntity.ok(leaseService.ownerConfirmPayment(leaseId, ownerId, proofUrl, comment));
    }

    @PostMapping("/{leaseId}/admin-validate")
    public ResponseEntity<Lease> adminValidatePayment(
            @PathVariable Long leaseId,
            @RequestParam Long adminId,
            @RequestParam boolean approved,
            @RequestParam String comment) {
        return ResponseEntity.ok(leaseService.adminValidatePayment(leaseId, adminId, approved, comment));
    }

    @PostMapping("/{leaseId}/renewal")
    public ResponseEntity<Lease> submitRenewalDecision(
            @PathVariable Long leaseId,
            @RequestParam Long tenantId,
            @RequestParam boolean renew) {
        return ResponseEntity.ok(leaseService.submitRenewalDecision(leaseId, tenantId, renew));
    }

    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<List<LeaseResponseDTO>> getTenantLeases(@PathVariable Long tenantId) {
        return ResponseEntity.ok(leaseService.getLeaseDTOsByTenant(tenantId));
    }

    // FIXED - returns DTO ← safe
    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<LeaseResponseDTO>> getOwnerLeases(@PathVariable Long ownerId) {
        return ResponseEntity.ok(leaseService.getLeaseDTOsByOwner(ownerId));
    }

    @GetMapping("/pending-payments")
    public ResponseEntity<List<LeaseResponseDTO>> getPendingPayments() {
        return ResponseEntity.ok(leaseService.getPendingPaymentsForAdminDTO());
    }

    @GetMapping("/{leaseId}")
    public ResponseEntity<LeaseResponseDTO> getLeaseById(@PathVariable Long leaseId) {
        return ResponseEntity.ok(leaseService.getLeaseDTOById(leaseId));
    }
}