package com.glance.glanceraid.capture;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1")
public class CaptureController {
    /**
     * @deprecated 클릭 대상은 몬스터 종류가 아니라 spawn이라서 {@link #clickBySpawnId(Long, Long)}로 대체 예정
     */
    @Deprecated
    @PostMapping("/monsters/{monsterId}/click")
    public Map<String, Object> click(@PathVariable Long monsterId) {

        log.info("클릭 수신!!! monsterId={}", monsterId);

        return Map.of(
                "monsterId", monsterId,
                "result", "RECEIVED",
                "receivedAt", Instant.now().toString());
    }

    @PostMapping("/spawns/{spawnId}/click")
    public Map<String, Object> clickBySpawnId(@PathVariable Long spawnId,@RequestHeader("X-Member-Id") Long memberId) {
        log.info("클릭 수신: spawnId={}, memberId={}", spawnId, memberId);
        return Map.of(
                "spawnId", spawnId,
                "memberId", memberId,
                "result", "RECEIVED",
                "receivedAt", Instant.now().toString());
    }
}