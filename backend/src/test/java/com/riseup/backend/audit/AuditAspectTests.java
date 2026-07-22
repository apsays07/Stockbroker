package com.riseup.backend.audit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.backend.audit.annotation.Audit;
import com.riseup.backend.audit.aspect.AuditAspect;
import com.riseup.backend.audit.domain.AuditActionType;
import com.riseup.backend.audit.domain.AuditModule;
import com.riseup.backend.audit.domain.ExecutionCategory;
import com.riseup.backend.audit.service.AuditService;
import com.riseup.backend.auth.repository.UserRepository;
import com.riseup.backend.auth.util.UserAgentParser;
import com.riseup.backend.auth.dto.response.DeviceInfoResponse;
import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

public class AuditAspectTests {

    @Test
    public void testAuditMethodSuccess() throws Throwable {
        AuditService auditService = Mockito.mock(AuditService.class);
        UserRepository userRepository = Mockito.mock(UserRepository.class);
        UserAgentParser userAgentParser = Mockito.mock(UserAgentParser.class);
        ObjectMapper objectMapper = new ObjectMapper();

        Mockito.when(userAgentParser.parse(any())).thenReturn(new DeviceInfoResponse("Desktop", "Chrome", "Windows", "Mozilla/5.0"));

        AuditAspect aspect = new AuditAspect(auditService, userRepository, userAgentParser, objectMapper);

        ProceedingJoinPoint joinPoint = Mockito.mock(ProceedingJoinPoint.class);
        Audit audit = Mockito.mock(Audit.class);
        Mockito.when(audit.action()).thenReturn(AuditActionType.LOGIN);
        Mockito.when(audit.description()).thenReturn("User Login");
        Mockito.when(audit.entity()).thenReturn("USER");

        Mockito.when(joinPoint.proceed()).thenReturn("SUCCESS");
        Mockito.when(joinPoint.getArgs()).thenReturn(new Object[]{});

        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/auth/login");
        request.setRemoteAddr("192.168.1.1");
        request.addHeader("User-Agent", "Mozilla/5.0");
        MockHttpServletResponse response = new MockHttpServletResponse();
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request, response));

        aspect.auditMethod(joinPoint, audit);

        verify(auditService).logSuccess(
                any(),
                eq(AuditActionType.LOGIN),
                eq("User Login"),
                eq("192.168.1.1"),
                eq("Chrome"),
                eq("Windows"),
                eq("Desktop"),
                any(),
                eq("/api/auth/login"),
                eq("POST"),
                anyLong(),
                any(ExecutionCategory.class),
                eq("USER"),
                any(),
                any(),
                any(),
                eq(200),
                eq(AuditModule.AUTH)
        );

        RequestContextHolder.resetRequestAttributes();
    }
}
