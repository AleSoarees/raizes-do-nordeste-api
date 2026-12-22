package br.com.raizesdonordeste.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuração de segurança da API.
 * Aqui eu libero apenas o Swagger, o login e o cadastro de cliente; todo o resto exige token JWT.
 * Também defino quais perfis acessam cada rota. Os erros 401 e 403 saem no JSON padrão.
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
                .oauth2ResourceServer(oauth -> oauth
                        .authenticationEntryPoint(erroSeguranca)
                        .accessDeniedHandler(erroSeguranca)
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(conversorDePerfil())))
                .authorizeHttpRequests(regras -> regras
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/login", "/usuarios").permitAll()
                        .requestMatchers(HttpMethod.POST, "/pedidos", "/pagamentos").hasAnyRole("CLIENTE", "ATENDENTE")
                        .requestMatchers(HttpMethod.PATCH, "/pedidos/*/status")
                        .hasAnyRole("CLIENTE", "ATENDENTE", "COZINHA", "GERENTE")
                        .requestMatchers("/estoque", "/estoque/**").hasRole("GERENTE")
                        .anyRequest().authenticated());
        return http.build();
    }

    private JwtAuthenticationConverter conversorDePerfil() {
        JwtGrantedAuthoritiesConverter perfis = new JwtGrantedAuthoritiesConverter();
        perfis.setAuthoritiesClaimName("perfil");
        perfis.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter conversor = new JwtAuthenticationConverter();
        conversor.setJwtGrantedAuthoritiesConverter(perfis);
        return conversor;
    }
}