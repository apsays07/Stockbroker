package com.riseup.users.service;

import com.riseup.users.domain.User;
import com.riseup.users.dto.UserProfileRequest;
import com.riseup.users.dto.UserProfileResponse;

public interface UserProfileService {
    UserProfileResponse getProfile(User user);
    UserProfileResponse updateProfile(User user, UserProfileRequest request);
    UserProfileResponse uploadAvatar(User user, org.springframework.web.multipart.MultipartFile file);
}
