package sokolov.spring.intertechtest.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UnorderedResult {
    private final long iteration;
    private final int functionNumber; // 1 or 2
    private final String result; // Может быть числом или сообщением об ошибке
    private final long calculationTime;
    private final boolean isError;

    public String toCsvString() {
        return String.format("%d, %d, %s, %d",
                iteration, functionNumber, result, calculationTime);
    }

    public static UnorderedResult error(long iteration, int functionNumber, String errorMessage, long time) {
        return UnorderedResult.builder()
                .iteration(iteration)
                .functionNumber(functionNumber)
                .result("error: " + errorMessage)
                .calculationTime(time)
                .isError(true)
                .build();
    }

    public static UnorderedResult success(long iteration, int functionNumber, double value, long time) {
        return UnorderedResult.builder()
                .iteration(iteration)
                .functionNumber(functionNumber)
                .result(String.format("%.6f", value))
                .calculationTime(time)
                .isError(false)
                .build();
    }
}
