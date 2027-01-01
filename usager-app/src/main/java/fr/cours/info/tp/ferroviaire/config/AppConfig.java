package fr.cours.info.tp.ferroviaire.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.thymeleaf.spring6.templateresolver.SpringResourceTemplateResolver;
import org.thymeleaf.templatemode.TemplateMode;

/**
 * Configure Thymeleaf et le client REST de l'application de gestion.
 */
@Configuration
public class AppConfig {

    /** Cherche les vues dans WEB-INF/templates au lieu du répertoire par défaut. */
    @Bean
    public SpringResourceTemplateResolver defaultTemplateResolver() {
        SpringResourceTemplateResolver resolver = new SpringResourceTemplateResolver();
        resolver.setPrefix("classpath:/WEB-INF/templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode(TemplateMode.HTML);
        resolver.setCharacterEncoding("UTF-8");
        return resolver;
    }

    @Bean
    public RestClient gestionRestClient(@Value("${gestion.url}") String url) {
        return RestClient.create(url);
    }
}
