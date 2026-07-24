package org.example.errand.service.support;

import org.example.errand.common.BizException;
import org.example.errand.common.ErrorCode;
import org.springframework.stereotype.Component;

@Component
public class AccessPolicyService {

    public void ensurePublisherAccess(String role) {
        if (!"STUDENT".equalsIgnoreCase(role) && !"RUNNER".equalsIgnoreCase(role)) {
            throw new BizException(ErrorCode.FORBIDDEN, "FORBIDDEN_PUBLISHER_ACCESS");
        }
    }

    public void ensureStudentAccess(String role) {
        if (!"STUDENT".equalsIgnoreCase(role)) {
            throw new BizException(ErrorCode.FORBIDDEN, "FORBIDDEN_STUDENT_ACCESS");
        }
    }

    public void ensureRunnerAccess(String role) {
        if (!"RUNNER".equalsIgnoreCase(role)) {
            throw new BizException(ErrorCode.FORBIDDEN, "FORBIDDEN_RUNNER_ACCESS");
        }
    }

    public void ensureAdminAccess(String role) {
        if (!"ADMIN".equalsIgnoreCase(role) && !"SUPER_ADMIN".equalsIgnoreCase(role)) {
            throw new BizException(ErrorCode.FORBIDDEN, "FORBIDDEN_ADMIN_ACCESS");
        }
    }

    public void ensureSuperAdminAccess(String role) {
        if (!"SUPER_ADMIN".equalsIgnoreCase(role)) {
            throw new BizException(ErrorCode.FORBIDDEN, "FORBIDDEN_SUPER_ADMIN_ACCESS");
        }
    }
}
