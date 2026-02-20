package io.novelis.blogplatform;

import io.novelis.blogplatform.article.entity.Article;
import io.novelis.blogplatform.article.repository.ArticleRepository;
import io.novelis.blogplatform.user.entity.Role;
import io.novelis.blogplatform.user.entity.User;
import io.novelis.blogplatform.user.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
    @EnableJpaAuditing
public class BlogPlatformApplication {

    public static void main(String[] args) {

        SpringApplication.run(BlogPlatformApplication.class, args);


    }

//    @Bean
//    CommandLineRunner testData(UserRepository userRepository,
//                               ArticleRepository articleRepository) {
//        return args -> {
//
//            User user = User.builder()
//                    .username("imad")
//                    .email("imad@gmail.com")
//                    .password("123")
//                    .role(Role.AUTHOR)
//                    .build();
//
//            userRepository.save(user);
//
//                Article article = Article.builder()
//                    .title("Mon premier article")
//                    .content("Contenu de test")
//                    .slug("mon-premier-article")
//                    .author(user)
//                    .build();
//
//            articleRepository.save(article);
//
//        };
//    }
}
