package Kuza.Capital.Finance.security.configuration;


import Kuza.Capital.Finance.security.jwtRequestFilter.JwtRequestFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtRequestFilter jwtRequestFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                 .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/docs/**"
                        ).permitAll()
                        .requestMatchers("/events/**").permitAll()
                        .requestMatchers("/event/booking/**").permitAll()
                        .requestMatchers("/event-packages/**").permitAll()
                        .requestMatchers("/bookings/**").permitAll()
                        .requestMatchers("/auth/**").permitAll()
                        .requestMatchers("/master/**").permitAll()
                        .requestMatchers("/user/confirm-deletion").permitAll()
                        .requestMatchers("/onboarding/kyc/password-reset").permitAll()
                        .requestMatchers("/onboarding/kyc/password-reset/confirm").permitAll()
                        .requestMatchers("/api/user-entities/**").hasRole("SUPER_ADMIN")
                        .requestMatchers("/user/**").authenticated()
                        .requestMatchers("/onboarding/kyc/submit").permitAll()
                        .requestMatchers("/kyc/**").hasAnyRole("USER", "ADMIN")
                        .requestMatchers("/kyc/*/approve").hasRole("ADMIN")
                        .requestMatchers("/kyc/*/reject").hasRole("ADMIN")
                        .requestMatchers("/api/v1/master/events/approval").hasRole("SUPER_ADMIN")

                        .anyRequest().authenticated()
                )
                .httpBasic(httpBasic -> {});

        http.addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("http://localhost:4200","https://*.tiketika.com","https://*.tiketika.co.tz","https://tickets.castlelite.co.tz/","https://tiketika.co.tz", "http://*.tiketika.com","http://*.tiketika.co.tz","https://tiketika.com","http://localhost:8085"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        configuration.setExposedHeaders(List.of("Authorization"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
