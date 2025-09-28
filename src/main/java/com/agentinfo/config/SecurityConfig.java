package com.agentinfo.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Autowired
    private JwtFilter jwtFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.cors().and().csrf().disable()
                .authorizeHttpRequests(auth -> auth
                        .antMatchers("/api/login", "/api/register").permitAll()
                        .antMatchers("/api/agents").permitAll()
                        .antMatchers(HttpMethod.PUT, "/api/agents/**/renew").hasRole("ADMIN")
                        .antMatchers("/api/products").permitAll()
                        .antMatchers(HttpMethod.GET, "/api/products/**").permitAll()
                        .antMatchers(HttpMethod.GET, "/uploads/**").permitAll()
                        .antMatchers(HttpMethod.POST, "/api/upload").authenticated()
                        .antMatchers(HttpMethod.POST, "/api/applications").hasRole("USER")
                        .antMatchers(HttpMethod.GET, "/api/applications/my").hasRole("USER")
                        .antMatchers(HttpMethod.PUT, "/api/applications/**").hasRole("ADMIN")
                        .antMatchers("/api/applications").permitAll()
                        .antMatchers("/api/statistics/**").permitAll()
                        .antMatchers(HttpMethod.DELETE, "/api/agents/**").permitAll()
                        .antMatchers(HttpMethod.POST, "/api/products").hasRole("ADMIN")
                        .antMatchers(HttpMethod.PUT, "/api/products/**").hasRole("ADMIN")
                        .antMatchers(HttpMethod.DELETE, "/api/products/**").hasRole("ADMIN")
                        // 账号管理接口仅管理员可访问
                        .antMatchers("/api/accounts/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS);

        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
