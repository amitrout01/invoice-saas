//package com.ambika.invoiceSaas.config;
//
//import com.ambika.invoiceSaas.security.JwtAuthenticationEntryPoint;
//import com.ambika.invoiceSaas.security.JwtAuthenticationFilter;
//import com.ambika.invoiceSaas.security.CustomUserDetailsService;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.authentication.AuthenticationProvider;
//import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
//import org.springframework.security.config.Customizer;
//import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
//import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.http.SessionCreationPolicy;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.web.AuthenticationEntryPoint;
//import org.springframework.security.web.SecurityFilterChain;
//import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
//
//@Configuration
//@EnableMethodSecurity
//public class SecurityConfig {
//
//	private final JwtAuthenticationFilter jwtAuthenticationFilter;
//
//	private final CustomUserDetailsService customUserDetailsService;
//
//	private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
//
//	public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
//			CustomUserDetailsService customUserDetailsService,
//			JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint) {
//
//		this.jwtAuthenticationFilter = jwtAuthenticationFilter;
//		this.customUserDetailsService = customUserDetailsService;
//		this.jwtAuthenticationEntryPoint = jwtAuthenticationEntryPoint;
//	}
//
//	@Bean
//	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//		http.csrf(csrf -> csrf.disable()).cors(Customizer.withDefaults()).sessionManagement(session ->
//				session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//				.exceptionHandling(exception ->
//				exception.authenticationEntryPoint(jwtAuthenticationEntryPoint))
//				.authorizeHttpRequests(auth ->auth
//						// Public APIs
//						.requestMatchers("/api/auth/**", "/swagger-ui/**", "/v3/api-docs/**", "/actuator/health")
//						.permitAll()
//						// Everything else
//						.anyRequest().authenticated())
//				.authenticationProvider(authenticationProvider())
//				.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
//		return http.build();
//	}
//
//	@Bean
//	AuthenticationProvider authenticationProvider() {
//
//		DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
//
//		provider.setUserDetailsService(customUserDetailsService);
//
//		provider.setPasswordEncoder(passwordEncoder());
//
//		return provider;
//	}
//
//	@Bean
//	PasswordEncoder passwordEncoder() {
//
//		return new BCryptPasswordEncoder();
//	}
//
//	@Bean
//	AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
//
//		return configuration.getAuthenticationManager();
//	}
//
//	@Bean
//	AuthenticationEntryPoint authenticationEntryPoint() {
//
//		return jwtAuthenticationEntryPoint;
//	}
//
//}