package bank.auditlog;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditLogService {
    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    // Suspends outer transaction, opens a new one, and commits immediately on
    // return
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(Long accountId, String action, String details) {
        auditLogRepository.save(new AuditLog(accountId, action, details));
    }
}
