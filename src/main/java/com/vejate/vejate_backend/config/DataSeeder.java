package com.vejate.vejate_backend.config;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.vejate.vejate_backend.entity.Role;
import com.vejate.vejate_backend.entity.Usuario;
import com.vejate.vejate_backend.repository.UsuarioRepository;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner init(UsuarioRepository repo, PasswordEncoder encoder) {
        return args -> {

            if (repo.findByEmail("admin@vejate.com").isEmpty()) {
                Usuario admin = new Usuario();
                admin.setNome("Admin");
                admin.setEmail("admin@vejate.com");

                // 🔐 senha criptografada
                admin.setSenha(encoder.encode("123456"));

                admin.setRole(Role.ADMIN);
                admin.setSaldo(new BigDecimal("0.00"));

                repo.save(admin);
            }

            if (repo.findByEmail("cliente@vejate.com").isEmpty()) {
                Usuario cli = new Usuario();
                cli.setNome("Cliente Demo");
                cli.setEmail("cliente@vejate.com");

                // 🔐 senha criptografada
                cli.setSenha(encoder.encode("123456"));

                cli.setRole(Role.CLIENTE);
                cli.setSaldo(new BigDecimal("80.00"));;

                repo.save(cli);
            }
        };
    }
}