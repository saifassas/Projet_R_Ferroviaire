package fr.cours.info.tp.ferroviaire.config;

import fr.cours.info.tp.ferroviaire.cartographie.CartographieService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.thymeleaf.spring6.templateresolver.SpringResourceTemplateResolver;
import org.thymeleaf.templatemode.TemplateMode;

/**
 * Configure Thymeleaf et met à disposition le service de cartographie-lib.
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
    public CartographieService cartographieService() {
        return new CartographieService();
    }
}
