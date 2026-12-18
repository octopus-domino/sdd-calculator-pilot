package calculator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Service;

/** Общая арифметика обоих клиентов без состояния запроса. */
@Service
public class Calculator {
    /** Максимальный модуль числа. */
    private static final BigDecimal LIMIT = new BigDecimal("999999.999999");
    /** Допустимое число дробных знаков. */
    private static final int SCALE = 6;

    /** Ошибка расчёта.
     * @param field позиция
     * @param reason причина
     * @param fix исправление
     */
    public record Problem(String field, String reason, String fix) { }

    /** Один из двух исходов расчёта.
     * @param result число при успехе
     * @param error описание отказа при ошибке
     */
    public record Answer(String result, Problem error) { }

    /** Вычисляет выражение с проверенной адаптером операцией.
     * @param a исходное первое число
     * @param b исходное второе число
     * @param op имя операции
     * @return число либо ошибка
     */
    public Answer calculate(String a, String b, String op) {
        Problem first = validate(a, "a");
        if (first != null) {
            return new Answer(null, first);
        }
        Problem second = validate(b, "b");
        if (second != null) {
            return new Answer(null, second);
        }
        BigDecimal left = new BigDecimal(a.replace(',', '.'));
        BigDecimal right = new BigDecimal(b.replace(',', '.'));
        return switch (op) {
            case "add" -> rounded(left.add(right));
            case "subtract" -> rounded(left.subtract(right));
            case "multiply" -> rounded(left.multiply(right));
            case "divide" -> divide(left, right);
            default -> new Answer(null, new Problem("op", "Неизвестная операция",
                    "Выберите add, subtract, multiply или divide"));
        };
    }

    /** Проверяет запись до преобразования в число.
     * @param raw исходная строка
     * @param field позиция операнда
     * @return ошибка или null для допустимого ввода
     */
    private Problem validate(String raw, String field) {
        if (raw.isEmpty()) {
            return new Problem(field, "Пустое поле", "Введите значение");
        }
        if (!raw.matches("-?[0-9]+([.,][0-9]+)?")) {
            return new Problem(field, "Неверная запись числа", "Введите число");
        }
        String normalized = raw.replace(',', '.');
        int point = normalized.indexOf('.');
        if (point >= 0 && normalized.length() - point - 1 > SCALE) {
            return new Problem(field, "Слишком много дробных знаков",
                    "Оставьте до 6 дробных знаков");
        }
        return new BigDecimal(normalized).abs().compareTo(LIMIT) > 0 ? range(field) : null;
    }

    /** Формирует отказ при выходе за границу.
     * @param field позиция числа
     * @return ошибка с обоими пределами
     */
    private Problem range(String field) {
        return new Problem(field, "Число вне диапазона",
                "Измените ввод, чтобы число было от -999999,999999 до 999999,999999");
    }

    /** Проверяет точное значение суммы, разности или произведения.
     * @param value точный результат
     * @return округлённое число или ошибка диапазона
     */
    private Answer rounded(BigDecimal value) {
        if (value.abs().compareTo(LIMIT) > 0) {
            return new Answer(null, range("result"));
        }
        return success(value.setScale(SCALE, RoundingMode.HALF_UP));
    }

    /** Сравнивает модули до деления, исключая раннее округление.
     * @param left делимое
     * @param right делитель
     * @return частное или ошибка
     */
    private Answer divide(BigDecimal left, BigDecimal right) {
        if (right.signum() == 0) {
            return new Answer(null, new Problem("b", "Делить на ноль нельзя",
                    "Введите ненулевой делитель"));
        }
        if (left.abs().compareTo(LIMIT.multiply(right.abs())) > 0) {
            return new Answer(null, range("result"));
        }
        return success(left.divide(right, SCALE, RoundingMode.HALF_UP));
    }

    /** Форматирует число без экспоненты и лишних нулей.
     * @param value округлённое число
     * @return успешный ответ
     */
    private Answer success(BigDecimal value) {
        return new Answer(value.stripTrailingZeros().toPlainString(), null);
    }
}
