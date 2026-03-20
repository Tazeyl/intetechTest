package sokolov.spring.intertechtest.exception;

public class CalculationException extends IllegalArgumentException{

    public CalculationException() {
    }

    public CalculationException(String s) {
        super(s);
    }
}
