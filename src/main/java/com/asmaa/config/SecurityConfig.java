package com.asmaa.config;

import com.asmaa.services.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserService userService;

    public SecurityConfig(@Lazy UserService userService) {
        this.userService = userService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            var user = userService.findByEmail(username);
            if (user == null) {
                throw new UsernameNotFoundException("Utilisateur non trouvé");
            }
            UserDetails details = org.springframework.security.core.userdetails.User.builder()
                    .username(user.getEmail())
                    .password(user.getPassword())
                    .disabled(!user.getActif())
                    .roles(user.getRole().name())
                    .build();
            return details;
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Vaadin resources must be first - allow all Vaadin static resources (case-insensitive)
                        .requestMatchers("/VAADIN/**", "/vaadin/**", "/Vaadin/**", "/VAADIN/**", 
                                        "/build/**", "/Build/**", "/BUILD/**",
                                        "/frontend/**", "/Frontend/**", "/FRONTEND/**",
                                        "/themes/**", "/Themes/**", "/THEMES/**",
                                        "/sw.js", "/manifest.webmanifest", "/offline.html", 
                                        "/icons/**", "/Icons/**", "/ICONS/**",
                                        "/PUSH/**", "/Push/**", "/push/**",
                                        "/UIDL/**", "/Uidl/**", "/uidl/**").permitAll()
                        // Public pages
                        .requestMatchers("/", "/home", "/login", "/register", "/forgot-password", "/events", "/event/**").permitAll()
                        // H2 console and static resources
                        .requestMatchers("/h2-console/**", "/images/**").permitAll()
                        // Protected routes
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/organizer/**").hasAnyRole("ADMIN", "ORGANIZER")
                        .requestMatchers("/dashboard/**", "/my-reservations/**", "/profile/**").hasAnyRole("CLIENT", "ORGANIZER", "ADMIN")
                        .anyRequest().authenticated()
                )
                .headers(headers -> headers
                        .frameOptions(frame -> frame.sameOrigin())
                        .contentSecurityPolicy(csp -> csp.policyDirectives(
                                "default-src 'self' 'unsafe-inline' 'unsafe-eval' data: blob:; " +
                                "script-src 'self' 'unsafe-inline' 'unsafe-eval'; " +
                                "style-src 'self' 'unsafe-inline'; " +
                                "img-src 'self' data: blob: https://images.unsplash.com https://picsum.photos https://fastly.picsum.photos https://*.unsplash.com https://*.picsum.photos; " +
                                "font-src 'self' data:; " +
                                "connect-src 'self' ws: wss:"
                        ))
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/events", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/")
                        .permitAll()
                )
                .exceptionHandling(exceptions -> exceptions
                        .accessDeniedHandler(accessDeniedHandler())
                )
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return (HttpServletRequest request, HttpServletResponse response, 
                AccessDeniedException accessDeniedException) -> {
            // Redirect to home page with error message
            response.sendRedirect("/?error=access_denied");
        };
    }
}


