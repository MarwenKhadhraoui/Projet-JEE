package com.hotel.management.config;

import com.hotel.management.repository.UtilisateurRepository;
import com.hotel.management.security.CustomAccessDeniedHandler;
import com.hotel.management.security.CustomUserDetailsService;
import com.hotel.management.security.JwtAuthenticationEntryPoint;
import com.hotel.management.security.JwtAuthenticationFilter;
import com.hotel.management.security.JwtService;

import jakarta.servlet.DispatcherType;
import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;

    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;

    private final UtilisateurRepository utilisateurRepository;

    private final JwtAuthenticationEntryPoint authenticationEntryPoint;

    private final CustomAccessDeniedHandler accessDeniedHandler;


    @Bean
    public DaoAuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(
                        customUserDetailsService
                );

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }


    @Bean
    public AuthenticationManager authenticationManager(
            DaoAuthenticationProvider authenticationProvider
    ) {

        return new ProviderManager(authenticationProvider);
    }


    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthenticationManager authenticationManager
    ) throws Exception {

        JwtAuthenticationFilter jwtAuthenticationFilter =
                new JwtAuthenticationFilter(
                        jwtService,
                        utilisateurRepository,
                        authenticationEntryPoint
                );

        http

                .csrf(AbstractHttpConfigurer::disable)

                .cors(Customizer.withDefaults())

                .formLogin(AbstractHttpConfigurer::disable)

                .httpBasic(AbstractHttpConfigurer::disable)

                .logout(AbstractHttpConfigurer::disable)

                .requestCache(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authenticationManager(authenticationManager)


                .exceptionHandling(exception -> exception

                        .authenticationEntryPoint(
                                authenticationEntryPoint
                        )

                        .accessDeniedHandler(
                                accessDeniedHandler
                        )
                )


                .authorizeHttpRequests(auth -> auth

                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR
                        ).permitAll()


                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/login"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/auth/me"
                        ).authenticated()

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/auth/change-password"
                        ).authenticated()

                        .requestMatchers(
                                "/api/utilisateurs/**"
                        ).hasRole("ADMIN")


                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/categories/**"
                        ).hasAnyRole(
                                "ADMIN",
                                "RECEPTIONNISTE",
                                "CLIENT"
                        )

                        .requestMatchers(
                                "/api/categories/**"
                        ).hasRole("ADMIN")


                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/chambres/**"
                        ).hasAnyRole(
                                "ADMIN",
                                "RECEPTIONNISTE",
                                "CLIENT"
                        )

                        .requestMatchers(
                                "/api/chambres/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/clients/me"
                        ).hasRole("CLIENT")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/clients/*/associer/*",
                                "/api/clients/*/dissocier"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                "/api/clients/**"
                        ).hasAnyRole(
                                "ADMIN",
                                "RECEPTIONNISTE"
                        )

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/services/disponibles",
                                "/api/services/prix"
                        ).hasAnyRole(
                                "ADMIN",
                                "RECEPTIONNISTE",
                                "CLIENT"
                        )

                        .requestMatchers(
                                "/api/services/**"
                        ).hasRole("ADMIN")


                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/paquets/disponibles"
                        ).hasAnyRole(
                                "ADMIN",
                                "RECEPTIONNISTE",
                                "CLIENT"
                        )

                        .requestMatchers(
                                "/api/paquets/**"
                        ).hasRole("ADMIN")


                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/reservations/**"
                        ).hasAnyRole(
                                "ADMIN",
                                "RECEPTIONNISTE"
                        )

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/reservations"
                        ).hasRole("RECEPTIONNISTE")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/reservations/*"
                        ).hasRole("RECEPTIONNISTE")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/reservations/*/confirmer",
                                "/api/reservations/*/refuser",
                                "/api/reservations/*/annuler"
                        ).hasRole("RECEPTIONNISTE")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/sejours/*/check-in"
                        ).hasRole("RECEPTIONNISTE")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/sejours/*/check-out"
                        ).hasRole("RECEPTIONNISTE")


                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/sejours/*/consommations"
                        ).hasAnyRole(
                                "RECEPTIONNISTE",
                                "CLIENT"
                        )
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/sejours/*/consommations",
                                "/api/sejours/*/consommations/total"
                        ).hasAnyRole(
                                "ADMIN",
                                "RECEPTIONNISTE",
                                "COMPTABLE",
                                "CLIENT"
                        )

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/consommations/*/quantite"
                        ).hasRole("RECEPTIONNISTE")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/consommations/*"
                        ).hasRole("RECEPTIONNISTE")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/consommations/periode"
                        ).hasAnyRole(
                                "ADMIN",
                                "RECEPTIONNISTE",
                                "COMPTABLE"
                        )

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/consommations/{id:[0-9]+}"
                        ).hasAnyRole(
                                "ADMIN",
                                "RECEPTIONNISTE",
                                "COMPTABLE",
                                "CLIENT"
                        )

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/consommations/**"
                        ).hasAnyRole(
                                "ADMIN",
                                "RECEPTIONNISTE",
                                "COMPTABLE"
                        )

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/sejours/**"
                        ).hasAnyRole(
                                "ADMIN",
                                "RECEPTIONNISTE"
                        )

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/factures/*/payer"
                        ).hasAnyRole(
                                "RECEPTIONNISTE",
                                "COMPTABLE"
                        )

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/factures/*/verifier"
                        ).hasAnyRole(
                                "ADMIN",
                                "COMPTABLE"
                        )

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/factures/chiffre-affaires",
                                "/api/factures/montant-encaisse",
                                "/api/factures/montant-impaye"
                        ).hasAnyRole(
                                "ADMIN",
                                "COMPTABLE"
                        )

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/factures/**"
                        ).hasAnyRole(
                                "ADMIN",
                                "RECEPTIONNISTE",
                                "COMPTABLE"
                        )
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/dashboard/revenus-mensuels",
                                "/api/dashboard/chiffre-affaires/jour",
                                "/api/dashboard/chiffre-affaires/mois",
                                "/api/dashboard/chiffre-affaires/annee",
                                "/api/dashboard/montant-encaisse/mois",
                                "/api/dashboard/montant-impaye"
                        ).hasAnyRole(
                                "ADMIN",
                                "COMPTABLE"
                        )
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/dashboard",
                                "/api/dashboard/taux-occupation",
                                "/api/dashboard/services-populaires",
                                "/api/dashboard/paquets-populaires"
                        ).hasRole("ADMIN")

                        .anyRequest().denyAll()
                )


                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}