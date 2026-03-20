package sokolov.spring.intertechtest.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.script.ScriptEngineManager;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class ScriptEngineFactory {

    private final List<ScriptEngine> engines;
    private final ScriptEngineManager scriptEngineManager;

    // Исправленный конструктор - Spring автоматически внедрит оба бина
    public ScriptEngineFactory(
            List<ScriptEngine> engines,
            ScriptEngineManager scriptEngineManager) {
        this.engines = engines;
        this.scriptEngineManager = scriptEngineManager;
        init();
        log.info("ScriptEngineFactory initialized with {} engines", engines.size());
    }

    private void init() {
        // Инициализация engineMap если нужно
        engines.forEach(engine -> {
            // Можно добавить в map по языку
            log.debug("Registered engine: {}", engine.getClass().getSimpleName());
        });
    }

    public ScriptEngine getEngine(String functionText) {
        String language = detectLanguage(functionText);

        return engines.stream()
                .filter(engine -> engine.supports(language))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No engine found for language: " + language));
    }

    private String detectLanguage(String functionText) {
        String trimmed = functionText.trim();

        if (trimmed.startsWith("def ") || trimmed.contains("lambda ")) {
            return "python";
        } else if (trimmed.startsWith("function") ||
                trimmed.contains("=>") ||
                trimmed.contains("Math.")) {
            return "js";
        }

        // По умолчанию JS как наиболее распространенный
        return "js";
    }

    // Добавляем метод для получения ScriptEngineManager если нужно
    public ScriptEngineManager getScriptEngineManager() {
        return scriptEngineManager;
    }
}
