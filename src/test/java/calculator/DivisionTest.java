package calculator;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Деление на ноль и округление в обе стороны. */
class DivisionTest {
    /** Проверяемый сервис. */
    private final Calculator service = new Calculator();
    /** Отказ без числа. */
    private final Calculator.Answer zeroError = new Calculator.Answer(null,
            new Calculator.Problem("b", "Делить на ноль нельзя", "Введите ненулевой делитель"));

    /** Ненулевое делимое. */
    @Test void SCN_UNIT_CALC8_DIV_ZERO_8() {
        assertEquals(zeroError, service.calculate("8", "0", "divide"));
    }
    /** Оба числа нулевые. */
    @Test void SCN_UNIT_CALC8_DIV_ZERO_0() {
        assertEquals(zeroError, service.calculate("0", "0", "divide"));
    }
    /** Одна треть. */
    @Test void SCN_UNIT_CALC8_THIRD() {
        assertEquals(new Calculator.Answer("0.333333", null), service.calculate("1", "3", "divide"));
    }
    /** Две трети. */
    @Test void SCN_UNIT_CALC8_TWO_THIRDS() {
        assertEquals(new Calculator.Answer("0.666667", null), service.calculate("2", "3", "divide"));
    }
    /** Положительная половина шага. */
    @Test void SCN_UNIT_CALC8_HALF_POS() {
        assertEquals(new Calculator.Answer("0.000001", null), service.calculate("0,000001", "2", "divide"));
    }
    /** Отрицательная половина шага. */
    @Test void SCN_UNIT_CALC8_HALF_NEG() {
        assertEquals(new Calculator.Answer("-0.000001", null), service.calculate("-0,000001", "2", "divide"));
    }
}
