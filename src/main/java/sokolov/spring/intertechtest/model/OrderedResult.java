package sokolov.spring.intertechtest.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OrderedResult {
    private final long iteration;
    private final double function1Result;
    private final long function1Time;
    private final int function1BufferSize;
    private final double function2Result;
    private final long function2Time;
    private final int function2BufferSize;
    private final String error;

    public String toCsvString() {
        if (error != null){
            return error;
        }
        return String.format("%d, %.6f, %d, %d, %.6f, %d, %d",
                iteration,
                function1Result, function1Time, function1BufferSize,
                function2Result, function2Time, function2BufferSize);
    }
}
