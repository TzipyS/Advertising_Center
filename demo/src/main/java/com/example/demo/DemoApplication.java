package com.example.demo;

import com.example.demo.Models.Packages;
import com.example.demo.Repositories.PackagesRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.CorsRegistry;//CORS
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;//files
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;//routes

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@SpringBootApplication
public class DemoApplication implements WebMvcConfigurer {

    @Value("${app.upload-dir:./runtime/uploads}")
    private String uploadDir;

    @Value("${app.allowed-origins:http://localhost:3000,http://127.0.0.1:3000}")
    private List<String> allowedOrigins;

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

    @Bean
    CommandLineRunner initDatabase(PackagesRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new Packages(1, 100, 7));
                repository.save(new Packages(2, 500, 30));
                System.out.println("Packages initialized!");
            }
        };
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(uploadPath.toUri().toString());
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns(allowedOrigins.toArray(String[]::new))
                .allowedMethods("GET", "POST", "OPTIONS");
    }
}
