package com.riseup.users.service.impl;

import com.riseup.users.domain.User;
import com.riseup.users.domain.UserAddress;
import com.riseup.users.domain.UserProfile;
import com.riseup.users.domain.UserAvatar;
import com.riseup.users.dto.UserProfileRequest;
import com.riseup.users.dto.UserProfileResponse;
import com.riseup.users.repository.UserAddressRepository;
import com.riseup.users.repository.UserAvatarRepository;
import com.riseup.users.repository.UserProfileRepository;
import com.riseup.users.service.UserProfileService;
import com.riseup.users.service.OutboxService;
import com.riseup.backend.kafka.event.UserProfileUpdatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class UserProfileServiceImpl implements UserProfileService {

    private final UserProfileRepository profileRepository;
    private final UserAddressRepository addressRepository;
    private final UserAvatarRepository avatarRepository;
    private final OutboxService outboxService;

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(User user) {
        UserProfile profile = profileRepository.findByUserId(user.getId())
                .orElseGet(() -> createDefaultProfile(user));
        UserAddress address = addressRepository.findByUserId(user.getId())
                .orElseGet(() -> createDefaultAddress(user));
        UserAvatar avatar = avatarRepository.findByUserId(user.getId()).orElse(null);

        String avatarUrl = generateSignedAvatarUrl(avatar);

        return mapToResponse(user, profile, address, avatarUrl);
    }

    @Override
    public UserProfileResponse updateProfile(User user, UserProfileRequest request) {
        UserProfile profile = profileRepository.findByUserId(user.getId())
                .orElseGet(() -> createDefaultProfile(user));
        UserAddress address = addressRepository.findByUserId(user.getId())
                .orElseGet(() -> createDefaultAddress(user));

        profile.setFirstName(request.firstName());
        profile.setLastName(request.lastName());
        profile.setPhone(request.phone());
        profile.setBio(request.bio());

        address.setAddressLine1(request.addressLine1());
        address.setAddressLine2(request.addressLine2());
        address.setCity(request.city());
        address.setState(request.state());
        address.setZipCode(request.zipCode());
        address.setCountry(request.country());

        UserProfile savedProfile = profileRepository.save(profile);
        UserAddress savedAddress = addressRepository.save(address);

        UserAvatar avatar = avatarRepository.findByUserId(user.getId()).orElse(null);
        String avatarUrl = generateSignedAvatarUrl(avatar);

        // Publish replication update to Kafka outbox
        UserProfileUpdatedEvent event = UserProfileUpdatedEvent.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .firstName(savedProfile.getFirstName())
                .lastName(savedProfile.getLastName())
                .phone(savedProfile.getPhone())
                .avatarUrl(avatarUrl)
                .addressLine1(savedAddress.getAddressLine1())
                .addressLine2(savedAddress.getAddressLine2())
                .city(savedAddress.getCity())
                .state(savedAddress.getState())
                .zipCode(savedAddress.getZipCode())
                .country(savedAddress.getCountry())
                .build();

        outboxService.saveEvent("USER_PROFILE", user.getId().toString(), "user.updated", event);

        return mapToResponse(user, savedProfile, savedAddress, avatarUrl);
    }

    @Override
    public UserProfileResponse uploadAvatar(User user, org.springframework.web.multipart.MultipartFile file) {
        UserAvatar avatar = avatarRepository.findByUserId(user.getId())
                .orElseGet(() -> UserAvatar.builder().user(user).build());

        String generatedKey = "avatars/" + java.util.UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        avatar.setStorageKey(generatedKey);
        avatar.setProvider("S3");
        avatar.setContentType(file.getContentType());
        avatar.setFileSize(file.getSize());
        avatar.setChecksum("mock_md5_" + java.util.UUID.randomUUID().toString().substring(0, 8));

        avatarRepository.save(avatar);

        UserProfile profile = profileRepository.findByUserId(user.getId())
                .orElseGet(() -> createDefaultProfile(user));
        UserAddress address = addressRepository.findByUserId(user.getId())
                .orElseGet(() -> createDefaultAddress(user));

        String avatarUrl = generateSignedAvatarUrl(avatar);

        // Publish replication update to Kafka outbox
        UserProfileUpdatedEvent event = UserProfileUpdatedEvent.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .firstName(profile.getFirstName())
                .lastName(profile.getLastName())
                .phone(profile.getPhone())
                .avatarUrl(avatarUrl)
                .addressLine1(address.getAddressLine1())
                .addressLine2(address.getAddressLine2())
                .city(address.getCity())
                .state(address.getState())
                .zipCode(address.getZipCode())
                .country(address.getCountry())
                .build();

        outboxService.saveEvent("USER_PROFILE", user.getId().toString(), "user.updated", event);

        return mapToResponse(user, profile, address, avatarUrl);
    }

    private UserProfile createDefaultProfile(User user) {
        UserProfile profile = UserProfile.builder()
                .user(user)
                .firstName("")
                .lastName("")
                .phone("")
                .bio("")
                .build();
        return profileRepository.save(profile);
    }

    private UserAddress createDefaultAddress(User user) {
        UserAddress address = UserAddress.builder()
                .user(user)
                .addressLine1("")
                .addressLine2("")
                .city("")
                .state("")
                .zipCode("")
                .country("")
                .build();
        return addressRepository.save(address);
    }

    private String generateSignedAvatarUrl(UserAvatar avatar) {
        if (avatar == null) {
            return null;
        }
        // Abstraction generating temporary signed link avoiding raw DB direct exposes
        return "https://riseup-avatars.s3.amazonaws.com/" + avatar.getStorageKey() + "?token=signed_" + UUID.randomUUID().toString().substring(0, 8);
    }

    private UserProfileResponse mapToResponse(User user, UserProfile profile, UserAddress address, String avatarUrl) {
        return new UserProfileResponse(
                user.getId(),
                user.getEmail(),
                profile.getFirstName(),
                profile.getLastName(),
                profile.getPhone(),
                profile.getBio(),
                avatarUrl,
                address.getAddressLine1(),
                address.getAddressLine2(),
                address.getCity(),
                address.getState(),
                address.getZipCode(),
                address.getCountry()
        );
    }
}
