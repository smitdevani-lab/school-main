package com.sms.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

        @Autowired
        private JwtAuthenticationFilter jwtAuthenticationFilter;

        // @Autowired
        // private TenantFilter tenantFilter;

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        // @Bean
        // public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // http
        //         .csrf(csrf -> csrf.disable())
        //         .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        //         .authorizeHttpRequests(auth -> auth
        //         .requestMatchers("/auth/**").permitAll()
        //         .requestMatchers(HttpMethod.GET, "/schools/**", "/teachers/**", "/classes/**", "/students/**", "/users/**")
        //         .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")
        //         .requestMatchers(HttpMethod.POST, "/schools/**", "/teachers/**", "/classes/**", "/students/**", "/users/**")
        //         .hasAnyRole("ADMIN", "SUPER_ADMIN")
        //         .requestMatchers(HttpMethod.PUT, "/schools/**", "/teachers/**", "/classes/**", "/students/**", "/users/**")
        //         .hasAnyRole("ADMIN", "SUPER_ADMIN")
        //         .requestMatchers(HttpMethod.PATCH, "/schools/**", "/teachers/**", "/classes/**", "/students/**", "/users/**")
        //         .hasAnyRole("ADMIN", "SUPER_ADMIN")
        //         .requestMatchers(HttpMethod.DELETE, "/schools/**", "/teachers/**", "/classes/**", "/students/**", "/users/**")
        //         .hasRole("SUPER_ADMIN")
        //         .anyRequest().authenticated())
        //         .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        // return http.build();
        // }

        @Bean
        public SecurityFilterChain securityFilterChain(
                HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm ->
                sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth

                // WebSocket Test
                .requestMatchers(
                        "/",
                        "/index.html",
                        "/ws/**",
                        "/notifications/**"
                ).permitAll()

                .requestMatchers("/auth/**").permitAll()

                .requestMatchers(
                        HttpMethod.GET,
                        "/schools/**",
                        "/teachers/**",
                        "/classes/**",
                        "/students/**",
                        "/users/**")
                .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")

                .requestMatchers(
                        HttpMethod.POST,
                        "/schools/**",
                        "/teachers/**",
                        "/classes/**",
                        "/students/**",
                        "/users/**")
                .hasAnyRole("ADMIN", "SUPER_ADMIN")

                .requestMatchers(
                        HttpMethod.PUT,
                        "/schools/**",
                        "/teachers/**",
                        "/classes/**",
                        "/students/**",
                        "/users/**")
                .hasAnyRole("ADMIN", "SUPER_ADMIN")

                .requestMatchers(
                        HttpMethod.PATCH,
                        "/schools/**",
                        "/teachers/**",
                        "/classes/**",
                        "/students/**",
                        "/users/**")
                .hasAnyRole("ADMIN", "SUPER_ADMIN")

                .requestMatchers(
                        HttpMethod.DELETE,
                        "/schools/**",
                        "/teachers/**",
                        "/classes/**",
                        "/students/**",
                        "/users/**")
                .hasRole("SUPER_ADMIN")

                .anyRequest().authenticated())

                .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
        }

        @Bean
        public AuthenticationManager authenticationManager(
                        AuthenticationConfiguration config) throws Exception {
                return config.getAuthenticationManager();
        }

}
