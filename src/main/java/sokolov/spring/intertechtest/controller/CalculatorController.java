package sokolov.spring.intertechtest.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import sokolov.spring.intertechtest.service.CalculatorService;

@Slf4j
@RestController
@RequestMapping("/api")
public class CalculatorController {

    private final CalculatorService calculatorService;

    public CalculatorController(CalculatorService calculatorService) {
        this.calculatorService = calculatorService;
    }

    @GetMapping(value = "/calculate", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> calculate(
            @RequestParam int count,
            @RequestParam(defaultValue = "true") boolean ordered) {

        log.info("Received request: count={}, ordered={}", count, ordered);

        if (count <= 0) {
            return Flux.error(new IllegalArgumentException("Count must be positive"));
        }

        if (ordered) {
            return calculatorService.calculateOrdered(count);
        } else {
            return calculatorService.calculateUnordered(count);
        }
    }
}
