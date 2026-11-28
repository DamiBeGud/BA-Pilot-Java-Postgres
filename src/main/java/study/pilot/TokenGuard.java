package study.pilot;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

final class TokenGuard {
    private final byte[] expected;

    TokenGuard(String token) {
        if (token == null || token.isEmpty()) throw new IllegalArgumentException("API_TOKEN is required");
        expected = ("Bearer " + token).getBytes(StandardCharsets.UTF_8);
    }

    boolean accepts(String header) {
        return header != null && MessageDigest.isEqual(expected, header.getBytes(StandardCharsets.UTF_8));
    }
}
