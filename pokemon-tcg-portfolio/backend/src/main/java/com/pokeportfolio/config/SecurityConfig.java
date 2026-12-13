package com.pokeportfolio.config;
import org.springframework.beans.factory.annotation.Value;
import com.pokeportfolio.auth.JwtAuthenticationFilter;
import com.pokeportfolio.auth.JwtService;
import org.springframework.context.annotation.*; import org.springframework.security.config.annotation.web.builders.HttpSecurity; import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity; import org.springframework.security.config.http.SessionCreationPolicy; import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.security.web.SecurityFilterChain; import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter; import org.springframework.web.cors.*; import java.util.*;
@Configuration
@EnableWebSecurity
public class SecurityConfig {
  @Value("${app.frontend-origin:http://localhost:4200}") private String frontendOrigin;
  @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(12); }
  @Bean SecurityFilterChain filter(HttpSecurity http, JwtService jwt) throws Exception {
    return http.csrf(c -> c.disable())
      .cors(c -> c.configurationSource(r -> {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Origin", "Accept"));
        config.setAllowCredentials(false);
        return config;
      }))
      .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
      .addFilterBefore(new JwtAuthenticationFilter(jwt), UsernamePasswordAuthenticationFilter.class)
      .authorizeHttpRequests(a -> a.requestMatchers("/api/auth/**", "/actuator/health").permitAll().anyRequest().authenticated())
      .httpBasic(b -> b.disable()).formLogin(f -> f.disable()).build();
  }
}
