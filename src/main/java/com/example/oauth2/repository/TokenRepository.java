package com.example.oauth2.repository;

import com.example.oauth2.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TokenRepository extends JpaRepository<RefreshToken, Long> {
    List<RefreshToken> findAllByUserIdAndDeviceId(Long userId, String deviceId);

    List<RefreshToken> findAllByUserId(Long userId);

    RefreshToken findByRefreshToken(String refreshToken);
    
    Optional<RefreshToken> findByRefreshTokenAndRevokedFalse(String refreshToken);
}
