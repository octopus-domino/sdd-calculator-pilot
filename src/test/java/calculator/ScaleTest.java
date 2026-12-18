package calculator;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Точность исходной записи. */
class ScaleTest {
    /** Сервис расчёта. */
    private final Calculator service = new Calculator();

    /** Пять знаков. */
    @Test void SCN_UNIT_CALC8_SCALE_5() {
        assertEquals(new Calculator.Answer("0.00001", null),
                service.calculate("0,00001", "0", "add"));
    }
    /** Шесть знаков. */
    @Test void SCN_UNIT_CALC8_SCALE_6() {
        assertEquals(new Calculator.Answer("0.000001", null),
                service.calculate("0,000001", "0", "add"));
    }
    /** Седьмой знак требует исправления ввода. */
    @Test void SCN_UNIT_CALC8_SCALE_7() {
        Calculator.Problem error = new Calculator.Problem("a",
                "Слишком много дробных знаков", "Оставьте до 6 дробных знаков");
        assertEquals(new Calculator.Answer(null, error),
                service.calculate("0,0000001", "0", "add"));
    }
}
