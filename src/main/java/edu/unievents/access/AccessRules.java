package edu.unievents.access;

import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import jakarta.servlet.DispatcherType;

@Configuration
public class AccessRules {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain siteSecurity(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(rules -> rules
                .dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD).permitAll()
                .requestMatchers("/signin", "/css/**", "/error").permitAll()
                .requestMatchers("/organizer", "/organizer/**").hasRole("STAFF")
                .requestMatchers("/directory", "/directory/**", "/bookings", "/bookings/**").hasRole("STUDENT")
                .requestMatchers("/data/**").hasAnyRole("STUDENT", "STAFF")
                .anyRequest().authenticated())
            .formLogin(login -> login.loginPage("/signin")
                    .loginProcessingUrl("/signin")
                    .usernameParameter("email")
                    .defaultSuccessUrl("/", true)
                    .failureUrl("/signin?error")
                    .permitAll())
            .logout(logout -> logout.logoutUrl("/signout")
                    .logoutSuccessUrl("/signin?logout"))
            .exceptionHandling(errors -> errors.accessDeniedPage("/forbidden"));
        return http.build();
    }
}
