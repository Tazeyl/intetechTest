package sokolov.spring.intertechtest.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import sokolov.spring.intertechtest.model.CalculationConfig;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

@Configuration
public class AppConfig {

    @Value("classpath:config.json")
    private Resource configResource;

    private CalculationConfig calculationConfig;

    @PostConstruct
    public void loadConfig() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        calculationConfig = mapper.readValue(configResource.getInputStream(), CalculationConfig.class);
    }

    @Bean
    public CalculationConfig calculationConfig() {
        return calculationConfig;
    }
}
