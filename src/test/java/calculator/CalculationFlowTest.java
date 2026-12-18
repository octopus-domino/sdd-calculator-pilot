package calculator;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/** Проверки полного маршрута расчёта. */
@SpringBootTest
@AutoConfigureMockMvc
class CalculationFlowTest {
    /** Диспетчер запросов приложения. */
    @Autowired
    private MockMvc mvc;
    /** Преобразование JSON. */
    @Autowired
    private ObjectMapper mapper;

    /** Сравнивает статус и полный объект.
     * @param a первое поле
     * @param b второе поле
     * @param op операция
     * @param status ожидаемый статус
     * @param expected ожидаемые поля
     * @throws Exception при ошибке запроса или чтения
     */
    private void check(String a, String b, String op, int status,
            Map<String, String> expected) throws Exception {
        var input = Map.of("a", a, "b", b, "op", op);
        var response = mvc.perform(post("/calculate").contentType("application/json")
                .content(mapper.writeValueAsBytes(input))).andReturn().getResponse();
        assertEquals(status, response.getStatus(), input.toString());
        assertEquals(mapper.valueToTree(expected), mapper.readTree(response.getContentAsByteArray()),
                input.toString());
    }

    /** Сверяет арифметику и округление.
     * @param a первое поле
     * @param b второе поле
     * @param op операция
     * @param result ожидаемое число
     * @throws Exception при ошибке запроса
     */
    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {"-1,5|2|add|0.5", "2|5|subtract|-3",
        "-2|0,5|multiply|-1", "8|2|divide|4", "0|2|divide|0",
        "0,999999|0,000001|divide|999999", "1|3|divide|0.333333",
        "2|3|divide|0.666667", "0,000001|2|divide|0.000001",
        "-0,000001|2|divide|-0.000001"})
    void values(String a, String b, String op, String result) throws Exception {
        check(a, b, op, 200, Map.of("result", result));
    }

    /** Проверяет обе позиции допустимого числа.
     * @param x ввод
     * @param result ожидаемое число
     * @throws Exception при ошибке запроса
     */
    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {"-999999,999998|-999999.999998",
        "-999999,999999|-999999.999999", "999999,999998|999999.999998",
        "999999,999999|999999.999999", "0,00001|0.00001", "0,000001|0.000001"})
    void positions(String x, String result) throws Exception {
        values(x, "0", "add", result);
        values("0", x, "add", result);
    }

    /** Проверяет отказ без числового ответа.
     * @param a первое поле
     * @param b второе поле
     * @param op операция
     * @param field позиция ошибки
     * @param reason причина
     * @param fix исправление
     * @throws Exception при ошибке запроса
     */
    private void error(String a, String b, String op, String field,
            String reason, String fix) throws Exception {
        check(a, b, op, 422, Map.of("field", field, "reason", reason, "fix", fix));
    }

    /** Проверяет пустые поля, формат, масштаб и деление на ноль.
     * @throws Exception при ошибке запроса
     */
    @Test
    void inputErrors() throws Exception {
        for (String field : new String[]{"a", "b"}) {
            boolean first = "a".equals(field);
            error(first ? "" : "2", first ? "2" : "", "add", field,
                    "Пустое поле", "Введите значение");
            error(first ? "abc" : "2", first ? "2" : "abc", "add", field,
                    "Неверная запись числа", "Введите число");
            error(first ? "0,0000001" : "0", first ? "0" : "0,0000001", "add", field,
                    "Слишком много дробных знаков", "Оставьте до 6 дробных знаков");
        }
        for (String a : new String[]{"8", "0"}) {
            error(a, "0", "divide", "b", "Делить на ноль нельзя", "Введите ненулевой делитель");
        }
    }

    /** Проверяет предел до округления.
     * @param a первое поле
     * @param b второе поле
     * @param op операция
     * @param field позиция ошибки
     * @throws Exception при ошибке запроса
     */
    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {"-1000000|0|add|a", "1000000|0|add|a",
        "0|-1000000|add|b", "0|1000000|add|b", "999999,999999|0,000001|add|result",
        "-999999,999999|0,000001|subtract|result", "999,9992|1000,0008|multiply|result",
        "1|0,000001|divide|result"})
    void overflow(String a, String b, String op, String field) throws Exception {
        error(a, b, op, field, "Число вне диапазона",
                "Измените ввод, чтобы число было от -999999,999999 до 999999,999999");
    }
}
