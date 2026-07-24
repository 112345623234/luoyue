package org.example.errand.service.support;

import org.example.errand.common.BizException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class AccessPolicyServiceTest {

    private final AccessPolicyService service = new AccessPolicyService();

    @Test
    void ensurePublisherAccess_shouldPassForStudent() {
        service.ensurePublisherAccess("STUDENT");
    }

    @Test
    void ensurePublisherAccess_shouldFailForRunner() {
        Assertions.assertThrows(BizException.class, () -> service.ensurePublisherAccess("RUNNER"));
    }

    @Test
    void ensureRunnerAccess_shouldPassForRunner() {
        service.ensureRunnerAccess("RUNNER");
    }

    @Test
    void ensureRunnerAccess_shouldFailForStudent() {
        Assertions.assertThrows(BizException.class, () -> service.ensureRunnerAccess("STUDENT"));
    }
}
