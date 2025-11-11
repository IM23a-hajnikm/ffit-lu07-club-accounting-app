package ch.bzz.config;

import org.openapitools.jackson.nullable.JsonNullableModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilderCustomizer;

@Configuration
public class NullableConfig {

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer jsonNullableModuleCustomizer() {
        return builder -> builder.modulesToInstall(new JsonNullableModule());
    }
}
