package calculator;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;
import java.io.IOException;
import java.util.Map;
import java.util.Set;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** Адаптер общего сервиса расчёта. */
@RestController
public class CalculationController {
    /** Сервис арифметики. */
    private final Calculator service;

    /** Строгое чтение одного значения только для расчёта. */
    private final ObjectReader reader;

    /** Получает зависимости адаптера.
     * @param service калькулятор
     * @param mapper настройки JSON приложения
     */
    public CalculationController(Calculator service, ObjectMapper mapper) {
        this.service = service;
        this.reader = mapper.readerFor(JsonNode.class)
                .with(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
    }

    /** Обрабатывает запрос.
     * @param payload исходное тело запроса
     * @return результат или описание ошибки
     */
    @PostMapping(value = "/calculate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> calculate(@RequestBody byte[] payload) {
        JsonNode body;
        try {
            body = reader.readValue(payload);
        } catch (IOException exception) {
            return malformed();
        }
        if (!body.isObject() || body.size() != 3 || !body.path("a").isTextual()
                || !body.path("b").isTextual() || !body.path("op").isTextual()) {
            return malformed();
        }
        String op = body.get("op").textValue();
        if (!Set.of("add", "subtract", "multiply", "divide").contains(op)) {
            return ResponseEntity.badRequest().body(new Calculator.Problem("op",
                    "Неизвестная операция", "Выберите add, subtract, multiply или divide"));
        }
        Calculator.Answer answer = service.calculate(body.get("a").textValue(), body.get("b").textValue(), op);
        if (answer.error() != null) {
            return ResponseEntity.unprocessableEntity().body(answer.error());
        }
        return ResponseEntity.ok(Map.of("result", answer.result()));
    }

    /** Описывает ошибку структуры.
     * @return отказ без числа
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Calculator.Problem> malformed() {
        return ResponseEntity.badRequest().body(new Calculator.Problem("request",
                "Неверная структура запроса", "Передайте только строки a, b и op в объекте JSON"));
    }
}
