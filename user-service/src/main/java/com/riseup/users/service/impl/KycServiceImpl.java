package com.riseup.users.service.impl;

import com.riseup.users.domain.User;
import com.riseup.users.domain.UserKyc;
import com.riseup.users.dto.UserKycRequest;
import com.riseup.users.dto.UserKycResponse;
import com.riseup.users.repository.UserKycRepository;
import com.riseup.users.service.KycService;
import com.riseup.users.service.OutboxService;
import com.riseup.backend.kafka.event.UserKycUpdatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class KycServiceImpl implements KycService {

    private final UserKycRepository repository;
    private final OutboxService outboxService;

    @Override
    @Transactional(readOnly = true)
    public UserKycResponse getKycStatus(User user) {
        return repository.findByUserId(user.getId())
                .map(this::mapToResponse)
                .orElse(new UserKycResponse(user.getId(), "N/A", "N/A", "NOT_INITIATED", null));
    }

    @Override
    public UserKycResponse initiateKyc(User user, UserKycRequest request) {
        UserKyc kyc = repository.findByUserId(user.getId())
                .orElseGet(() -> UserKyc.builder().user(user).build());

        // Document ID is securely stored as a reference hash or masked string, never raw PAN/Aadhaar details
        String secureDocId = "SEC-DOC-" + UUID.randomUUID().toString().substring(0, 8);
        kyc.setDocumentId(secureDocId);
        kyc.setProviderReference("PROV-REF-" + UUID.randomUUID().toString().substring(0, 8));
        kyc.setVerificationStatus("APPROVED");
        kyc.setVerifiedAt(Instant.now());

        UserKyc saved = repository.save(kyc);

        // Publish replication update to Kafka outbox
        UserKycUpdatedEvent event = UserKycUpdatedEvent.builder()
                .userId(user.getId())
                .verificationStatus(saved.getVerificationStatus())
                .providerReference(saved.getProviderReference())
                .verifiedAt(saved.getVerifiedAt())
                .build();

        outboxService.saveEvent("USER_KYC", user.getId().toString(), "user.kyc.updated", event);

        return mapToResponse(saved);
    }

    private UserKycResponse mapToResponse(UserKyc kyc) {
        return new UserKycResponse(
                kyc.getUser().getId(),
                kyc.getDocumentId(),
                kyc.getProviderReference(),
                kyc.getVerificationStatus(),
                kyc.getVerifiedAt()
        );
    }
}
