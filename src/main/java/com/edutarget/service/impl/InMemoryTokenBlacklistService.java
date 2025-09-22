package com.edutarget.service.impl;

import com.edutarget.service.contract.TokenBlacklistService;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.*;

/**
 * In-memory token blacklist. Not durable — use Redis for production.
 */
@Service
@Slf4j
public class InMemoryTokenBlacklistService implements TokenBlacklistService {

    private final ConcurrentMap<String, Long> blacklist = new ConcurrentHashMap<>();
    private final ScheduledExecutorService cleaner = Executors.newSingleThreadScheduledExecutor();

    public InMemoryTokenBlacklistService() {
        cleaner.scheduleAtFixedRate(this::cleanup, 1, 1, TimeUnit.MINUTES);
    }

    @Override
    public void blacklist(String token, long expiresAtEpochMilli) {
        blacklist.put(token, expiresAtEpochMilli);
        log.debug("Token blacklisted until {}", expiresAtEpochMilli);
    }

    @Override
    public boolean isBlacklisted(String token) {
        Long exp = blacklist.get(token);
        if (exp == null) return false;
        if (exp < System.currentTimeMillis()) {
            blacklist.remove(token);
            return false;
        }
        return true;
    }

    private void cleanup() {
        long now = System.currentTimeMillis();
        for (Map.Entry<String, Long> e : blacklist.entrySet()) {
            if (e.getValue() < now) {
                blacklist.remove(e.getKey());
            }
        }
    }

    @PreDestroy
    public void shutdown() {
        cleaner.shutdownNow();
    }
}
