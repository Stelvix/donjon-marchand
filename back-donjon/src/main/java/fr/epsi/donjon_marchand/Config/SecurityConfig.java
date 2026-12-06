package fr.epsi.donjon_marchand.Config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // mots de passe stockés hachés en BCrypt, jamais en clair dans le dépôt
    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails marchand = User.withUsername("dragan")
                .password("$2a$10$rqh26C/2ixo5wwLja2ANoeHZ.Jfu8v1My4j/ml5fM68ij2NvXYH06")
                .roles("MARCHAND")
                .build();
        UserDetails aventurier = User.withUsername("aventurier")
                .password("$2a$10$ubGxp9JCEnV4vuc3hIERiON9gn/r/DiJs0qkCuPVXP2ETX8dDVhxO")
                .roles("AVENTURIER")
                .build();
        return new InMemoryUserDetailsManager(marchand, aventurier);
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                // Protection CSRF le front, le jeton est mis dans un cookie
                .csrf(csrf -> csrf
                        .spa()
                        // Pas de CSRF pour la console H2 sinon elle ne marche plus
                        .ignoringRequestMatchers("/h2-console/**"))
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .authorizeHttpRequests(auth -> auth
                        // Swagger accessible sans login
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        // Le front doit pouvoir récupérer le jeton avant de se connecter
                        .requestMatchers("/api/public/**").permitAll()
                        // Sans ça une erreur CSRF est renvoyée en 401
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/api/**").hasRole("MARCHAND")
                        // tout le reste demande les credentials
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults())
                .formLogin(form -> form
                        // Connexion réussie : 200
                        .successHandler((request, response, authentication) ->
                                response.setStatus(HttpServletResponse.SC_OK))
                        // Échec : 401
                        .failureHandler((request, response, exception) ->
                                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED)))
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                // 200 au lieu d'une redirection
                .logout(logout -> logout
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler()));
        return http.build();
    }
}
