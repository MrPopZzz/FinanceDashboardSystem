package org.zorvyn.finance.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.zorvyn.finance.security.JwtAuthFilter;
import org.zorvyn.finance.security.UserDetailsServiceImpl;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

	private final JwtAuthFilter jwtAuthFilter;
	private final UserDetailsServiceImpl userDetailsServiceImpl;
	
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			.csrf(AbstractHttpConfigurer::disable)
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.authorizeHttpRequests(auth -> auth
						// Public endpoints
						.requestMatchers("/api/auth/**").permitAll()
						
						// Admin only endpoints
						.requestMatchers("/api/users/**").hasRole("ADMIN")
						.requestMatchers(HttpMethod.POST, "/api/transactions/**").hasRole("ADMIN")
						.requestMatchers(HttpMethod.PUT, "/api/transactions/**").hasRole("ADMIN")
						.requestMatchers(HttpMethod.DELETE, "/api/transactions/**").hasRole("ADMIN")
						
						// Admin + Analyst endpoints
						.requestMatchers(HttpMethod.GET, "/api/transactions/**").hasAnyRole("ADMIN", "ANALYST")
						.requestMatchers(HttpMethod.GET, "/api/dashboard/**").hasAnyRole("ADMIN", "ANALYST")
						
						// Swagger api endpoint
						.requestMatchers(
							    "/swagger-ui.html",
							    "/swagger-ui/**",
							    "/api-docs/**"
						).permitAll()
						
						// Everything else requires authentication at minimum
						.anyRequest().authenticated()
					)
			.exceptionHandling(ex -> ex
				    .accessDeniedHandler((request, response, accessDeniedException) -> {
				        response.setStatus(HttpStatus.FORBIDDEN.value());
				        response.setContentType("application/json");
				        response.getWriter().write(
				            "{\"status\":403,\"error\":\"Forbidden\"," +
				            "\"message\":\"You do not have permission to perform this action\"," +
				            "\"details\":null}"
				        );
				    })
				    .authenticationEntryPoint((request, response, authException) -> {
				        response.setStatus(HttpStatus.UNAUTHORIZED.value());
				        response.setContentType("application/json");
				        response.getWriter().write(
				            "{\"status\":401,\"error\":\"Unauthorized\"," +
				            "\"message\":\"Authentication required\"," +
				            "\"details\":null}"
				        );
				    })
				)
			.authenticationProvider(authenticationProvider())
			.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
		
		return http.build();
	}
	
	@Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsServiceImpl);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
