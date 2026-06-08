package com.it211_ss20_03.repository;

import com.it211_ss20_03.entity.AppUser;
import com.it211_ss20_03.entity.UserToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserTokenRepository extends JpaRepository<UserToken, Long> {

    Optional<UserToken> findByRefreshTokenAndIsRevokedFalseAndIsExpiredFalse(String refreshToken);

    Optional<UserToken> findByAccessTokenAndIsRevokedFalseAndIsExpiredFalse(String accessToken);

    List<UserToken> findAllByUserAndIsRevokedFalseAndIsExpiredFalse(AppUser user);
}