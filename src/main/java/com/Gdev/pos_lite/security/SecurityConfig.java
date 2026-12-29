package com.Gdev.pos_lite.security;

import com.Gdev.pos_lite.user.Role;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    /** Features conocidas; cualquier otro valor del claim se descarta (nunca ROLE_*). */
    private static final Set<String> ALLOWED_FEATURES = Set.of("FIT", "STYLE", "LOYALTY", "MULTI_CASH");

    private final JwtService jwtService;

    @Value("${CORS_ALLOWED_ORIGINS:http://localhost:3001,http://localhost:4200}")
    private String allowedOriginsRaw;

    public SecurityConfig(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(
                                "/api/auth/**", "/api/v1/auth/**",
                                "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html"
                        ).permitAll()
                        .requestMatchers("/api/**", "/api/v1/**").authenticated()
                        .anyRequest().denyAll()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .bearerTokenResolver(bearerTokenResolver())
                        .jwt(jwt -> jwt.decoder(jwtDecoder()).jwtAuthenticationConverter(jwtAuthenticationConverter()))
                )
                .exceptionHandling(eh -> eh
                        .authenticationEntryPoint(new BearerTokenAuthenticationEntryPoint())
                        .accessDeniedHandler(new BearerTokenAccessDeniedHandler())
                )
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // Parsear el string separado por comas en lista de orígenes
        List<String> origins = new ArrayList<>(Arrays.stream(allowedOriginsRaw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList());

        // Orígenes de desarrollo permitidos explícitamente (evita "Invalid CORS request")
        for (String origin : List.of("http://localhost:3001", "http://127.0.0.1:3001")) {
            if (!origins.contains(origin)) {
                origins.add(origin);
            }
        }

        // Usar patrones para soportar comodines (ej. http://localhost:*) con allowCredentials=true
        config.setAllowedOriginPatterns(origins);
        // Permitir todos los métodos HTTP (incluyendo OPTIONS para preflight)
        config.setAllowedMethods(List.of("*"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public BearerTokenResolver bearerTokenResolver() {
        return new CookieOrHeaderBearerTokenResolver("access_token");
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter authenticationConverter = new JwtAuthenticationConverter();
        authenticationConverter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Set<GrantedAuthority> authorities = new HashSet<>();
            // Roles derivados solo del JWT autenticado y acotados al enum real:
            // un claim inventado (SUPERADMIN) no concede authority alguna.
            readClaimValues(jwt.getClaims().get("roles")).forEach(role -> {
                String normalized = role.trim().toUpperCase(Locale.ROOT);
                if (normalized.startsWith("ROLE_")) {
                    normalized = normalized.substring("ROLE_".length());
                }
                try {
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + Role.valueOf(normalized).name()));
                } catch (IllegalArgumentException unknownRole) {
                    // Rol desconocido: se ignora, no se concede.
                }
            });
            // Features acotadas a la allowlist: un feature "ROLE_ADMIN" no escala privilegios.
            readClaimValues(jwt.getClaims().get("features")).forEach(feature -> {
                String normalized = feature.trim().toUpperCase(Locale.ROOT);
                if (ALLOWED_FEATURES.contains(normalized)) {
                    authorities.add(new SimpleGrantedAuthority(normalized));
                }
            });

            Object loyaltyFlag = jwt.getClaims().get("LOYALTY");
            if ((loyaltyFlag instanceof Boolean enabled && enabled)
                    || (loyaltyFlag instanceof String value && Boolean.parseBoolean(value))) {
                authorities.add(new SimpleGrantedAuthority("LOYALTY"));
            }
            return authorities;
        });
        return authenticationConverter;
    }

    private List<String> readClaimValues(Object claim) {
        if (claim instanceof Collection<?> values) {
            return values.stream().filter(v -> v != null).map(Object::toString).toList();
        }
        if (claim instanceof String value) {
            return Arrays.stream(value.split(",")).map(String::trim).filter(v -> !v.isEmpty()).toList();
        }
        return List.of();
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        return token -> {
            try {
                var claims = Jwts.parser()
                        .verifyWith(jwtService.getKey())
                        .build()
                        .parseSignedClaims(token)
                        .getPayload();

                Instant issuedAt = claims.getIssuedAt() != null ? claims.getIssuedAt().toInstant() : Instant.now();
                Instant expiresAt = claims.getExpiration() != null ? claims.getExpiration().toInstant() : Instant.now().plusSeconds(3600);

                return new Jwt(token, issuedAt, expiresAt, Map.of("alg", "HS256"), claims);
            } catch (Exception e) {
                throw new JwtException("Token inválido: " + e.getMessage());
            }
        };
    }
}
