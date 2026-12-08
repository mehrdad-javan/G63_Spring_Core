package se.lexicon.wallet.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.PropertySource;

@ComponentScan("se.lexicon.*")
@PropertySource("classpath:application.properties")
// @Component: generic stereotype annotation for any spring-managed component
// @Service
// @Repository
// @RestController
// @Controller
public class AnnotationAppConfig {

}
