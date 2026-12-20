package com.sembako.inventory_system.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .securityContext(ctx -> ctx.securityContextRepository(securityContextRepository()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/api/login", "/css/**", "/js/**", "/images/**").permitAll()

                        // Specific Owner-only order decision rule must precede general Staf order write rules.
                        .requestMatchers(HttpMethod.PUT, "/api/pesanan/*/status").hasRole("OWNER")

                        .requestMatchers(HttpMethod.POST,
                                "/api/kategori/**",
                                "/api/barang/**",
                                "/api/supplier/**",
                                "/api/pesanan",
                                "/api/pesanan/*/terima",
                                "/api/stok/keluar/**"
                        ).hasRole("STAF")
                        .requestMatchers(HttpMethod.PUT,
                                "/api/kategori/**",
                                "/api/barang/**",
                                "/api/supplier/**",
                                "/api/pesanan/**",
                                "/api/faktur/*/bayar"
                        ).hasRole("STAF")
                        .requestMatchers(HttpMethod.DELETE,
                                "/api/kategori/**",
                                "/api/barang/**",
                                "/api/supplier/**",
                                "/api/pesanan/**"
                        ).hasRole("STAF")

                        .requestMatchers("/pesanan/baru", "/pesanan/*/edit", "/pesanan/*/terima").hasRole("STAF")

                        .requestMatchers(HttpMethod.GET, "/api/**").authenticated()
                        .requestMatchers("/api/logout", "/api/me").authenticated()
                        .anyRequest().authenticated()
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            if (request.getRequestURI().startsWith("/api/")) {
                                writeJsonError(response, HttpServletResponse.SC_UNAUTHORIZED,
                                        "Silakan login terlebih dahulu");
                            } else {
                                response.sendRedirect("/login");
                            }
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            if (request.getRequestURI().startsWith("/api/")) {
                                writeJsonError(response, HttpServletResponse.SC_FORBIDDEN,
                                        "Akses ditolak untuk peran Anda");
                            } else {
                                response.sendRedirect("/dashboard?akses=ditolak");
                            }
                        })
                );

        return http.build();
    }

    private void writeJsonError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write("{\"status\":" + status + ",\"message\":\"" + message + "\"}");
    }
}
