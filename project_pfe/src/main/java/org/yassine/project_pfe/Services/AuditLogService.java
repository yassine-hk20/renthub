package org.yassine.project_pfe.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.yassine.project_pfe.DTO.AuditLogDTO;
import org.yassine.project_pfe.Entities.AuditLog;
import org.yassine.project_pfe.Entities.User;
import org.yassine.project_pfe.Repositories.AuditLogRepository;
import org.yassine.project_pfe.Repositories.UserRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    public void logAction(User user, String action, String description, String entityType, Long entityId) {
        AuditLog log = new AuditLog();
        log.setUser(user);
        log.setAction(action);
        log.setDescription(description);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        auditLogRepository.save(log);
    }

    public void logAction(Long userId, String action, String description, String entityType, Long entityId) {
        User user = userRepository.findById(userId).orElse(null);
        logAction(user, action, description, entityType, entityId);
    }

    public List<AuditLog> getLogsByUser(Long userId) {
        return auditLogRepository.findByUserIdOrderByTimestampDesc(userId);
    }

    public List<AuditLog> getAllLogs() {
        return auditLogRepository.findAllByOrderByTimestampDesc();
    }

    public List<AuditLogDTO> getLogsByUserDTO(Long userId) {
        return auditLogRepository.findByUserIdOrderByTimestampDesc(userId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<AuditLogDTO> getAllLogsDTO() {
        return auditLogRepository.findAllByOrderByTimestampDesc().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public AuditLogDTO toDTO(AuditLog log) {
        AuditLogDTO dto = new AuditLogDTO();
        dto.setId(log.getId());
        dto.setAction(log.getAction());
        dto.setDescription(log.getDescription());
        dto.setEntityType(log.getEntityType());
        dto.setEntityId(log.getEntityId());
        dto.setTimestamp(log.getTimestamp());
        dto.setIpAddress(log.getIpAddress());
        if (log.getUser() != null) {
            dto.setUserId(log.getUser().getId());
            dto.setUserFirstName(log.getUser().getFirstName());
            dto.setUserLastName(log.getUser().getLastName());
            dto.setUserEmail(log.getUser().getEmail());
        }
        return dto;
    }
}
