package BusinessLayer.Security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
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
import org.springframework.web.cors.CorsConfiguration;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final CustomUserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Додаємо налаштування CORS
                .cors(cors -> cors.configurationSource(request -> {
                    CorsConfiguration config = new CorsConfiguration();
                    // Вказуємо точні адреси фронтенду, яким дозволено доступ
                    config.setAllowedOrigins(List.of("http://localhost:5173"));
                    // Дозволяємо всі HTTP методи (GET, POST, PUT, DELETE, OPTIONS тощо)
                    config.setAllowedMethods(List.of("*"));
                    // Дозволяємо всі заголовки (особливо важливий Authorization для JWT)
                    config.setAllowedHeaders(List.of("*"));
                    return config;
                }))

                // Відключаємо CSRF, бо ми використовуємо токени, а не сесії (cookies)
                .csrf(csrf -> csrf.disable())

                // Налаштування правил доступу до ендпоінтів
                .authorizeHttpRequests(auth -> auth
                        // 1. Публічні ендпоінти (відкриті для всіх)
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/books/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/categories/**", "/api/genres/**", "/api/authors/**").permitAll()
                        .anyRequest().authenticated()
                )

                // Налаштовуємо управління сесіями (Stateless)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // Підключаємо наш провайдер аутентифікації
                .authenticationProvider(authenticationProvider())

                // Додаємо наш JWT-фільтр ПЕРЕД стандартним фільтром Spring Security
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }


    // Провайдер, який зв'язує UserDetailsService та PasswordEncoder
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    // Менеджер аутентифікації (використовується в AuthController)
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // Бін для хешування паролів (BCrypt - стандарт індустрії)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}