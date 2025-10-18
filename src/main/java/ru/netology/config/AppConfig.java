package ru.netology.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import ru.netology.repository.InMemoryPostRepository;
import ru.netology.repository.PostRepository;

@Configuration
@ComponentScan(basePackages = "ru.netology")
public class AppConfig {

    @Bean
    public PostRepository postRepository() {
        return new InMemoryPostRepository();
    }
}
