package com.session20_bai2.repository;

import com.session20_bai2.entity.TokenSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TokenSessionRepository extends JpaRepository<TokenSession, Long> {
    Optional<TokenSession> findByRefreshTokenValue(String refreshTokenValue);
    List<TokenSession> findByAccount_Id(Long accountId);
}
