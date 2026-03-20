package sokolov.spring.intertechtest.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;
import reactor.core.scheduler.Schedulers;
import sokolov.spring.intertechtest.model.CalculationConfig;
import sokolov.spring.intertechtest.model.OrderedResult;
import sokolov.spring.intertechtest.model.UnorderedResult;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
@RequiredArgsConstructor
public class CalculatorService {

    // Лимиты для буферизации
    private static final int MAX_BUFFER_SIZE = 1000;

    private final ScriptEngineFactory engineFactory;
    private final CalculationConfig config;

    private final AtomicInteger function1BufferSize = new AtomicInteger(0);
    private final AtomicInteger function2BufferSize = new AtomicInteger(0);



    public Flux<String> calculateOrdered(int count) {
                Sinks.Many<String> sink = Sinks.many().multicast().onBackpressureBuffer(MAX_BUFFER_SIZE);

        function1BufferSize.set(0);
        function2BufferSize.set(0);
        Flux.interval(Duration.ZERO, Duration.ofMillis(config.getIntervalMs()))
                .onBackpressureBuffer(count)
                .take(count)
                .flatMap( i -> {
                    int iteration = (int) (i + 1);
                    Mono<ScriptEngine.CalculationResult> result1 = executeFunction1(iteration);
                    Mono<ScriptEngine.CalculationResult> result2 = executeFunction2(iteration);
                    function1BufferSize.incrementAndGet();
                    function2BufferSize.incrementAndGet();
                    return Mono.zip(result1, result2)
                            .map(tuple -> {
                                ScriptEngine.CalculationResult r1 = tuple.getT1();
                                ScriptEngine.CalculationResult r2 = tuple.getT2();

                                if (r1.isError() || r2.isError()){
                                    return OrderedResult.builder().error(r1.getError()+ r2.getError()).build();
                                }
                                return OrderedResult.builder()
                                        .iteration(iteration)
                                        .function1Result( r1.getValue())
                                        .function1Time(r1.getExecutionTimeMs())
                                        .function1BufferSize(function1BufferSize.get())
                                        .function2Result(r2.getValue())
                                        .function2Time(r2.getExecutionTimeMs())
                                        .function2BufferSize(function2BufferSize.get())
                                        .build();
                            })
                            .doOnNext(result -> {
                                // Обновляем размеры буферов
                                function1BufferSize.decrementAndGet();
                                function2BufferSize.decrementAndGet();
                            });

                })
                .map(OrderedResult::toCsvString)
                .doOnNext(sink::tryEmitNext)
                .doOnComplete(
                        sink::tryEmitComplete
                )
                .subscribe();

                return sink.asFlux().onBackpressureBuffer(MAX_BUFFER_SIZE);

    }

    /**
     * НЕУПОРЯДОЧЕННЫЙ ВЫВОД
     * Результаты отправляются сразу по готовности, независимо от другой функции
     */
    public Flux<String> calculateUnordered(int count) {

        // Создаем поток результатов
        return Flux.range(1, count)
                .flatMap(iteration -> {
                    Flux<UnorderedResult> function1Stream = executeFunctionUnordered(
                            config.getFunction1(), iteration, 1);

                    Flux<UnorderedResult> function2Stream = executeFunctionUnordered(
                            config.getFunction2(), iteration, 2);

                    // Объединяем потоки и добавляем небольшую задержку между итерациями
                    return Flux.merge(function1Stream, function2Stream)
                            .delayElements(Duration.ofMillis(config.getIntervalMs() ));
                })
                .map(UnorderedResult::toCsvString)
                .doOnNext(data -> log.debug("Отправка: {}", data.trim()))
                .doOnError(e -> log.error("Ошибка в неупорядоченном режиме", e));
    }

    /**
     * Выполняет одну функцию и возвращает результат сразу по готовности
     */
    private Flux<UnorderedResult> executeFunctionUnordered(String function, int iteration, int functionNum) {
        return executeFunction(function, iteration, functionNum)
                .map( result ->
                    UnorderedResult.builder()
                            .functionNumber(functionNum)
                            .isError(result.getError() != null)
                            .result(result.getError() == null ? String.valueOf(result.getValue()) : result.getError())
                            .iteration(result.getInteraction())
                            .build()
                ).flux();
    }

    private Mono<ScriptEngine.CalculationResult> executeFunction1(int x){
        return executeFunction(config.getFunction1(), x, 1);
    }

    private Mono<ScriptEngine.CalculationResult> executeFunction2(int x){
        return executeFunction(config.getFunction2(), x, 2);
    }

    private Mono<ScriptEngine.CalculationResult> executeFunction(String function, int x, int funcNum) {
        return Mono.fromFuture(() -> {
            try {
                var engine = engineFactory.getEngine(function);

                return engine.execute(function, x, funcNum);
            } catch (Exception e) {
                return CompletableFuture.completedFuture(
                        ScriptEngine.CalculationResult.failure(x, e.getMessage(), 0)
                );
            }
        }).subscribeOn(Schedulers.boundedElastic());
    }
}
