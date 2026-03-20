package sokolov.spring.intertechtest.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CalculationConfig {

    @JsonProperty("function1")
    private String function1;

    @JsonProperty("function2")
    private String function2;

    @JsonProperty("interval")
    private long intervalMs;

    public CalculationConfig(String function1, String function2, long intervalMs) {
        this.function1 = function1;
        this.function2 = function2;
        this.intervalMs = intervalMs;
    }
}
