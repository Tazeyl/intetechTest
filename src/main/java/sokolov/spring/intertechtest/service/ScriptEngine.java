package sokolov.spring.intertechtest.service;

import java.util.concurrent.CompletableFuture;

public interface ScriptEngine {
    /**
     * Выполняет функцию с заданным аргументом
     * @param function текст функции
     * @param x аргумент
     * @return результат вычисления или сообщение об ошибке
     */
    CompletableFuture<CalculationResult> execute(String function, int x, int uniq);

    /**
     * Проверяет, поддерживается ли язык
     */
    boolean supports(String language);

    @lombok.Value
    class CalculationResult {
        int interaction;
        double value;
        long executionTimeMs;
        String error;

        public boolean isError() {
            return error != null;
        }

        public static CalculationResult success(int interaction, double value, long time) {
            return new CalculationResult(interaction,value, time, null);
        }

        public static CalculationResult failure(int interaction,String error, long time) {
            return new CalculationResult(interaction,0, time, error);
        }
    }
}
