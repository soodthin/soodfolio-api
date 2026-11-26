package com.soodfolio.api.service;

import com.soodfolio.api.repository.PasswordResetTokenRepository;
import com.soodfolio.api.repository.RefreshTokenRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TokenCleanupSchedulerTest {

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @InjectMocks
    private TokenCleanupScheduler scheduler;

    @Test
    @DisplayName("purgeExpiredAndRevokedTokens should invoke bulk delete queries on both token repositories")
    void shouldPurgeExpiredAndRevokedTokens() {
        when(refreshTokenRepository.deleteExpiredOrRevoked(any(Instant.class))).thenReturn(3);
        when(passwordResetTokenRepository.deleteExpiredOrUsed(any(Instant.class))).thenReturn(2);

        scheduler.purgeExpiredAndRevokedTokens();

        verify(refreshTokenRepository).deleteExpiredOrRevoked(any(Instant.class));
        verify(passwordResetTokenRepository).deleteExpiredOrUsed(any(Instant.class));
    }
}
