package fr.allianz.sepa.reference.security.config;

import fr.allianz.sepa.reference.security.jwt.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Security Configuration - Resource Server
 *
 * Employee Service is a RESOURCE SERVER.
 * It does NOT have a login page or token endpoint.
 * It only accepts requests with a valid JWT issued by the Auth Server.
 *
 * Protected endpoint: GET /employees  → requires SCOPE_read:employees
 * Public endpoints:   /actuator/health, /swagger-ui/**, /v3/api-docs/**
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Disable CSRF - stateless REST API, no sessions
                .csrf(csrf -> csrf.disable())

                // Disable CORS for now (configure properly in production)
                .cors(cors -> cors.disable())

                // Allow H2 console iframes in dev only
                .headers(headers -> headers.frameOptions(frame -> frame.disable()))

                // STATELESS - Resource Server never creates sessions
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth
                        // Public endpoints - no token needed
                        .requestMatchers("/actuator/health").permitAll()
                        .requestMatchers("/employees/health").permitAll()   // test endpoint
                        .requestMatchers("/swagger-ui/**").permitAll()
                        .requestMatchers("/v3/api-docs/**").permitAll()
                        .requestMatchers("/swagger-resources/**").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()

                        // Protected - requires JWT with scope exactly: read:employees
                        .requestMatchers("/employees/**").hasAuthority("SCOPE_read:employees")

                        .anyRequest().authenticated()
                )

                // Validate JWT token on every request using Auth Server's public key
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
