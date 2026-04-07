package org.yassine.project_pfe.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.yassine.project_pfe.DTO.PaymentDTO;
import org.yassine.project_pfe.Entities.Lease;
import org.yassine.project_pfe.Entities.Payment;
import org.yassine.project_pfe.Entities.User;
import org.yassine.project_pfe.Repositories.LeaseRepository;
import org.yassine.project_pfe.Repositories.PaymentRepository;
import org.yassine.project_pfe.Repositories.UserRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final LeaseRepository leaseRepository;
    private final UserRepository userRepository;

    public List<PaymentDTO> getAll() {
        return paymentRepository.findAll().stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    public PaymentDTO getById(Long id) {
        return toDTO(findById(id));
    }

    public PaymentDTO getByLease(Long leaseId) {
        Lease lease = leaseRepository.findById(leaseId)
                .orElseThrow(() -> new RuntimeException("Lease not found"));
        return paymentRepository.findByLease(lease)
                .map(this::toDTO)
                .orElseThrow(() -> new RuntimeException("Payment not found for lease: " + leaseId));
    }

    public List<PaymentDTO> getByState(String state) {
        return paymentRepository.findByState(state).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    public List<PaymentDTO> getByType(String type) {
        return paymentRepository.findByType(type).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    public PaymentDTO create(PaymentDTO dto) {
        Lease lease = leaseRepository.findById(dto.getLeaseId())
                .orElseThrow(() -> new RuntimeException("Lease not found"));
        Payment payment = new Payment();
        payment.setType(dto.getType());
        payment.setProof(dto.getProof());
        payment.setState(dto.getState());
        payment.setLease(lease);
        return toDTO(paymentRepository.save(payment));
    }

    public PaymentDTO update(Long id, PaymentDTO dto) {
        Payment existing = findById(id);
        existing.setType(dto.getType());
        existing.setProof(dto.getProof());
        existing.setState(dto.getState());
        return toDTO(paymentRepository.save(existing));
    }

    public void delete(Long id) {
        paymentRepository.deleteById(id);
    }

    private Payment findById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found with id: " + id));
    }

    private PaymentDTO toDTO(Payment payment) {
        return new PaymentDTO(
                payment.getId(),
                payment.getType(),
                payment.getProof(),
                payment.getState(),
                payment.getLease().getId()
        );
    }

    public boolean isPaymentParticipant(Long paymentId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        String currentUserEmail = authentication.getName();
        User currentUser = userRepository.findByEmail(currentUserEmail).orElse(null);
        if (currentUser == null) {
            return false;
        }
        Payment payment = paymentRepository.findById(paymentId).orElse(null);
        if (payment == null || payment.getLease() == null) {
            return false;
        }
        Lease lease = payment.getLease();
        return currentUser.getId().equals(lease.getTenant().getId()) ||
               currentUser.getId().equals(lease.getOwner().getId());
    }
}