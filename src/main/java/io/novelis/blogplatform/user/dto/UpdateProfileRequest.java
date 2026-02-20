package io.novelis.blogplatform.user.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(

        @Size(max = 100)
        String firstName,

        @Size(max = 100)
        String lastName,

        @Size(max = 500)
        String bio,

        @Pattern(
                regexp = "^(http|https)://.*$",
                message = "Avatar must be a valid URL"
        )
        String avatarUrl

) {}