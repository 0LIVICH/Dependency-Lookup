package ru.netology.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.netology.repository.InMemoryPostRepository;
import ru.netology.repository.PostRepository;

@Configuration
public class AppConfig {

    @Bean
    public PostRepository postRepository() {
        return new InMemoryPostRepository();
    }
}
