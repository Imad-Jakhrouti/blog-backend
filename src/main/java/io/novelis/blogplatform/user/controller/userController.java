package io.novelis.blogplatform.user.controller;


import io.novelis.blogplatform.common.consts.ApiConstants;
import io.novelis.blogplatform.user.dto.UpdateProfileRequest;
import io.novelis.blogplatform.user.dto.UserResponse;
import io.novelis.blogplatform.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping(ApiConstants.USERS)
public class userController {

    private final UserService userService;

    @GetMapping("/me")
    public UserResponse getCurrentUser() {
        return userService.getCurrentUser();
    }

    @PutMapping("/me")
    public UserResponse updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return userService.updateProfile(request);
    }


}
