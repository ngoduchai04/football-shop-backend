
package football_shop_backend.config;

import football_shop_backend.security.JwtAuthenticationFilter;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    // ==========================================
    // 1. MÃ HÓA MẬT KHẨU
    // ==========================================

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ==========================================
    // 2. CẤU HÌNH SPRING SECURITY
    // ==========================================

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .cors(cors -> cors.configurationSource(
                corsConfigurationSource()
            ))

            .csrf(csrf -> csrf.disable())

            .sessionManagement(session -> session
                .sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .authorizeHttpRequests(auth -> auth

                // ==================================
                // 1. ĐĂNG KÝ, ĐĂNG NHẬP CÔNG KHAI
                // ==================================

                .requestMatchers(
                    "/api/auth/register",
                    "/api/auth/login",
                    "/error"
                ).permitAll()

                // ==================================
                // 2. CHO PHÉP KHÁCH XEM ẢNH
                // ==================================

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/uploads/images/**"
                ).permitAll()

                // ==================================
                // 3. API ADMIN - CHỈ ADMIN
                // ==================================

                .requestMatchers("/api/admin/**")
                    .hasRole("ADMIN")

                // ==================================
                // 4. XEM SẢN PHẨM VÀ THƯ VIỆN ẢNH
                // ==================================

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/products",
                    "/api/products/*",
                    "/api/products/*/variants",
                    "/api/products/*/images"
                ).permitAll()

                // ==================================
                // 5. XEM DANH MỤC CÔNG KHAI
                // ==================================

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/categories"
                ).permitAll()

                // ==================================
                // 6. ADMIN THÊM SẢN PHẨM
                // ==================================

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/products",
                    "/api/products/**"
                ).hasRole("ADMIN")

                // ==================================
                // 7. ADMIN SỬA SẢN PHẨM
                // ==================================

                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/products/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/products/**"
                ).hasRole("ADMIN")

                // ==================================
                // 8. ADMIN XÓA SẢN PHẨM
                // ==================================

                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/products/**"
                ).hasRole("ADMIN")

                // ==================================
                // 9. ADMIN QUẢN LÝ DANH MỤC
                // ==================================

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/categories",
                    "/api/categories/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/categories/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/categories/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/categories/**"
                ).hasRole("ADMIN")

                // ==================================
                // 10. ADMIN QUẢN LÝ SIZE, TỒN KHO
                // ==================================

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/variants",
                    "/api/variants/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/variants/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/variants/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/variants/**"
                ).hasRole("ADMIN")

                // ==================================
                // 11. API CÒN LẠI PHẢI ĐĂNG NHẬP
                // ==================================

                .anyRequest().authenticated()
            )

            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(
                    new HttpStatusEntryPoint(
                        HttpStatus.UNAUTHORIZED
                    )
                )
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    // ==========================================
    // 3. CORS CHO REACT
    // ==========================================

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration =
            new CorsConfiguration();

        
configuration.setAllowedOrigins(
    List.of(
        "http://localhost:5173",
        "http://127.0.0.1:5173",
        "http://192.168.204.101:5173"
    )
);


        configuration.setAllowedMethods(
            List.of(
                "GET",
                "POST",
                "PUT",
                "PATCH",
                "DELETE",
                "OPTIONS"
            )
        );

        configuration.setAllowedHeaders(
            List.of(
                "Authorization",
                "Content-Type"
            )
        );

        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
            "/**",
            configuration
        );

        return source;
    }
}
