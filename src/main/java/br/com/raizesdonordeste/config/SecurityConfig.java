package br.com.raizesdonordeste.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuração de segurança da API.
 * Aqui eu libero apenas o Swagger, o login e o cadastro de cliente; todo o resto exige autenticação.
 * Os erros 401 e 403 saem no JSON padrão. A validação do token JWT entra na Fase 4.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filtroDeSeguranca(HttpSecurity http, ErroSegurancaHandler erroSeguranca)
            throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(erros -> erros
                        .authenticationEntryPoint(erroSeguranca)
                        .accessDeniedHandler(erroSeguranca))
                .authorizeHttpRequests(regras -> regras
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/login", "/usuarios").permitAll()
                        .anyRequest().authenticated());
        return http.build();
    }
}
