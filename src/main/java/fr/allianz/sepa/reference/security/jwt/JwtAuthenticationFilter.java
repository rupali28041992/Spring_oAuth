package fr.allianz.sepa.reference.security.jwt;

import io.jsonwebtoken.*;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

/**
 * JWT Authentication Filter - Employee Service (Resource Server)
 *
 * No dependency on JwtTokenProvider.
 * Verifies tokens directly using RSA PUBLIC key from application.yml.
 * The PUBLIC key is shared from the Auth Service.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    // RSA Public Key from Auth Service — configured in application.yml
    // jwt:
    //   public-key: "-----BEGIN PUBLIC KEY-----\nMIIB..."
    @Value("${jwt.public-key:}")
    private String publicKeyPEM;

    private PublicKey publicKey;

    /**
     * Load RSA Public Key on startup from application.yml.
     * This is the Auth Service's public key used to verify token signatures.
     */
    @PostConstruct
    public void init() {
        try {
            if (publicKeyPEM == null || publicKeyPEM.isEmpty()) {
                throw new RuntimeException("jwt.public-key is not configured in application.yml! " +
                        "Get the public key from the Auth Service.");
            }
            // Supports both raw Base64 and PEM format
            String key = publicKeyPEM
                    .replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\s", "");
            byte[] bytes = Base64.getDecoder().decode(key);
            publicKey = KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(bytes));
            System.out.println("✓ RSA Public Key loaded - Employee Service ready to verify tokens");
        } catch (Exception e) {
            throw new RuntimeException("Failed to load RSA public key", e);
        }
    }

    /**
     * Runs on EVERY request.
     *
     * No token present → no authentication set → SecurityConfig.permitAll() allows public paths.
     * Token present    → verify signature → set authentication → SecurityConfig checks scope.
     *
     * No need for shouldNotFilter() — SecurityConfig.permitAll() is the correct place
     * to declare which paths are public.
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        try {
            // STEP 1: Extract Bearer token from Authorization header
            String token = extractToken(request);

            if (token != null) {
                // STEP 2: Verify token signature + expiry using Auth Service public key
                Claims claims = Jwts.parser()
                        .verifyWith(publicKey)
                        .build()
                        .parseSignedClaims(token)
                        .getPayload();

                // STEP 3: Extract subject (clientId) and scopes from token
                String clientId = claims.getSubject();
                Object scopeClaim = claims.get("scope");

                // DEBUG: print exactly what scope came in the token
                System.out.println("=== JWT DEBUG ===");
                System.out.println("  clientId  : " + clientId);
                System.out.println("  scope raw : " + scopeClaim);
                System.out.println("  scope type: " + (scopeClaim != null ? scopeClaim.getClass().getSimpleName() : "null"));

                // STEP 4: Convert scopes to Spring Security authorities
                // "read:employees" becomes "SCOPE_read:employees"
                List<SimpleGrantedAuthority> authorities = parseScopes(scopeClaim)
                        .stream()
                        .map(scope -> new SimpleGrantedAuthority("SCOPE_" + scope))
                        .collect(Collectors.toList());

                System.out.println("  authorities: " + authorities);
                System.out.println("=================");

                // STEP 5: Set authentication in SecurityContext
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(clientId, null, authorities);
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (ExpiredJwtException e) {
            System.err.println("Token expired: " + e.getMessage());
        } catch (JwtException e) {
            System.err.println("Invalid token: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Cannot set authentication: " + e.getMessage());
        }

        // STEP 6: Continue filter chain regardless
        filterChain.doFilter(request, response);
    }

    @SuppressWarnings("unchecked")
    private List<String> parseScopes(Object scopeClaim) {
        if (scopeClaim instanceof String) {
            return List.of(((String) scopeClaim).split(" "));
        }
        return scopeClaim instanceof List ? (List<String>) scopeClaim : List.of();
    }

    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
