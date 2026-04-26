package com.northhaul.config;

import com.northhaul.security.AuthTokenFilter;
import com.northhaul.security.UserDetailsServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserDetailsServiceImpl userDetailsService;
    private final AuthTokenFilter authTokenFilter;

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> 
                auth.requestMatchers("/api/auth/**").permitAll()
                    .requestMatchers("/api/health").permitAll()
                    .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                    .requestMatchers("/css/**", "/js/**", "/index.html", "/login.html", "/*.html", "/favicon.ico").permitAll()
                    
                    // Shipment Rules
                    .requestMatchers(HttpMethod.POST, "/api/shipments").hasAnyRole("OPERATIONS", "MANAGER")
                    .requestMatchers(HttpMethod.PUT, "/api/shipments/**").hasAnyRole("OPERATIONS", "MANAGER", "DISPATCHER")
                    
                    // Dispatch Rules
                    .requestMatchers("/api/dispatch/**").hasAnyRole("DISPATCHER", "MANAGER")
                    
                    // Fleet Rules
                    .requestMatchers("/api/fleet/**").hasAnyRole("MANAGER", "OPERATIONS")
                    
                    // Audit Rules
                    .requestMatchers("/api/audit/**").hasAnyRole("MANAGER", "DISPATCHER", "OPERATIONS")
                    
                    // Admin Rules
                    .requestMatchers("/api/admin/**").hasRole("MANAGER")
                    
                    // Report Rules
                    .requestMatchers("/api/reports/**").hasRole("MANAGER")
                    
                    // Allow error dispatches
                    .requestMatchers("/error").permitAll()
                    
                    // Tracking & POD: any authenticated user. Specific restrictions can be added per method
                    .anyRequest().authenticated()
            );
        
        http.authenticationProvider(authenticationProvider());
        http.addFilterBefore(authTokenFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
}
