package cr.ac.ufidelitas.tcu.sistema_comedor_adecuaciones.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/css/**", "/login").permitAll()

                        // Expediente
                        .requestMatchers(HttpMethod.GET, "/estudiantes/nuevo").hasAnyRole("ADMINISTRATIVO", "DIRECCION", "SUBDIRECCION")
                        .requestMatchers(HttpMethod.POST, "/estudiantes/guardar").hasAnyRole("ADMINISTRATIVO", "DIRECCION", "SUBDIRECCION")
                        .requestMatchers(HttpMethod.GET, "/estudiantes/*/editar").hasAnyRole("ADMINISTRATIVO", "DIRECCION", "SUBDIRECCION")
                        .requestMatchers(HttpMethod.POST, "/estudiantes/*/actualizar").hasAnyRole("ADMINISTRATIVO", "DIRECCION", "SUBDIRECCION")
                        .requestMatchers(HttpMethod.POST, "/estudiantes/*/estado").hasAnyRole("ADMINISTRATIVO", "DIRECCION", "SUBDIRECCION")
                        .requestMatchers(HttpMethod.POST, "/estudiantes/*/encargados", "/estudiantes/*/encargados/*/quitar").hasAnyRole("ADMINISTRATIVO", "DIRECCION", "SUBDIRECCION")
                        .requestMatchers(HttpMethod.GET, "/estudiantes/*").hasAnyRole("ADMINISTRATIVO", "DIRECCION", "SUBDIRECCION")

                        // Adecuaciones
                        .requestMatchers(HttpMethod.GET, "/estudiantes/*/adecuaciones/nueva").hasRole("DOCENTE_APOYO")
                        .requestMatchers(HttpMethod.POST, "/estudiantes/*/adecuaciones/guardar").hasRole("DOCENTE_APOYO")
                        .requestMatchers(HttpMethod.GET, "/estudiantes/*/adecuaciones/reporte").hasAnyRole("DOCENTE_APOYO", "DIRECCION", "SUBDIRECCION")
                        .requestMatchers(HttpMethod.GET, "/estudiantes/*/adecuaciones").hasAnyRole("DOCENTE_APOYO", "DIRECCION", "SUBDIRECCION")

                        // Comedor
                        .requestMatchers(HttpMethod.POST, "/estudiantes/*/comedor/registrar").hasAnyRole("ADMINISTRATIVO", "COMEDOR")
                        .requestMatchers(HttpMethod.GET, "/estudiantes/*/comedor").hasAnyRole("ADMINISTRATIVO", "COMEDOR", "DIRECCION", "SUBDIRECCION")
                        .requestMatchers("/comedor/escaner/**").hasAnyRole("ADMINISTRATIVO", "COMEDOR")
                        .requestMatchers("/comedor/reportes/**").hasAnyRole("ADMINISTRATIVO", "COMEDOR", "DIRECCION", "SUBDIRECCION")

                        // Carnets y administración
                        .requestMatchers("/carnets/**").hasAnyRole("ADMINISTRATIVO", "DIRECCION", "SUBDIRECCION")
                        .requestMatchers("/admin/**").hasAnyRole("DIRECCION", "SUBDIRECCION")

                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/estudiantes", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .exceptionHandling(ex -> ex.accessDeniedPage("/acceso-denegado"))
                .csrf(csrf -> csrf.disable());
        return http.build();
    }
}