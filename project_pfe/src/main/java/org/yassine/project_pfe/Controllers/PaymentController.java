package org.yassine.project_pfe.Controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.yassine.project_pfe.DTO.PaymentDTO;
import org.yassine.project_pfe.Services.PaymentService;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<List<PaymentDTO>> getAll() {
        return ResponseEntity.ok(paymentService.getAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('admin') or @paymentService.isPaymentParticipant(#id)")
    public ResponseEntity<PaymentDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.getById(id));
    }

    @GetMapping("/lease/{leaseId}")
    @PreAuthorize("hasRole('admin') or @leaseService.isLeaseParticipant(#leaseId)")
    public ResponseEntity<PaymentDTO> getByLease(@PathVariable Long leaseId) {
        return ResponseEntity.ok(paymentService.getByLease(leaseId));
    }

    @GetMapping("/state/{state}")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<List<PaymentDTO>> getByState(@PathVariable String state) {
        return ResponseEntity.ok(paymentService.getByState(state));
    }

    @GetMapping("/type/{type}")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<List<PaymentDTO>> getByType(@PathVariable String type) {
        return ResponseEntity.ok(paymentService.getByType(type));
    }

    @PostMapping
    @PreAuthorize("hasRole('tenant') or hasRole('admin')")
    public ResponseEntity<PaymentDTO> create(@RequestBody PaymentDTO dto) {
        return ResponseEntity.ok(paymentService.create(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('admin') or @paymentService.isPaymentParticipant(#id)")
    public ResponseEntity<PaymentDTO> update(@PathVariable Long id, @RequestBody PaymentDTO dto) {
        return ResponseEntity.ok(paymentService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        paymentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}