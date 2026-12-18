package calculator;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Проверки структуры запроса до обращения к арифметике. */
@WebMvcTest(CalculationController.class)
class HttpInputTest {
    /** Ожидаемая ошибка структуры без результата. */
    private static final String BAD_REQUEST = """
            {"field":"request","reason":"Неверная структура запроса",
             "fix":"Передайте только строки a, b и op в объекте JSON"}
            """;

    /** Клиент контроллера. */
    @Autowired
    private MockMvc mvc;

    /** Подмена сервиса расчёта. */
    @MockitoBean
    private Calculator service;

    /** Исключает обращения к сервису во всех вариантах отказа. */
    @AfterEach
    void checkNoCalls() {
        verifyNoInteractions(service);
    }

    /** Создаёт запрос с указанным телом.
     * @param body исходный JSON
     * @return запрос на расчёт
     */
    private MockHttpServletRequestBuilder request(String body) {
        return post("/calculate").contentType("application/json").content(body);
    }

    /** Отсутствует тело.
     * @throws Exception при сбое MVC
     */
    @Test
    void SCN_UNIT_CALC8_REST_NO_BODY() throws Exception {
        mvc.perform(post("/calculate").contentType("application/json"))
                .andExpect(status().isBadRequest())
                .andExpect(content().json(BAD_REQUEST, true));
    }

    /** Отсутствует одно из трёх полей.
     * @throws Exception при сбое MVC
     */
    @Test
    void SCN_UNIT_CALC8_REST_MISSING() throws Exception {
        String[] bodies = {
            "{\"b\":\"2\",\"op\":\"divide\"}",
            "{\"a\":\"8\",\"op\":\"divide\"}",
            "{\"a\":\"8\",\"b\":\"2\"}"
        };
        for (String body : bodies) {
            mvc.perform(request(body)).andExpect(status().isBadRequest())
                    .andExpect(content().json(BAD_REQUEST, true));
        }
    }

    /** Число вместо строки в каждом из полей.
     * @throws Exception при сбое MVC
     */
    @Test
    void SCN_UNIT_CALC8_REST_TYPE() throws Exception {
        String[] bodies = {
            "{\"a\":8,\"b\":\"2\",\"op\":\"divide\"}",
            "{\"a\":\"8\",\"b\":2,\"op\":\"divide\"}",
            "{\"a\":\"8\",\"b\":\"2\",\"op\":1}"
        };
        for (String body : bodies) {
            mvc.perform(request(body)).andExpect(status().isBadRequest())
                    .andExpect(content().json(BAD_REQUEST, true));
        }
    }

    /** Лишнее свойство или второй объект после корректного запроса.
     * @throws Exception при сбое MVC
     */
    @Test
    void SCN_UNIT_CALC8_REST_EXTRA() throws Exception {
        String body = """
                {"a":"8","b":"2","op":"divide","x":"1"}
                """;
        mvc.perform(request(body)).andExpect(status().isBadRequest())
                .andExpect(content().json(BAD_REQUEST, true));
        String trailingObject = """
                {"a":"8","b":"2","op":"divide"} {}
                """;
        mvc.perform(request(trailingObject)).andExpect(status().isBadRequest())
                .andExpect(content().json(BAD_REQUEST, true));
    }

    /** Неизвестная операция.
     * @throws Exception при сбое MVC
     */
    @Test
    void SCN_UNIT_CALC8_REST_OP() throws Exception {
        String body = """
                {"a":"8","b":"2","op":"mod"}
                """;
        mvc.perform(request(body)).andExpect(status().isBadRequest())
                .andExpect(content().json("""
                        {"field":"op","reason":"Неизвестная операция",
                         "fix":"Выберите add, subtract, multiply или divide"}
                        """, true));
    }
}
