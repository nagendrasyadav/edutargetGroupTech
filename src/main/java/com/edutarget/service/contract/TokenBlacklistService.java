package com.edutarget.service.contract;

public interface TokenBlacklistService {
    /**
     * Add token to blacklist until given epochMillis expiry.
     */
    void blacklist(String token, long expiresAtEpochMilli);

    /**
     * Returns true if token is blacklisted (expired or present).
     */
    boolean isBlacklisted(String token);
}
