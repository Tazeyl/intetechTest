package sokolov.spring.intertechtest.service;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;
import sokolov.spring.intertechtest.model.CalculationConfig;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@Slf4j
@SpringBootTest
class CalculatorServiceTest {

    @Autowired
    private ScriptEngineFactory engineFactory;

    @Test
    void testFunctionUniqueness() {
        CalculationConfig config = new CalculationConfig(
                "function(x) { return x * x; }",
                "function(x) { return x + 10; }",
                10
        );

        CalculatorService service = new CalculatorService(engineFactory, config);


        AtomicInteger duplicateCount = new AtomicInteger(0);

        StepVerifier.create(service.calculateOrdered(1000))
                .thenConsumeWhile(
                        data -> true,
                        data -> {
                            String[] split =data.split(", ");
                            if (split.length != 7){
                                return;
                            }
                            if (Objects.equals(split[1] ,split[4])){
                                duplicateCount.incrementAndGet();
                            }
                        }
                )
                .verifyComplete();
        assertEquals(0, duplicateCount.get());
        System.out.println("Duplicate functions detected: " + duplicateCount.get());
    }

    @Test
    void testOrderedFirstIteration() {
        CalculationConfig config = new CalculationConfig(
                "function(x) { return x * x; }",
                "function(x) { return x + 10; }",
                10
        );

        CalculatorService service = new CalculatorService(engineFactory, config);

        StepVerifier.create(service.calculateOrdered(1))
                .thenConsumeWhile(
                        data -> true,
                        data -> {
                            String[] split =data.split(", ");
                            assertEquals(7,split.length );

                            assertEquals("1", split[0]);
                            assertEquals("1,000000", split[1]);
                            assertEquals("1", split[3]);
                            assertEquals("11,000000", split[4]);
                            assertEquals("1", split[6]);
                        }
                )
                .verifyComplete();
    }

    @Test
    public void testConcurrentExecution() {
        CalculationConfig config = new CalculationConfig(
                "function(x) {  return x * x; }",
                "function(x) {  return x + 10; }",
                50
        );

        CalculatorService service = new CalculatorService(engineFactory, config);

        StepVerifier.create(service.calculateOrdered(1000))
                .expectNextCount(1000)
                .verifyComplete();
    }

    @Test
    void testUnorderedFirstIteration() {
        CalculationConfig config = new CalculationConfig(
                "function(x) { return x * x; }",
                "function(x) { return x + 10; }",
                10
        );

        CalculatorService service = new CalculatorService(engineFactory, config);

        StepVerifier.create(service.calculateUnordered(1))
                .thenConsumeWhile(
                        data -> true,
                        data -> {
                            String[] split =data.split(", ");
                            assertEquals(4,split.length );

                            assertEquals("1", split[0]);
                            if (Objects.equals(split[1],"1")){
                                assertEquals("1.0", split[2]);
                            } else if  (Objects.equals(split[1],"2")){
                                assertEquals("11.0", split[2]);
                            } else {
                                assertTrue(fail());
                            }
                        }
                )
                .verifyComplete();
    }

    @Test
    public void testUnorderConcurrentExecution() {
        CalculationConfig config = new CalculationConfig(
                "function(x) {  return x * x; }",
                "function(x) {  return x + 10; }",
                50
        );

        CalculatorService service = new CalculatorService(engineFactory, config);

        StepVerifier.create(service.calculateUnordered(1000))
                .expectNextCount(2000)
                .verifyComplete();
    }

}