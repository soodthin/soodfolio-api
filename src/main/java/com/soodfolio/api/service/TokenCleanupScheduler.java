package com.soodfolio.api.service;

import com.soodfolio.api.repository.PasswordResetTokenRepository;
import com.soodfolio.api.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
@RequiredArgsConstructor
@Slf4j
public class TokenCleanupScheduler {

    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;

    @Scheduled(cron = "0 0 3 * * *")
    @Transactional
    public void purgeExpiredAndRevokedTokens() {
        Instant now = Instant.now();
        int deletedRefreshTokens = refreshTokenRepository.deleteExpiredOrRevoked(now);
        int deletedResetTokens = passwordResetTokenRepository.deleteExpiredOrUsed(now);
        log.info("Token cleanup completed: purged {} refresh tokens and {} password reset tokens",
                deletedRefreshTokens, deletedResetTokens);
    }
}
