package org.example.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Guards /api/parcels/{id}/** : the token subject must equal the parcel id in the path. */
@Component
public class TokenAuthFilter extends OncePerRequestFilter {

    private static final Pattern GUARDED = Pattern.compile("^/api/parcels/([^/]+)(/.*)?$");

    private final TokenCodec codec;

    public TokenAuthFilter(TokenCodec codec) {
        this.codec = codec;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !GUARDED.matcher(request.getRequestURI()).matches();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        Matcher m = GUARDED.matcher(req.getRequestURI());
        m.matches();
        Optional<String> subject = codec.verify(extract(req));
        if (subject.isEmpty() || !subject.get().equals(m.group(1))) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.setContentType("application/json");
            res.getOutputStream().write("{\"error\":\"invalid or missing token\"}".getBytes(StandardCharsets.UTF_8));
            return;
        }
        chain.doFilter(req, res);
    }

    private static String extract(HttpServletRequest req) {
        String header = req.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) return header.substring(7).trim();
        return req.getParameter("token");
    }
}
