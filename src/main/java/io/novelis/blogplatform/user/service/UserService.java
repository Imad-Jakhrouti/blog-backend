package io.novelis.blogplatform.user.service;


import io.novelis.blogplatform.common.security.AuthenticatedUserService;
import io.novelis.blogplatform.user.dto.UpdateProfileRequest;
import io.novelis.blogplatform.user.dto.UserResponse;
import io.novelis.blogplatform.user.entity.User;
import io.novelis.blogplatform.user.mapper.UserMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

@Service
@RequiredArgsConstructor
public class UserService {

    private final AuthenticatedUserService authenticatedUserService;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser() {

        User user = authenticatedUserService.getCurrentUser();

        return userMapper.toResponse(user);
    }

    @Transactional
    public UserResponse updateProfile( UpdateProfileRequest request) {
        User user = authenticatedUserService.getCurrentUser();

        if (request.firstName() != null) {
            user.setFirstName(request.firstName());
        }

        if (request.lastName() != null) {
            user.setLastName(request.lastName());
        }

        if (request.bio() != null) {
            user.setBio(request.bio());
        }

        if (request.avatarUrl() != null) {
            user.setAvatarUrl(request.avatarUrl());
        }

        return userMapper.toResponse(user);
    }
}
