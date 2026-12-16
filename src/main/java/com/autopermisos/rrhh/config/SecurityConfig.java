package com.autopermisos.rrhh.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import com.autopermisos.rrhh.seguridad.Usuario;
import com.autopermisos.rrhh.seguridad.UsuarioRepository;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain seguridad(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(new BrowserCsrfTokenHandler()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/css/**", "/error", "/actuator/health/**", "/api/v1/health").permitAll()
                        .anyRequest().hasAnyRole("ANALISTA_RRHH", "RESPONSABLE_RRHH"))
                .formLogin(login -> login.loginPage("/login").defaultSuccessUrl("/inicio", true).permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/login?logout"))
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService usuarios(PasswordEncoder encoder,
            @Value("${app.security.username}") String username,
            @Value("${app.security.password}") String password, UsuarioRepository repository) {
        if (!repository.existsById(username)) {
            repository.saveAndFlush(new Usuario(username, encoder.encode(password), "ANALISTA_RRHH"));
        }
        return nombre -> repository.findById(nombre)
                .map(usuario -> User.withUsername(usuario.getUsername()).password(usuario.getPasswordHash())
                        .roles(usuario.getRol()).build())
                .orElseThrow(() -> new UsernameNotFoundException("Credenciales no válidas"));
    }
}
