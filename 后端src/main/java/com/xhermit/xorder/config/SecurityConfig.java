package com.xhermit.xorder.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. 关闭CSRF防护（开发环境必关，否则POST/PUT/DELETE都会403）
                .csrf(csrf -> csrf.disable())

                // 2. 放行登录/注册接口（无需认证），其他接口按需配置
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/user/login", "/user/register").permitAll() // 放行登录/注册
                        .requestMatchers("/doc.html", "/webjars/**", "/v3/api-docs/**").permitAll() // 放行Swagger
                        .anyRequest().permitAll() // 开发环境：所有请求都放行（生产环境需调整）
                )

                // 3. 关闭默认的表单登录/HTTP Basic认证（避免干扰）
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable());

        return http.build();
    }
}