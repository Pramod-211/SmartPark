
package com.smartpark.smartpark_project.security;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
                List.of("https://smark-park-mu.vercel.app/"));

        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

        configuration.setAllowedHeaders(
                List.of("Authorization", "Content-Type", "Accept"));

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .cors(cors -> {})
            .csrf(AbstractHttpConfigurer::disable)
            .formLogin(AbstractHttpConfigurer::disable)
            .httpBasic(AbstractHttpConfigurer::disable)

            .sessionManagement(session ->
                    session.sessionCreationPolicy(
                            SessionCreationPolicy.STATELESS))

            .authorizeHttpRequests(auth -> auth

                .requestMatchers("/api/auth/**")
                    .permitAll()

                .requestMatchers(
                        "/swagger-ui/**",
                        "/v3/api-docs/**")
                    .permitAll()

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/parking-areas",
                        "/api/parking-areas/*",
                        "/api/parking-areas/city/**",
                        "/api/parking-areas/search/filter")
                    .permitAll()

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/parking-areas/*/slots",
                        "/api/parking-areas/*/slots/available")
                    .permitAll()

                .requestMatchers(HttpMethod.POST, "/api/bookings")
                    .hasAnyRole("CUSTOMER", "OWNER")

                .requestMatchers(HttpMethod.GET, "/api/bookings/owner")
                    .hasRole("OWNER")

                .requestMatchers(HttpMethod.POST, "/api/parking-areas")
                    .hasRole("OWNER")

                .requestMatchers(
                        HttpMethod.POST,
                        "/api/parking-areas/*/slots")
                    .hasRole("OWNER")

                .anyRequest().authenticated())

            .addFilterBefore(
                    jwtAuthenticationFilter,
                    UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
