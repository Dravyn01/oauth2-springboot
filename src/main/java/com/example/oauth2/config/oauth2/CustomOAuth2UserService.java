package com.example.oauth2.config.oauth2;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.oauth2.entity.User;
import com.example.oauth2.repository.UserRepository;

import lombok. AllArgsConstructor;

@Service
@AllArgsConstructor
public class CustomOAuth2UserService extends OidcUserService {
    /*
     * หลัง login ผ่าน provider เสร็จ provider จะส่ง access_token มา จากนั้นเราจะ custom ให้ save ลง db
     */

    private final UserRepository userRepository;
    private final Logger log = LoggerFactory.getLogger(CustomOAuth2UserService.class);

    @Override
    @Transactional
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser user = super.loadUser(userRequest);
        Map<String, Object> attributes = user.getAttributes();

        log.info("OAuth2User: {}", user);

        User savedUser = new User();
        savedUser.setUsername((String) attributes.get("name"));
        savedUser.setEmail((String) attributes.get("email"));
        savedUser.setEmailVerified((Boolean) attributes.get("email_verified"));

        // ถ้ามี user นี้ใน db แล้วไม่ต้องทำอะไร ถ้าไม่มีให้ save
        userRepository.findByEmail((String) attributes.get("email")).orElseGet(() -> userRepository.save(savedUser));

        return user;
    }
}