package com.sms.service.impl;

import java.util.Date;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.sms.util.JwtUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class RedisTokenBlacklistService {

    private final RedisTemplate<String, String> redisTemplate;
    private final JwtUtil jwtUtil;

    private static final String BLACKLIST_PREFIX = "blacklist:";

    public void blacklistToken(String token) {
        try {
            String username = jwtUtil.extractUsername(token);
            Date expiration = jwtUtil.extractExpiration(token);
            long ttlInSeconds = (expiration.getTime() - System.currentTimeMillis()) / 1000;

            if (ttlInSeconds > 0) {
                String key = BLACKLIST_PREFIX + token;
                redisTemplate.opsForValue().set(key, username, ttlInSeconds, TimeUnit.SECONDS);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to blacklist token", e);
        }
    }

    public boolean isTokenBlacklisted(String token) {
        try {
            String key = BLACKLIST_PREFIX + token;
            Boolean hasKey = redisTemplate.hasKey(key);
            boolean blacklisted = Boolean.TRUE.equals(hasKey);
            return blacklisted;
        } catch (Exception e) {
            return false;
        }
    }

    public String getUsernameFromBlacklist(String token) {
        String key = BLACKLIST_PREFIX + token;
        return redisTemplate.opsForValue().get(key);
    }

}