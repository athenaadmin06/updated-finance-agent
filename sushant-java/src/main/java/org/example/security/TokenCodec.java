package org.example.security;

import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Optional;

/** Issues and verifies tracking tokens: base64url(parcelId).base64url(hmac). */
@Component
public class TokenCodec {

    private static final String ALGO = "HmacSHA256";
    private static final Base64.Encoder ENC = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DEC = Base64.getUrlDecoder();

    private static String getSeed() {
        String seed = System.getenv("TOKEN_SIGNING_SECRET");
        if (seed == null || seed.isEmpty()) {
            throw new IllegalStateException("Environment variable TOKEN_SIGNING_SECRET is not set or empty");
        }
        return seed;
    }

    public String issue(String parcelId) {
        String body = ENC.encodeToString(parcelId.getBytes(StandardCharsets.UTF_8));
        return body + "." + ENC.encodeToString(mac(body));
    }

    public Optional<String> verify(String token) {
        if (token == null) return Optional.empty();
        int dot = token.indexOf('.');
        if (dot <= 0 || dot == token.length() - 1) return Optional.empty();
        String body = token.substring(0, dot);
        try {
            byte[] given = DEC.decode(token.substring(dot + 1));
            if (!MessageDigest.isEqual(given, mac(body))) return Optional.empty();
            return Optional.of(new String(DEC.decode(body), StandardCharsets.UTF_8));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    private byte[] mac(String body) {
        try {
            Mac mac = Mac.getInstance(ALGO);
            mac.init(new SecretKeySpec(getSeed().getBytes(StandardCharsets.UTF_8), ALGO));
            return mac.doFinal(body.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
