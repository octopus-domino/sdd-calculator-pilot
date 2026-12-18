package calculator;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Операции и отказы сервиса. */
class CalculatorTest {
    /** Проверяемый сервис. */
    private final Calculator service = new Calculator();

    /** Сложение дроби. */
    @Test void SCN_UNIT_CALC8_ADD() {
        assertEquals(new Calculator.Answer("0.5", null), service.calculate("-1,5", "2", "add"));
    }
    /** Порядок вычитания. */
    @Test void SCN_UNIT_CALC8_SUB() {
        assertEquals(new Calculator.Answer("-3", null), service.calculate("2", "5", "subtract"));
    }
    /** Отрицательное произведение. */
    @Test void SCN_UNIT_CALC8_MUL() {
        assertEquals(new Calculator.Answer("-1", null), service.calculate("-2", "0,5", "multiply"));
    }
    /** Целое частное. */
    @Test void SCN_UNIT_CALC8_DIV() {
        assertEquals(new Calculator.Answer("4", null), service.calculate("8", "2", "divide"));
    }
    /** Нулевое делимое. */
    @Test void SCN_UNIT_CALC8_ZERO_NUM() {
        assertEquals(new Calculator.Answer("0", null), service.calculate("0", "2", "divide"));
    }
    /** Ожидаемый отказ без числа.
     * @param field позиция
     * @param reason причина
     * @param fix исправление
     * @return ответ с ошибкой
     */
    private Calculator.Answer error(String field, String reason, String fix) {
        return new Calculator.Answer(null, new Calculator.Problem(field, reason, fix));
    }
    /** Пустое первое поле. */
    @Test void SCN_UNIT_CALC8_EMPTY_A() {
        assertEquals(error("a", "Пустое поле", "Введите значение"), service.calculate("", "2", "add"));
    }
    /** Пустое второе поле. */
    @Test void SCN_UNIT_CALC8_EMPTY_B() {
        assertEquals(error("b", "Пустое поле", "Введите значение"), service.calculate("2", "", "add"));
    }
    /** Неверное первое число. */
    @Test void SCN_UNIT_CALC8_INVALID_A() {
        assertEquals(error("a", "Неверная запись числа", "Введите число"), service.calculate("abc", "2", "add"));
    }
    /** Неверное второе число. */
    @Test void SCN_UNIT_CALC8_INVALID_B() {
        assertEquals(error("b", "Неверная запись числа", "Введите число"), service.calculate("2", "abc", "add"));
    }
}
