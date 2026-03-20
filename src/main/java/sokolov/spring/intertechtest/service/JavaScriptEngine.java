package sokolov.spring.intertechtest.service;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.script.Invocable;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
public class JavaScriptEngine implements sokolov.spring.intertechtest.service.ScriptEngine {

    private final ScriptEngine engine;

    public JavaScriptEngine(ScriptEngineManager manager) {
        ScriptEngine engine1;
        engine1 = manager.getEngineByName("nashorn");
        if (engine1 == null) {
            // Fallback для новых версий Java
            engine1 = manager.getEngineByName("JavaScript");
        }
        this.engine = engine1;
    }

    @Override
    public boolean supports(String language) {
        return "js".equalsIgnoreCase(language) ||
                "javascript".equalsIgnoreCase(language);
    }

    @Override
    public CompletableFuture<CalculationResult> execute(String function, int x, int uniq) {
        return CompletableFuture.supplyAsync(() -> {
            long startTime = System.currentTimeMillis();
            try {
                // Компилируем функцию
                String funcName = "f_"+uniq;

                engine.eval("var "+funcName+" = " + function);
                Invocable invocable = (Invocable) engine;

                // Вызываем функцию
                Object result = invocable.invokeFunction(funcName, x);

                long executionTime = System.currentTimeMillis() - startTime;

                // Конвертируем в double
                double value = ((Number) result).doubleValue();

                return CalculationResult.success(x, value, executionTime);

            } catch (ScriptException | NoSuchMethodException e) {
                log.error("JavaScript execution error for x={}: {}", x, e.getMessage());
                long executionTime = System.currentTimeMillis() - startTime;
                return CalculationResult.failure(x,e.getMessage(), executionTime);
            }
        });
    }
}
