package com.jewell.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
            	    // Allow public POST requests for authentication and order creation
            	    .requestMatchers(HttpMethod.POST, "/api/auth/**", "/api/orders/**").permitAll()
            	    
            	    // Allow public GET requests for orders (optional, e.g., invoice fetch)
            	    .requestMatchers(HttpMethod.GET, "/api/orders/**").permitAll()
            	    
            	    // Protected endpoints
            	    .requestMatchers("/api/products/**", "/api/inventory/**", "/api/invoices/**")
            	        .hasAnyRole("APP_OWNER", "SHOP_OWNER")
            	    .requestMatchers("/api/karigar-services/**", "/api/karagir-work/**")
            	        .hasAnyRole("APP_OWNER", "KARIGAR")
            	    .requestMatchers("/api/customers/**")
            	        .hasAnyRole("APP_OWNER", "SHOP_OWNER")
            	    .anyRequest().authenticated()
            )
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
}