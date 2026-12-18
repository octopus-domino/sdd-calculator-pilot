## CALC8. Интеграционные и браузерные проверки калькулятора

Проект по плану испытаний и реализации v3. Сценарии UNIT/1 дополняются прямыми запросами MockMvc и проверками Chromium на 360 и 1280 CSS-пикселях. Числовая политика и запись дробей ждут решения владельца. QA вручную проверить при 100 % и 200 % перекрытия, скругление, фокус, дерево доступности и речь диктора, сверить исходные строки и ответы POST формы с прямыми запросами, прервать один запрос 8 / 2 и повторить без правок. При сбое должны сохраниться оба числа и операция, появиться предложение повтора, затем 4. Свидетельств прогона нет.

### AUTO_CALC8_API_MATRIX — Ответы общего сервиса через MockMvc

Дано · Контекст приложения с настоящими контроллером и сервисом, без внешней сети. Когда · Отправить POST /calculate с каждой тройкой строк из таблиц, включая обе позиции границ, нулевой делитель и произведение 999,9992 × 1000,0008. Тогда · Сравнить статус и весь JSON с независимым образцом. При 200 есть только строка result, при 422 только field, reason и fix. Точное превышение предела отклоняется до округления.

Связи: SCN\_E2E\_CALC8\_MATH, SCN\_E2E\_CALC8\_ERRORS, SCN\_E2E\_CALC8\_LIMITS, SCN\_E2E\_CALC8\_PRECISION

### AUTO_CALC8_BROWSER — Вычисления, ошибки и повтор в Chromium

Дано · Каждый случай начинается с чистой формы на 360 и 1280 CSS-пикселях. Серверные ответы не подменяются. Когда · Ввести пары из плана, выбрать операцию, запустить расчёт. В случаях ошибок ввода нажать Enter на кнопке, исправить поле и повторить. Тогда · Экран показывает точное число либо объяснение ошибки с позицией и исправлением без числа. После исправления вместо ошибки видны 10 или 4. Переходы Tab и Shift+Tab меняют фокус в порядке формы.

Связи: SCN\_E2E\_CALC8\_MATH, SCN\_E2E\_CALC8\_ERRORS, SCN\_E2E\_CALC8\_LIMITS, SCN\_E2E\_CALC8\_PRECISION, SCN\_WEB\_CALC8\_KEYBOARD

### DEV_TEST_6D8B69A8DE39B82EAA5E — CalculatorTest.java

Дано · SCN\_UNIT\_CALC8\_ADD Когда · JUnit 5 · CalculatorTest.java Тогда · Все утверждения теста выполнены

Связи: SCN\_UNIT\_CALC8\_ADD, SCN\_UNIT\_CALC8\_DIV, SCN\_UNIT\_CALC8\_EMPTY\_A, SCN\_UNIT\_CALC8\_EMPTY\_B, SCN\_UNIT\_CALC8\_INVALID\_A, SCN\_UNIT\_CALC8\_INVALID\_B, SCN\_UNIT\_CALC8\_MUL, SCN\_UNIT\_CALC8\_SUB, SCN\_UNIT\_CALC8\_ZERO\_NUM

### DEV_TEST_EC285F3D017AC393222F — DivisionTest.java

Дано · SCN\_UNIT\_CALC8\_DIV\_ZERO\_8 Когда · JUnit 5 · DivisionTest.java Тогда · Все утверждения теста выполнены

Связи: SCN\_UNIT\_CALC8\_DIV\_ZERO\_0, SCN\_UNIT\_CALC8\_DIV\_ZERO\_8, SCN\_UNIT\_CALC8\_HALF\_NEG, SCN\_UNIT\_CALC8\_HALF\_POS, SCN\_UNIT\_CALC8\_THIRD, SCN\_UNIT\_CALC8\_TWO\_THIRDS

### DEV_TEST_4F2485D2D153A098E5EB — HttpInputTest.java

Дано · SCN\_UNIT\_CALC8\_REST\_NO\_BODY Когда · JUnit 5 · HttpInputTest.java Тогда · Все утверждения теста выполнены

Связи: SCN\_UNIT\_CALC8\_REST\_EXTRA, SCN\_UNIT\_CALC8\_REST\_MISSING, SCN\_UNIT\_CALC8\_REST\_NO\_BODY, SCN\_UNIT\_CALC8\_REST\_OP, SCN\_UNIT\_CALC8\_REST\_TYPE

### DEV_TEST_ECFB71F717ACD05222EE — HttpValueTest.java

Дано · SCN\_UNIT\_CALC8\_REST\_SUCCESS Когда · JUnit 5 · HttpValueTest.java Тогда · Все утверждения теста выполнены

Связи: SCN\_UNIT\_CALC8\_REST\_EMPTY\_A, SCN\_UNIT\_CALC8\_REST\_EMPTY\_B, SCN\_UNIT\_CALC8\_REST\_INVALID\_A, SCN\_UNIT\_CALC8\_REST\_INVALID\_B, SCN\_UNIT\_CALC8\_REST\_RANGE, SCN\_UNIT\_CALC8\_REST\_RESULT, SCN\_UNIT\_CALC8\_REST\_SCALE, SCN\_UNIT\_CALC8\_REST\_SUCCESS, SCN\_UNIT\_CALC8\_REST\_ZERO

### DEV_TEST_D243434AF826D84B8F2C — LimitTest.java

Дано · SCN\_UNIT\_CALC8\_HIGH\_AT Когда · JUnit 5 · LimitTest.java Тогда · Все утверждения теста выполнены

Связи: SCN\_UNIT\_CALC8\_DIFF\_UNDER, SCN\_UNIT\_CALC8\_EXACT\_OVER, SCN\_UNIT\_CALC8\_HIGH\_AT, SCN\_UNIT\_CALC8\_HIGH\_IN, SCN\_UNIT\_CALC8\_HIGH\_OUT, SCN\_UNIT\_CALC8\_LOW\_AT, SCN\_UNIT\_CALC8\_LOW\_IN, SCN\_UNIT\_CALC8\_LOW\_OUT, SCN\_UNIT\_CALC8\_SUM\_OVER

### DEV_TEST_7C3A78F96D1FB7668A97 — ScaleTest.java

Дано · SCN\_UNIT\_CALC8\_SCALE\_5 Когда · JUnit 5 · ScaleTest.java Тогда · Все утверждения теста выполнены

Связи: SCN\_UNIT\_CALC8\_SCALE\_5, SCN\_UNIT\_CALC8\_SCALE\_6, SCN\_UNIT\_CALC8\_SCALE\_7

