package io.novelis.blogplatform.common.security;


import io.novelis.blogplatform.user.entity.Role;
import io.novelis.blogplatform.user.entity.User;
import io.novelis.blogplatform.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Objects;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class AuthenticatedUserService {

    private final UserRepository userRepository;

    public Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    public String getUserId() {
        return getJwt().getSubject();
    }

    public String getEmail() {
        return getJwt().getClaim("email");
    }

    public String getUsername() {
        return getJwt().getClaim("preferred_username");
    }

    public String getFirstName() {
        return getJwt().getClaim("given_name");
    }

    public String getLastName() {
        return getJwt().getClaim("family_name");
    }



    public User getCurrentUser() {

        String keycloakId = getUserId();
        String username = getUsername();
        String email = getEmail();
        String firstName = getFirstName();
        String lastName = getLastName();
        Role role = extractBusinessRole();

        return userRepository.findByKeycloakId(keycloakId)
                .map(user -> updateUserIfNeeded(user, username, email, firstName, lastName, role))
                .orElseGet(() -> createUser(keycloakId, username, email, firstName, lastName, role));
    }

    public Collection<String> getRoles() {
        return getAuthentication().getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
    }

    public boolean hasRole(String role) {
        return getRoles().contains("ROLE_" + role.toUpperCase());
    }

    private Role extractBusinessRole() {

        return getRoles().stream()

                .filter(role ->
                        role.equals("ROLE_ADMIN") ||
                                role.equals("ROLE_AUTHOR") ||
                                role.equals("ROLE_USER")
                )

                .findFirst()

                .map(role -> Role.valueOf(role.replace("ROLE_", "")))

                .orElse(Role.USER);
    }

    private User createUser(
            String keycloakId,
            String username,
            String email,
            String firstName,
            String lastName,
            Role role
    ) {

        User user = User.builder()
                .keycloakId(keycloakId)
                .username(username)
                .email(email)
                .firstName(firstName)
                .lastName(lastName)
                .role(role)
                .build();

        return userRepository.save(user);
    }

    private User updateUserIfNeeded(
            User user,
            String username,
            String email,
            String firstName,
            String lastName,
            Role role
    ) {

        boolean changed = false;

        if (!user.getUsername().equals(username)) {
            user.setUsername(username);
            changed = true;
        }

        if (!user.getEmail().equals(email)) {
            user.setEmail(email);
            changed = true;
        }

        if (!Objects.equals(user.getFirstName(), firstName)) {
            user.setFirstName(firstName);
            changed = true;
        }

        if (!Objects.equals(user.getLastName(), lastName)) {
            user.setLastName(lastName);
            changed = true;
        }

        if (user.getRole() != role) {
            user.setRole(role);
            changed = true;
        }

        return changed ? userRepository.save(user) : user;
    }


    private Jwt getJwt() {
        Authentication authentication = getAuthentication();
        if (authentication == null) {
            throw new IllegalStateException("No authentication found in SecurityContext");
        }
        return (Jwt) authentication.getPrincipal();
    }

}
