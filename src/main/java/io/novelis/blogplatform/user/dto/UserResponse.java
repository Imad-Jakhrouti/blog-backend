package io.novelis.blogplatform.user.dto;

import io.novelis.blogplatform.user.entity.Role;

public record UserResponse(

        Long id,
        String keycloakId,
        String username,
        String email,
        String firstName,
        String lastName,
        String bio,
        String avatarUrl,
        Role role

) {}
