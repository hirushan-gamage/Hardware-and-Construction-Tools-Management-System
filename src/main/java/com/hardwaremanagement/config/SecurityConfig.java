package com.hardwaremanagement.config;

import com.hardwaremanagement.model.LoginAuditLog;
import com.hardwaremanagement.repository.LoginAuditLogRepository;
import com.hardwaremanagement.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Collections;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SecurityConfig.class);
    private final UserRepository userRepository;
    private final LoginAuditLogRepository loginAuditLogRepository;

    public SecurityConfig(UserRepository userRepository, LoginAuditLogRepository loginAuditLogRepository) {
        this.userRepository = userRepository;
        this.loginAuditLogRepository = loginAuditLogRepository;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            com.hardwaremanagement.model.User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
            if (!user.isActive()) {
                throw new UsernameNotFoundException("User account is deactivated: " + username);
            }
            return new User(user.getUsername(), user.getPassword(),
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
        };
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService());
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public AuthenticationSuccessHandler successHandler() {
        return new AuthenticationSuccessHandler() {
            @Override
            public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                    Authentication authentication) throws IOException, ServletException {
                String username = authentication.getName();
                String ip = getClientIp(request);
                log.info("Login success: user={}, ip={}", username, ip);
                LoginAuditLog auditLog = LoginAuditLog.builder().username(username).ipAddress(ip)
                        .loginTime(LocalDateTime.now()).success(true).build();
                loginAuditLogRepository.save(auditLog);
                response.sendRedirect(request.getContextPath() + "/dashboard");
            }
        };
    }

    @Bean
    public AuthenticationFailureHandler failureHandler() {
        return new AuthenticationFailureHandler() {
            @Override
            public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                    AuthenticationException exception) throws IOException, ServletException {
                String username = request.getParameter("username");
                String ip = getClientIp(request);
                log.warn("Login failure: user={}, ip={}, reason={}", username, ip, exception.getMessage());
                LoginAuditLog auditLog = LoginAuditLog.builder().username(username != null ? username : "unknown")
                        .ipAddress(ip).loginTime(LocalDateTime.now()).success(false).build();
                loginAuditLogRepository.save(auditLog);
                response.sendRedirect(request.getContextPath() + "/login?error");
            }
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        // Public endpoints
        // ADMIN only endpoints
        // ADMIN + STAFF
        // All others need authentication
        http.authenticationProvider(authenticationProvider()).authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/register", "/forgot-password", "/reset-password", "/catalog/**", "/delivery/track/**")
                .permitAll().requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**", "/uploads/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN").requestMatchers("/products/delete/**").hasRole("ADMIN")
                .requestMatchers("/refunds/**").hasRole("ADMIN").requestMatchers("/reports/**").hasRole("ADMIN")
                .requestMatchers("/employees/**").hasRole("ADMIN").requestMatchers("/payroll/**").hasRole("ADMIN")
                .requestMatchers("/suppliers/**").hasRole("ADMIN").requestMatchers("/purchase-orders/**")
                .hasRole("ADMIN").requestMatchers("/dashboard")
                .hasAnyRole("ADMIN", "STAFF").requestMatchers("/products/**").hasAnyRole("ADMIN", "STAFF")
                .requestMatchers("/pos/**").hasAnyRole("ADMIN", "STAFF").requestMatchers("/deliveries/**")
                .hasAnyRole("ADMIN", "STAFF").anyRequest().authenticated())
                .formLogin(form -> form.loginPage("/login").usernameParameter("username").passwordParameter("password")
                        .successHandler(successHandler()).failureHandler(failureHandler()).permitAll())
                .logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/?logout").permitAll())
                .sessionManagement(session -> session.maximumSessions(1).expiredUrl("/login?expired"));
        return http.build();
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
