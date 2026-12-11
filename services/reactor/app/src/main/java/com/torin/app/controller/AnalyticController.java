package com.torin.app.controller;

import java.time.Duration;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.torin.analytic.service.AnalyticService;
import com.torin.core.dto.ActivityLeadersDto;
import com.torin.core.dto.AudienceQualityDto;
import com.torin.core.dto.BaseAnanlyticUserDto;
import com.torin.core.dto.BaseMetricsDto;
import com.torin.core.dto.EngagementFunnelDto;
import com.torin.core.dto.UserChangedDto;
import com.torin.core.dto.WordGroupAllChangedDto;
import com.torin.postgres.service.UserChangedService;
import com.torin.postgres.service.WordGroupAllChangedService;
import com.torin.redis.service.CacheService;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticController {
    @Autowired
    private WordGroupAllChangedService wordGroupAllChangedService;
    @Autowired
    private UserChangedService userChangedService;
    @Autowired
    private AnalyticService analyticService;

    @Autowired
    private CacheService cacheService;

    @GetMapping("/base-metrics")
    public Mono<BaseMetricsDto> getBaseMetrics(
            @RequestParam("from") Instant from,
            @RequestParam("to") Instant to,
            @RequestParam("id_group") Long idGroup) {
        String key = "reactor:base-metrics:%d:%s:%s".formatted(idGroup, from, to);
        return cacheService.getOrCompute(key, BaseMetricsDto.class, Duration.ofDays(1),
                () -> analyticService.getBaseMetricsAnalytic(idGroup, from, to));
    }

    @GetMapping("/engagement-funnel")
    public Mono<EngagementFunnelDto> getEngagementFunnel(
            @RequestParam("from") Instant from,
            @RequestParam("to") Instant to,
            @RequestParam("id_group") Long idGroup) {
        String key = "reactor:engagement-funnel:%d:%s:%s".formatted(idGroup, from, to);
        return cacheService.getOrCompute(key, EngagementFunnelDto.class, Duration.ofDays(1),
                () -> analyticService.getEngagementFunnelAnalytic(idGroup, from, to));
    }

    @GetMapping("/audience-quality")
    public Mono<AudienceQualityDto> getAudienceQuality(
            @RequestParam("from") Instant from,
            @RequestParam("to") Instant to,
            @RequestParam("id_group") Long idGroup) {
        String key = "reactor:audience-quality:%d:%s:%s".formatted(idGroup, from, to);
        return cacheService.getOrCompute(key, AudienceQualityDto.class, Duration.ofDays(1),
                () -> analyticService.getAudienceQuality(idGroup, from, to));
    }

    @GetMapping("/activity-leaders")
    public Mono<ActivityLeadersDto> getActivityLeaders(
            @RequestParam("from") Instant from,
            @RequestParam("to") Instant to,
            @RequestParam("id_group") Long idGroup) {
        String key = "reactor:activity-leaders:%d:%s:%s".formatted(idGroup, from, to);
        return cacheService.getOrCompute(key, ActivityLeadersDto.class, Duration.ofDays(1),
                () -> analyticService.getActivityLeaders(idGroup, from, to));
    }

    @GetMapping("/base-analytic-user")
    public Mono<BaseAnanlyticUserDto> getBaseAnalyticUser(
            @RequestParam("from") Instant from,
            @RequestParam("to") Instant to,
            @RequestParam(name = "id_user", required = true) Long idUser) {
        String key = "reactor:base-analytic-user:%d:%s:%s".formatted(idUser, from, to);
        return cacheService.getOrCompute(key, BaseAnanlyticUserDto.class, Duration.ofDays(1),
                () -> analyticService.getBaseAnalyticUser(idUser, from, to));
    }

    @GetMapping("/user-changed")
    public Flux<UserChangedDto> getUserChanged(
            @RequestParam(name = "from", required = false) Instant from,
            @RequestParam(name = "to", required = false) Instant to,
            @RequestParam(name = "id_user", required = true) Long idUser) {
        if (from == null && to == null) {
            String key = "reactor:user-changed-all:%d".formatted(idUser);
            return cacheService.getOrComputeFlux(key, UserChangedDto.class, Duration.ofHours(12),
                    () -> userChangedService.findAll(idUser));
        } else {
            String key = "reactor:user-changed:%d:%s:%s".formatted(idUser, from, to);
            return cacheService.getOrComputeFlux(key, UserChangedDto.class, Duration.ofHours(12),
                    () -> userChangedService.findAllBetweenUpdatedAt(idUser, from, to));
        }
    }

    @GetMapping("/word-group-all-changed")
    public Flux<WordGroupAllChangedDto> getWordGroupAllChanged(
            @RequestParam(name = "from", required = false) Instant from,
            @RequestParam(name = "to", required = false) Instant to,
            @RequestParam(name = "id_group", required = true) Long idGroup) {
        if (from == null && to == null) {
            String key = "reactor:group-changed-all:%d".formatted(idGroup);
            return cacheService.getOrComputeFlux(key, WordGroupAllChangedDto.class, Duration.ofHours(12),
                    () -> wordGroupAllChangedService.findAll(idGroup));
        } else {
            String key = "reactor:group-changed:%d:%s:%s".formatted(idGroup, from, to);
            return cacheService.getOrComputeFlux(key, WordGroupAllChangedDto.class, Duration.ofHours(12),
                    () -> wordGroupAllChangedService.findAllBetweenDate(idGroup, from, to));
        }
    }
}
