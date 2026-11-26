package com.soodfolio.api.repository;

import com.soodfolio.api.entity.ShareLinkTelemetry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ShareLinkTelemetryRepository extends JpaRepository<ShareLinkTelemetry, UUID> {

    interface SlideTelemetryAggregate {
        String getSlideKey();
        Long getTotalDwellSeconds();
        Long getViewCount();
    }

    interface DeviceTelemetryAggregate {
        String getDeviceType();
        Long getViewCount();
    }

    List<ShareLinkTelemetry> findByShareLinkId(UUID shareLinkId);

    List<ShareLinkTelemetry> findByShareLinkIdOrderByCreatedAtDesc(UUID shareLinkId);

    Optional<ShareLinkTelemetry> findTopByShareLinkIdOrderByCreatedAtDesc(UUID shareLinkId);

    @Query("""
            SELECT t.slideKey AS slideKey,
                   COALESCE(SUM(t.dwellSeconds), 0) AS totalDwellSeconds,
                   COUNT(t) AS viewCount
            FROM ShareLinkTelemetry t
            WHERE t.shareLink.id = :shareLinkId
            GROUP BY t.slideKey
            ORDER BY SUM(t.dwellSeconds) DESC
            """)
    List<SlideTelemetryAggregate> aggregateBySlideKey(@Param("shareLinkId") UUID shareLinkId);

    @Query("""
            SELECT COALESCE(t.deviceType, 'UNKNOWN') AS deviceType,
                   COUNT(t) AS viewCount
            FROM ShareLinkTelemetry t
            WHERE t.shareLink.id = :shareLinkId
            GROUP BY COALESCE(t.deviceType, 'UNKNOWN')
            """)
    List<DeviceTelemetryAggregate> aggregateByDeviceType(@Param("shareLinkId") UUID shareLinkId);
}
