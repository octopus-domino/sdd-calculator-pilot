package calculator;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Границы десятичной арифметики. */
class LimitTest {
    /** Проверяемый сервис. */
    private final Calculator service = new Calculator();

    /** Ожидаемый отказ без числа.
     * @param field позиция ошибки
     * @return ответ с пределами
     */
    private Calculator.Answer range(String field) {
        return new Calculator.Answer(null, new Calculator.Problem(field,
                "Число вне диапазона",
                "Измените ввод, чтобы число было от -999999,999999 до 999999,999999"));
    }

    /** Максимум включён. */
    @Test void SCN_UNIT_CALC8_HIGH_AT() {
        assertEquals(new Calculator.Answer("999999.999999", null),
                service.calculate("999999,999999", "0", "add"));
    }
    /** Шаг ниже максимума. */
    @Test void SCN_UNIT_CALC8_HIGH_IN() {
        assertEquals(new Calculator.Answer("999999.999998", null),
                service.calculate("999999,999998", "0", "add"));
    }
    /** Выше максимума. */
    @Test void SCN_UNIT_CALC8_HIGH_OUT() {
        assertEquals(range("a"), service.calculate("1000000", "0", "add"));
    }
    /** Минимум включён. */
    @Test void SCN_UNIT_CALC8_LOW_AT() {
        assertEquals(new Calculator.Answer("-999999.999999", null),
                service.calculate("-999999,999999", "0", "add"));
    }
    /** Шаг выше минимума. */
    @Test void SCN_UNIT_CALC8_LOW_IN() {
        assertEquals(new Calculator.Answer("-999999.999998", null),
                service.calculate("-999999,999998", "0", "add"));
    }
    /** Ниже минимума. */
    @Test void SCN_UNIT_CALC8_LOW_OUT() {
        assertEquals(range("a"), service.calculate("-1000000", "0", "add"));
    }
    /** Сумма за верхней границей. */
    @Test void SCN_UNIT_CALC8_SUM_OVER() {
        assertEquals(range("result"), service.calculate("999999,999999", "0,000001", "add"));
    }
    /** Разность за нижней границей. */
    @Test void SCN_UNIT_CALC8_DIFF_UNDER() {
        assertEquals(range("result"), service.calculate("-999999,999999", "0,000001", "subtract"));
    }
    /** Округление могло бы скрыть переполнение. */
    @Test void SCN_UNIT_CALC8_EXACT_OVER() {
        assertEquals(range("result"), service.calculate("999,9992", "1000,0008", "multiply"));
    }
}
