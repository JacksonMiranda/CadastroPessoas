package com.attus.pessoas.config;

import com.attus.pessoas.domain.auth.Usuario;
import com.attus.pessoas.domain.auth.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class BootstrapDataConfig {

    private static final Logger log = LoggerFactory.getLogger(BootstrapDataConfig.class);

    @Bean
    CommandLineRunner seedAdminUser(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (!usuarioRepository.existsByUsername("admin")) {
                usuarioRepository.save(new Usuario("admin", passwordEncoder.encode("admin123"), "ADMIN"));
                log.info("[BootstrapDataConfig] Development admin user created username=admin");
            }
        };
    }
}
