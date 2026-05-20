package com.example.ticketsystem.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public InMemoryUserDetailsManager users() {

        UserDetails admin = User.withDefaultPasswordEncoder()
                .username("admin")
                .password("admin123")
                .roles("ADMIN")
                .build();

        UserDetails ts = User.withDefaultPasswordEncoder()
                .username("ts")
                .password("ts123")
                .roles("TS")
                .build();

        UserDetails infra = User.withDefaultPasswordEncoder()
                .username("infra")
                .password("infra123")
                .roles("INFRA")
                .build();

        UserDetails internal = User.withDefaultPasswordEncoder()
                .username("internal")
                .password("internal123")
                .roles("INTERNAL")
                .build();

        return new InMemoryUserDetailsManager(admin, ts, infra, internal);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login").permitAll()
                        .requestMatchers("/").hasRole("ADMIN")
                        .requestMatchers("/ts/**").hasRole("TS")
                        .requestMatchers("/infra/**").hasRole("INFRA")
                        .requestMatchers("/internal/**").hasRole("INTERNAL")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .successHandler((request, response, authentication) -> {
                            var authorities = authentication.getAuthorities();

                            if (authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
                                response.sendRedirect("/");
                            } else if (authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_TS"))) {
                                response.sendRedirect("/ts");
                            } else if (authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_INFRA"))) {
                                response.sendRedirect("/infra");
                            } else {
                                response.sendRedirect("/internal");
                            }
                        })
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login")
                        .permitAll()
                );

        return http.build();
    }
}