package com.gomilkyway.profile.adari.configs;
import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class WebSecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.cors(withDefaults()).csrf(withDefaults())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/admin/**", "/newadmin/**").hasAuthority("ADMIN")
                .requestMatchers("/members", "/members/**").authenticated()
                .requestMatchers("/register", "/allusers", "/actuator/**").denyAll()
                .requestMatchers(HttpMethod.GET, "/", "/login", "/error", "/status", "/get/allpages", "/uimages/**", "/main/**", "/webjars/**", "/css/**", "/js/**", "/images/**", "/favicon.ico", "/assets/**", "/font/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/login").permitAll()
                .anyRequest().denyAll())
            .formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/admin/", false))
            .logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/login?logout"))
            .headers(headers -> headers.frameOptions(frame -> frame.deny())
                .contentTypeOptions(withDefaults()).referrerPolicy(ref -> ref.policy(org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy.SAME_ORIGIN)));
        return http.build();
    }
    @Bean
    CorsConfigurationSource corsConfigurationSource(@Value("${ariadari.allowed-origins}") String origins) {
        CorsConfiguration c = new CorsConfiguration();
        c.setAllowedOrigins(Arrays.stream(origins.split(",")).map(String::trim).toList());
        c.setAllowedMethods(List.of("GET", "HEAD", "OPTIONS"));
        c.setAllowedHeaders(List.of("Content-Type", "Accept"));
        c.setAllowCredentials(false); c.setMaxAge(600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/get/**", c); source.registerCorsConfiguration("/uimages/**", c);
        return source;
    }
}
