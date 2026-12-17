package com.ifrn.calls.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Timestamp;
import java.util.HexFormat;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RevokedTokenService {
    private final JdbcTemplate jdbc;

    public RevokedTokenService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional
    public void revoke(Jwt jwt) {
        jdbc.update("DELETE FROM tokens_revogados WHERE expira_em <= CURRENT_TIMESTAMP");
        jdbc.update("INSERT INTO tokens_revogados (token_hash, expira_em) VALUES (?, ?) ON CONFLICT DO NOTHING",
                hash(jwt.getTokenValue()), Timestamp.from(jwt.getExpiresAt()));
    }

    public boolean isRevoked(String token) {
        return Boolean.TRUE.equals(jdbc.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM tokens_revogados WHERE token_hash = ? AND expira_em > CURRENT_TIMESTAMP)",
                Boolean.class, hash(token)));
    }

    private static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 indisponível", exception);
        }
    }
}
