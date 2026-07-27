package com.riseup.users.service;

import com.riseup.users.domain.User;
import com.riseup.users.dto.UserKycRequest;
import com.riseup.users.dto.UserKycResponse;

public interface KycService {
    UserKycResponse getKycStatus(User user);
    UserKycResponse initiateKyc(User user, UserKycRequest request);
}
