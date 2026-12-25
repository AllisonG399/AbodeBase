package com.abodebase.api.auth.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.core.userdetails.UserDetailsService;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.security.web.header.writers.ContentSecurityPolicyHeaderWriter;
import org.springframework.security.web.header.writers.DelegatingRequestMatcherHeaderWriter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.session.ConcurrentSessionFilter;
import org.springframework.security.web.util.matcher.AnyRequestMatcher;
import org.springframework.security.web.util.matcher.NegatedRequestMatcher;

import static org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher.pathPattern;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;




@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // ============================================
    // Security Filter Chain
    // ============================================

    @Bean
    public SecurityFilterChain securityFilterChain(
        HttpSecurity http,
        PasswordEncoder passwordEncoder,
        ConcurrentSessionFilter concurrentSessionFilter,
        SecurityErrorHandler securityErrorHandler,
        CsrfTokenRepository csrfTokenRepository,
        @Value("${springdoc.api-docs.enabled:false}") boolean apiDocsEnabled
    ) throws Exception {

        http
            // Deny by default: a path is refused unless a rule below opens it.
            // Spring uses the first rule that matches, so anyRequest() stays last.
            .authorizeHttpRequests(authorize -> {
                authorize
                    // Spring's own error reply. Without this, a request that fails
                    // would be refused again on its way there, hiding the real status.
                    .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

                    // Public endpoints
                    .requestMatchers(
                        "/api/auth/csrf",
                        "/api/auth/login",
                        "/api/auth/register",
                        "/actuator/health"
                    ).permitAll()

                    // Published lessons, readable without an account (ADR-0015).
                    // GET only: anything else under /api/lessons still needs a session.
                    .requestMatchers(
                        HttpMethod.GET,
                        "/api/lessons",
                        "/api/lessons/**"
                    ).permitAll();

                // The API description, only where ABODEBASE_API_DOCS_ENABLED is true
                if (apiDocsEnabled) {
                    authorize.requestMatchers(
                        "/v3/api-docs/**",
                        "/swagger-ui.html",
                        "/swagger-ui/**"
                    ).permitAll();
                }

                authorize
                    // Admin endpoints
                    .requestMatchers("/api/admin/**")
                    .hasAuthority("ADMIN")

                    // All other API endpoints require authentication
                    .requestMatchers("/api/**")
                    .authenticated()

                    // Everything else is refused
                    .anyRequest().denyAll();
            })

            // CSRF protection
            .csrf(csrf -> csrf
                .csrfTokenRepository(csrfTokenRepository)
            )

            // Logout
            .logout(logout -> logout
                .logoutUrl("/api/auth/logout")
                .logoutSuccessHandler(
                    (request, response, authentication) ->
                        response.setStatus(HttpServletResponse.SC_OK)
                )
                .permitAll()
            )

            // API authentication errors
            .exceptionHandling(exceptionHandling -> exceptionHandling
                .authenticationEntryPoint(securityErrorHandler)
                .accessDeniedHandler(securityErrorHandler)
            )

            // Session-based authentication
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
            )
            // Security headers (ADR-0013). Spring already sends nosniff,
            // X-Frame-Options DENY and no-store caching; these add the rest.
            .headers(headers -> headers
                // The API sends JSON, which never loads anything, so the policy
                // allows nothing. Swagger UI is a real page (local only), so it is left out.
                .addHeaderWriter(new DelegatingRequestMatcherHeaderWriter(
                    new NegatedRequestMatcher(pathPattern("/swagger-ui/**")),
                    new ContentSecurityPolicyHeaderWriter(
                        "default-src 'none'; frame-ancestors 'none'"
                    )
                ))

                // The API links nowhere, so it never needs to say where a visitor came from.
                .referrerPolicy(referrer -> referrer
                    .policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER)
                )

                .permissionsPolicyHeader(permissions -> permissions
                    .policy("camera=(), microphone=(), geolocation=(), browsing-topics=()")
                )

                // Render ends HTTPS before requests reach the API, so Spring cannot
                // tell they were secure: send HSTS on every response. onrender.com
                // is not our domain, so no subdomains and no preload.
                .httpStrictTransportSecurity(hsts -> hsts
                    .requestMatcher(AnyRequestMatcher.INSTANCE)
                    .maxAgeInSeconds(63072000)
                    .includeSubDomains(false)
                )
            );

            // Check whether an existing session has been expired by the SessionRegistry.
            http.addFilterBefore(
                concurrentSessionFilter,
                AuthorizationFilter.class
            );

        return http.build();
    }

    // ============================================
    // Authentication Manager
    // ============================================

    @Bean
    public AuthenticationManager authenticationManager(
        UserDetailsService userDetailsService,
        PasswordEncoder passwordEncoder
    ) {
        DaoAuthenticationProvider authenticationProvider =
            new DaoAuthenticationProvider(userDetailsService);

        authenticationProvider.setPasswordEncoder(passwordEncoder);

        return new ProviderManager(authenticationProvider);
    }

    // ============================================
    // Security Context Repository
    // ============================================

    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    // ============================================
    // CSRF Token Repository
    // ============================================

    @Bean
    public CsrfTokenRepository csrfTokenRepository() {
        return new HttpSessionCsrfTokenRepository();
    }

    // ============================================
    // Session Registry
    // ============================================

    @Bean
    public SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }

    // ============================================
    // Concurrent Session Filter
    // ============================================

    @Bean
    public ConcurrentSessionFilter concurrentSessionFilter(
        SessionRegistry sessionRegistry,
        SecurityErrorHandler securityErrorHandler
    ) {
        return new ConcurrentSessionFilter(
            sessionRegistry,
            securityErrorHandler
        );
    }
    
}