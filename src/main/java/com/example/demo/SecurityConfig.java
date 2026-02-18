package com.example.demo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final CustomOAuth2UserService customOAuth2UserService;
    private final OAuth2SuccessHandler oauth2SuccessHandler;

    public SecurityConfig(JwtUtil jwtUtil,
                          UserRepository userRepository,
                          CustomOAuth2UserService customOAuth2UserService,
                          OAuth2SuccessHandler oauth2SuccessHandler) {
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
        this.customOAuth2UserService = customOAuth2UserService;
        this.oauth2SuccessHandler = oauth2SuccessHandler;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            // IF_REQUIRED: OAuth2 state 저장에 세션 허용, JWT API는 stateless로 동작
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
            .and()
            .authorizeHttpRequests(auth -> auth
                .antMatchers("/api/admin/**").hasRole("ADMIN")
                .antMatchers(HttpMethod.GET, "/api/posts/**").permitAll()
                .antMatchers(HttpMethod.GET, "/api/posts/*/comments").permitAll()
                .antMatchers("/api/auth/**").permitAll()
                .antMatchers("/api/sse/**").permitAll()
                .antMatchers("/api/oauth2/**", "/api/login/oauth2/**").permitAll()
                .antMatchers("/actuator/**").permitAll()
                .anyRequest().authenticated()
            )
            .oauth2Login(oauth2 -> oauth2
                .authorizationEndpoint(ae ->
                    ae.baseUri("/api/oauth2/authorization"))
                .redirectionEndpoint(re ->
                    re.baseUri("/api/login/oauth2/code/*"))
                .userInfoEndpoint(ui ->
                    ui.userService(customOAuth2UserService))
                .successHandler(oauth2SuccessHandler)
            )
            .addFilterBefore(
                new JwtAuthFilter(jwtUtil, userRepository),
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
