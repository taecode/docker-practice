package com.example.demo;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
public class CustomOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomOAuth2UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @SuppressWarnings("unchecked")
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        DefaultOAuth2UserService delegate = new DefaultOAuth2UserService();
        OAuth2User oauth2User = delegate.loadUser(userRequest);

        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        Map<String, Object> attributes = oauth2User.getAttributes();

        String providerId;
        String email;
        String name;

        switch (registrationId) {
            case "google":
                providerId = (String) attributes.get("sub");
                email = (String) attributes.get("email");
                name = (String) attributes.get("name");
                break;
            case "kakao":
                providerId = String.valueOf(attributes.get("id"));
                Map<String, Object> kakaoAccount = (Map<String, Object>) attributes.get("kakao_account");
                email = kakaoAccount != null ? (String) kakaoAccount.get("email") : null;
                Map<String, Object> profile = kakaoAccount != null ? (Map<String, Object>) kakaoAccount.get("profile") : null;
                name = profile != null ? (String) profile.get("nickname") : "kakao_" + providerId;
                break;
            case "naver":
                Map<String, Object> naverResponse = (Map<String, Object>) attributes.get("response");
                providerId = (String) naverResponse.get("id");
                email = (String) naverResponse.get("email");
                name = (String) naverResponse.get("name");
                break;
            default:
                throw new OAuth2AuthenticationException("unknown-provider");
        }

        String provider = registrationId.toUpperCase();

        User user = userRepository.findByProviderAndProviderId(provider, providerId)
                .orElseGet(() -> createOrLinkUser(provider, providerId, email, name, registrationId));

        if (user.isLocked()) {
            throw new OAuth2AuthenticationException(new OAuth2Error("account_locked"), "잠긴 계정입니다.");
        }

        return new CustomOAuth2User(user.getId(), user.getUsername(), user.getRole(), attributes);
    }

    private User createOrLinkUser(String provider, String providerId, String email, String name, String registrationId) {
        // Try linking by email if possible
        if (email != null) {
            Optional<User> byEmail = userRepository.findByEmail(email);
            if (byEmail.isPresent()) {
                User existing = byEmail.get();
                existing.setProvider(provider);
                existing.setProviderId(providerId);
                return userRepository.save(existing);
            }
        }
        // Create new user
        User newUser = new User();
        newUser.setProvider(provider);
        newUser.setProviderId(providerId);
        newUser.setEmail(email != null ? email : providerId + "@" + registrationId + ".local");
        String baseUsername = name != null ? name.replaceAll("[^a-zA-Z0-9가-힣_]", "_") : registrationId + "_" + providerId;
        newUser.setUsername(ensureUniqueUsername(baseUsername));
        newUser.setPassword("");
        newUser.setRole("USER");
        return userRepository.save(newUser);
    }

    private String ensureUniqueUsername(String base) {
        if (!userRepository.existsByUsername(base)) return base;
        int i = 1;
        while (userRepository.existsByUsername(base + i)) i++;
        return base + i;
    }
}
