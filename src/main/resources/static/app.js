'use strict';
const byId = id => document.getElementById(id);
const form = byId('calculator');
const result = byId('result');
const error = byId('error');
const labels = new Map([
  ['a', 'Первое число'], ['b', 'Второе число'], ['op', 'Операция'],
  ['result', 'Результат'], ['request', 'Запрос']
]);
let current = null;

function resetAnswer() {
  current?.abort();
  current = null;
  result.textContent = '';
  error.textContent = '';
  for (const id of ['a', 'b', 'op']) {
    byId(id).removeAttribute('aria-invalid');
    byId(id).removeAttribute('aria-describedby');
  }
}

function display(status, data) {
  result.textContent = '';
  if (status === 200 && typeof data?.result === 'string'
      && /^-?[0-9]{1,6}([.][0-9]{1,6})?$/.test(data.result)
      && Object.keys(data).length === 1) {
    result.textContent = data.result;
    return;
  }
  if (status !== 200 && labels.has(data?.field)
      && typeof data.reason === 'string' && data.reason.trim()
      && typeof data.fix === 'string' && data.fix.trim()
      && Object.keys(data).length === 3) {
    if (['a', 'b', 'op'].includes(data.field)) {
      const field = byId(data.field);
      field.setAttribute('aria-invalid', 'true');
      field.setAttribute('aria-describedby', 'error');
    }
    error.textContent = `${labels.get(data.field)}. ${data.reason}. ${data.fix}.`;
    return;
  }
  error.textContent = 'Не удалось получить результат. Повторите расчёт.';
}

form.addEventListener('input', resetAnswer);
byId('op').addEventListener('change', resetAnswer);
form.addEventListener('submit', async event => {
  event.preventDefault();
  resetAnswer();
  const request = new AbortController();
  current = request;
  result.textContent = 'Вычисляем…';
  try {
    const response = await fetch('/calculate', {
      method: 'POST', headers: {'Content-Type': 'application/json'},
      body: JSON.stringify(Object.fromEntries(new FormData(form))),
      signal: request.signal
    });
    const data = await response.json();
    if (current === request) display(response.status, data);
  } catch (failure) {
    if (current !== request) return;
    result.textContent = '';
    error.textContent = 'Не удалось получить ответ. Проверьте соединение и повторите расчёт.';
  } finally {
    if (current === request) current = null;
  }
});
resetAnswer();
byId('calculate').disabled = false;
