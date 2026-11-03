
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
            // Cho phép React kết nối Backend
            .cors(cors -> cors.configurationSource(
                corsConfigurationSource()
            ))

            // REST API dùng JWT
            .csrf(csrf -> csrf.disable())

            // Không sử dụng HTTP Session
            .sessionManagement(session -> session
                .sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            // ==================================
            // PHÂN QUYỀN API
            // ==================================

            .authorizeHttpRequests(auth -> auth

                // ----------------------------------
                // 1. AUTHENTICATION CÔNG KHAI
                // ----------------------------------

                .requestMatchers(
                    "/api/auth/register",
                    "/api/auth/login",
                    "/error"
                ).permitAll()

                // ----------------------------------
                // 2. API ADMIN
                // ----------------------------------

                .requestMatchers("/api/admin/**")
                    .hasRole("ADMIN")

                // ----------------------------------
                // 3. XEM SẢN PHẨM CÔNG KHAI
                // ----------------------------------

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/products",
                    "/api/products/*",
                    "/api/products/*/variants"
                ).permitAll()

                // ----------------------------------
                // 4. XEM DANH MỤC CÔNG KHAI
                // ----------------------------------

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/categories"
                ).permitAll()

                // ----------------------------------
                // 5. CHỈ ADMIN ĐƯỢC THÊM SẢN PHẨM
                // ----------------------------------

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/products",
                    "/api/products/**"
                ).hasRole("ADMIN")

                // ----------------------------------
                // 6. CHỈ ADMIN ĐƯỢC SỬA SẢN PHẨM
                // ----------------------------------

                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/products/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/products/**"
                ).hasRole("ADMIN")

                // ----------------------------------
                // 7. CHỈ ADMIN ĐƯỢC XÓA SẢN PHẨM
                // ----------------------------------

                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/products/**"
                ).hasRole("ADMIN")

                // ----------------------------------
                // 8. CHỈ ADMIN QUẢN LÝ DANH MỤC
                // ----------------------------------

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

                // ----------------------------------
                // 9. CHỈ ADMIN QUẢN LÝ BIẾN THỂ
                // ----------------------------------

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

                // ----------------------------------
                // 10. CÁC API CÒN LẠI PHẢI ĐĂNG NHẬP
                // ----------------------------------

                .anyRequest().authenticated()
            )

            // ==================================
            // XỬ LÝ LỖI AUTHENTICATION
            // ==================================

            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(
                    new HttpStatusEntryPoint(
                        HttpStatus.UNAUTHORIZED
                    )
                )
            )

            // ==================================
            // JWT AUTHENTICATION FILTER
            // ==================================

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    // ==========================================
    // 3. CẤU HÌNH CORS CHO REACT
    // ==========================================

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration =
            new CorsConfiguration();

        configuration.setAllowedOrigins(
            List.of("http://localhost:5173")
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
