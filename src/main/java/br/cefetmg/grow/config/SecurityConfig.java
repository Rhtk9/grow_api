package br.cefetmg.grow.config;

import java.util.Arrays;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import br.cefetmg.grow.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // 1. Libera requisições OPTIONS (CORS preflight)
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                
                // 2. Rotas públicas (sem necessidade de token)
                .requestMatchers("/api/auth/**", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/usuarios").permitAll()
                
                // 3. Operações restritas ao perfil PROFESSOR
                .requestMatchers(HttpMethod.POST, "/api/atividades/**", "/api/disciplinas/**").hasRole("PROFESSOR")
                .requestMatchers(HttpMethod.PUT, "/api/atividades/**", "/api/disciplinas/**").hasRole("PROFESSOR")
                .requestMatchers(HttpMethod.PATCH, "/api/atividades/**", "/api/disciplinas/**").hasRole("PROFESSOR")
                .requestMatchers(HttpMethod.DELETE, "/api/atividades/**", "/api/disciplinas/**").hasRole("PROFESSOR")
                
                // 4. Rotas que exigem apenas autenticação (qualquer perfil logado)
                .requestMatchers("/api/turmas/**").authenticated()
                .requestMatchers("/api/fases/**").authenticated()
                .requestMatchers("/api/especies/**").authenticated()
                .requestMatchers("/api/favoritos/**").authenticated() // <-- ROTA DE FAVORITOS LIBERADA AQUI
                
                // 5. Qualquer outra rota exige login
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of(
            "http://localhost:4200",
            "http://localhost:8100",
            "http://localhost:5173",
            "http://localhost",
            "https://localhost",
            "capacitor://localhost",
            "http://10.0.2.2",
            "https://10.0.2.2",
            "https://grow-api-3a4s.onrender.com" // Domínio do Render
        ));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS", "HEAD"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
