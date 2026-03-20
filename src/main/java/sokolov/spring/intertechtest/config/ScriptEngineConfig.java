package sokolov.spring.intertechtest.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.script.ScriptEngineManager;


@Configuration
public class ScriptEngineConfig {

    @Bean
    @Primary
    public ScriptEngineManager scriptEngineManager() {
        ScriptEngineManager manager = new ScriptEngineManager();

        // Проверяем доступные движки
        System.out.println("Available script engines:");
        manager.getEngineFactories().forEach(factory ->
                System.out.println(" - " + factory.getEngineName() +
                        " (" + factory.getLanguageName() + ")")
        );

        return manager;
    }

}
