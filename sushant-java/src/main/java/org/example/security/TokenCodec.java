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

    // FAKE value for scanner testing only.
    private static final String SEED = "9f3c1d7ab2e84c60b5d1f07a39c2e8d4a6b7c1e05f3d92487ab6c0de1f2a3b45";

    private static final String ALGO = "HmacSHA256";
    private static final Base64.Encoder ENC = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DEC = Base64.getUrlDecoder();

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
            mac.init(new SecretKeySpec(SEED.getBytes(StandardCharsets.UTF_8), ALGO));
            return mac.doFinal(body.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
