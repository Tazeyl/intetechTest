package sokolov.spring.intertechtest.service;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
public class PythonEngine implements sokolov.spring.intertechtest.service.ScriptEngine {

    private final ScriptEngine engine;

    public PythonEngine(ScriptEngineManager manager) {
        this.engine = manager.getEngineByName("python");
        // Примечание: для Python требуется Jython на classpath
    }

    @Override
    public boolean supports(String language) {
        return "py".equalsIgnoreCase(language) ||
                "python".equalsIgnoreCase(language);
    }

    @Override
    public CompletableFuture<CalculationResult> execute(String function, int x, int uniq) {
        return CompletableFuture.supplyAsync(() -> {
            long startTime = System.currentTimeMillis();

            if (engine == null) {
                return CalculationResult.failure(x,"Python engine not available", 0);
            }

            try {
                // Для Python оборачиваем функцию в lambda
                String script = String.format(
                        "import math\n" +
                                "f = %s\n" +
                                "result = f(%d)",
                        function, x
                );

                engine.eval(script);
                Object result = engine.get("result");

                long executionTime = System.currentTimeMillis() - startTime;
                double value = ((Number) result).doubleValue();

                return CalculationResult.success(x, value, executionTime);

            } catch (ScriptException e) {
                log.error("Python execution error for x={}: {}", x, e.getMessage());
                long executionTime = System.currentTimeMillis() - startTime;
                return CalculationResult.failure(x, e.getMessage(), executionTime);
            }
        });
    }
}
