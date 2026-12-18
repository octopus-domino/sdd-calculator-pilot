package calculator;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Проверяет отображение исходов сервиса в HTTP. */
@WebMvcTest(CalculationController.class)
class HttpValueTest {
    /** Клиент контроллера. */
    @Autowired
    private MockMvc mvc;
    /** Сериализация запроса и ожидаемого тела. */
    @Autowired
    private ObjectMapper mapper;
    /** Сервис с ответами для точных аргументов. */
    @MockitoBean
    private Calculator service;

    /** Готовит запрос и ответ сервиса для исходных строк.
     * @param a первое поле
     * @param b второе поле
     * @param op операция
     * @param error ошибка или null для успешного сложения
     * @return запрос к контроллеру
     * @throws Exception при ошибке сериализации
     */
    private MockHttpServletRequestBuilder request(String a, String b, String op,
            Calculator.Problem error) throws Exception {
        when(service.calculate(a, b, op)).thenReturn(
                new Calculator.Answer(error == null ? "0.5" : null, error));
        return post("/calculate").contentType("application/json")
                .content(mapper.writeValueAsBytes(Map.of("a", a, "b", b, "op", op)));
    }

    /** Проверяет порядок и сохранение запятой в аргументах.
     * @throws Exception при сбое MVC
     */
    @Test
    void SCN_UNIT_CALC8_REST_SUCCESS() throws Exception {
        mvc.perform(request("-1,5", "2", "add", null)).andExpect(status().isOk())
                .andExpect(content().json("{\"result\":\"0.5\"}", true));
    }

    /** Пустое a.
     * @throws Exception при сбое MVC
     */
    @Test
    void SCN_UNIT_CALC8_REST_EMPTY_A() throws Exception {
        var p = new Calculator.Problem("a", "Пустое поле", "Введите значение");
        mvc.perform(request("", "2", "add", p)).andExpect(status().isUnprocessableEntity())
                .andExpect(content().json(mapper.writeValueAsString(p), true));
    }

    /** Пустое b.
     * @throws Exception при сбое MVC
     */
    @Test
    void SCN_UNIT_CALC8_REST_EMPTY_B() throws Exception {
        var p = new Calculator.Problem("b", "Пустое поле", "Введите значение");
        mvc.perform(request("2", "", "add", p)).andExpect(status().isUnprocessableEntity())
                .andExpect(content().json(mapper.writeValueAsString(p), true));
    }

    /** Неверное a.
     * @throws Exception при сбое MVC
     */
    @Test
    void SCN_UNIT_CALC8_REST_INVALID_A() throws Exception {
        var p = new Calculator.Problem("a", "Неверная запись числа", "Введите число");
        mvc.perform(request("abc", "2", "add", p)).andExpect(status().isUnprocessableEntity())
                .andExpect(content().json(mapper.writeValueAsString(p), true));
    }

    /** Неверное b.
     * @throws Exception при сбое MVC
     */
    @Test
    void SCN_UNIT_CALC8_REST_INVALID_B() throws Exception {
        var p = new Calculator.Problem("b", "Неверная запись числа", "Введите число");
        mvc.perform(request("2", "abc", "add", p)).andExpect(status().isUnprocessableEntity())
                .andExpect(content().json(mapper.writeValueAsString(p), true));
    }

    /** Нулевой делитель.
     * @throws Exception при сбое MVC
     */
    @Test
    void SCN_UNIT_CALC8_REST_ZERO() throws Exception {
        var p = new Calculator.Problem("b", "Делить на ноль нельзя", "Введите ненулевой делитель");
        mvc.perform(request("8", "0", "divide", p)).andExpect(status().isUnprocessableEntity())
                .andExpect(content().json(mapper.writeValueAsString(p), true));
    }

    /** Операнд превышает верхнюю границу.
     * @throws Exception при сбое MVC
     */
    @Test
    void SCN_UNIT_CALC8_REST_RANGE() throws Exception {
        var p = new Calculator.Problem("a", "Число вне диапазона",
                "Измените ввод, чтобы число было от -999999,999999 до 999999,999999");
        mvc.perform(request("1000000", "0", "add", p)).andExpect(status().isUnprocessableEntity())
                .andExpect(content().json(mapper.writeValueAsString(p), true));
    }

    /** Точное произведение превышает границу до округления.
     * @throws Exception при сбое MVC
     */
    @Test
    void SCN_UNIT_CALC8_REST_RESULT() throws Exception {
        var p = new Calculator.Problem("result", "Число вне диапазона",
                "Измените ввод, чтобы число было от -999999,999999 до 999999,999999");
        mvc.perform(request("999.9992", "1000.0008", "multiply", p))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().json(mapper.writeValueAsString(p), true));
    }

    /** Седьмой дробный знак первого операнда.
     * @throws Exception при сбое MVC
     */
    @Test
    void SCN_UNIT_CALC8_REST_SCALE() throws Exception {
        var p = new Calculator.Problem("a", "Слишком много дробных знаков",
                "Оставьте до 6 дробных знаков");
        mvc.perform(request("0.0000001", "0", "add", p))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().json(mapper.writeValueAsString(p), true));
    }
}
