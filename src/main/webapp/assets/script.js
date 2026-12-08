const form = document.getElementById("point-form");
const yInput = document.getElementById("y-val");
const xError = document.getElementById("x-error");
const yError = document.getElementById("y-error");
const rError = document.getElementById("r-error");
const rRadios = form.querySelectorAll('input[name="r"]');
const resultBody = document.getElementById("result-body");
const graphStatus = document.getElementById("graph-status");

const canvas = document.getElementById("graphCanvas");
const ctx = canvas.getContext("2d");
const centerX = canvas.width / 2;
const centerY = canvas.height / 2;
const graphLimit = Number(canvas.dataset.limit);
const step = centerX / graphLimit;

let checkingGraphPoint = false;

function validateForm() {
  xError.textContent = form.elements.x.value ? "" : "Выберите X из списка";
  rError.textContent = form.elements.r.value ? "" : "Выберите радиус R";
  yError.textContent = "";

  const y = yInput.value.trim().replace(",", ".");
  if (!/^-?[0-9]+(\.[0-9]+)?$/.test(y)) {
    yError.textContent = "Введите десятичное число";
  } else if (yInput.value.length > yInput.maxLength) {
    yError.textContent = "Слишком длинное значение Y";
  } else if (!isYInRange(y)) {
    yError.textContent = "Y должен быть строго между -3 и 5";
  }

  if (xError.textContent || yError.textContent || rError.textContent) {
    return false;
  }

  yInput.value = y;
  return true;
}

function isYInRange(y) {
  // сравниваем целые числа в одном масштабе, чтобы дробь возле границы не округлилась
  const [whole, fraction = ""] = y.split(".");
  const scale = 10n ** BigInt(fraction.length);
  const value = BigInt(whole + fraction);
  return value > -3n * scale && value < 5n * scale;
}

function drawArea(radius) {
  const r = radius * step;
  const halfR = r / 2;
  ctx.fillStyle = "#83c6f7";

  ctx.fillRect(centerX, centerY - r, halfR, r);

  ctx.beginPath();
  ctx.moveTo(centerX, centerY);
  ctx.lineTo(centerX + halfR, centerY);
  ctx.lineTo(centerX, centerY + r);
  ctx.closePath();
  ctx.fill();

  // на canvas ось Y направлена вниз, поэтому дуга идёт от нижней точки к левой
  ctx.beginPath();
  ctx.moveTo(centerX, centerY);
  ctx.arc(centerX, centerY, halfR, Math.PI / 2, Math.PI);
  ctx.closePath();
  ctx.fill();
}

function drawAxes() {
  const right = canvas.width - 12;
  const top = 12;
  ctx.strokeStyle = "#38343d";
  ctx.fillStyle = "#38343d";
  ctx.lineWidth = 1;
  ctx.font = "12px sans-serif";

  ctx.beginPath();
  ctx.moveTo(12, centerY);
  ctx.lineTo(right, centerY);
  ctx.lineTo(right - 7, centerY - 4);
  ctx.moveTo(right, centerY);
  ctx.lineTo(right - 7, centerY + 4);
  ctx.moveTo(centerX, canvas.height - 12);
  ctx.lineTo(centerX, top);
  ctx.lineTo(centerX - 4, top + 7);
  ctx.moveTo(centerX, top);
  ctx.lineTo(centerX + 4, top + 7);
  ctx.stroke();

  for (let value = 1 - graphLimit; value < graphLimit; value++) {
    if (value === 0) {
      continue;
    }

    const x = centerX + value * step;
    const y = centerY - value * step;
    ctx.beginPath();
    ctx.moveTo(x, centerY - 3);
    ctx.lineTo(x, centerY + 3);
    ctx.moveTo(centerX - 3, y);
    ctx.lineTo(centerX + 3, y);
    ctx.stroke();

    ctx.textAlign = "center";
    ctx.textBaseline = "top";
    ctx.fillText(value, x, centerY + 7);
    ctx.textAlign = "right";
    ctx.textBaseline = "middle";
    ctx.fillText(value, centerX - 8, y);
  }

  ctx.textAlign = "left";
  ctx.textBaseline = "middle";
  ctx.fillText("x", right - 6, centerY - 13);
  ctx.fillText("y", centerX + 9, top + 3);
}

function drawPoints(radius) {
  const rows = [...resultBody.querySelectorAll("tr[data-r]")].reverse();
  for (const row of rows) {
    if (row.dataset.r !== radius) {
      continue;
    }

    const x = centerX + Number(row.dataset.x) * step;
    const y = centerY - Number(row.dataset.y) * step;
    ctx.beginPath();
    ctx.arc(x, y, 4.5, 0, 2 * Math.PI);
    ctx.fillStyle = row.dataset.hit === "true" ? "#22713a" : "#b62d43";
    ctx.fill();
    ctx.strokeStyle = "#ffffff";
    ctx.lineWidth = 1.5;
    ctx.stroke();
  }
}

function drawCanvas() {
  ctx.clearRect(0, 0, canvas.width, canvas.height);
  const radius = form.elements.r.value;
  if (radius) {
    drawArea(Number(radius));
  }
  drawAxes();
  drawPoints(radius);
}

function showGraphStatus(message, tone = "") {
  graphStatus.textContent = message;
  graphStatus.dataset.tone = tone;
}

async function checkGraphPoint(event) {
  if (checkingGraphPoint) {
    return;
  }

  const radius = form.elements.r.value;
  if (!radius) {
    showGraphStatus("Выберите R, чтобы определить координаты точки", "error");
    return;
  }

  // размеры canvas на странице могут отличаться от размеров его рисунка
  const bounds = canvas.getBoundingClientRect();
  const px = (event.clientX - bounds.left) * canvas.width / bounds.width;
  const py = (event.clientY - bounds.top) * canvas.height / bounds.height;
  const x = (px - centerX) / step;
  const y = (centerY - py) / step;
  const body = new URLSearchParams({
    x: x.toFixed(6),
    y: y.toFixed(6),
    r: radius,
    source: "graph",
  });

  checkingGraphPoint = true;
  showGraphStatus("Проверяем точку…");
  try {
    const response = await fetch(form.action, { method: "POST", body });
    const html = await response.text();
    const page = new DOMParser().parseFromString(html, "text/html");

    if (!response.ok) {
      const message = page.getElementById("request-error")?.textContent.trim();
      showGraphStatus(message || "Ошибка проверки точки", "error");
      return;
    }

    const row = page.querySelector("#point-result tbody tr[data-hit]");
    if (!row) {
      showGraphStatus("Сервер вернул страницу без результата", "error");
      return;
    }

    document.getElementById("empty-history")?.remove();
    resultBody.prepend(document.importNode(row, true));
    drawCanvas();
    showGraphStatus(row.cells[3].textContent.trim(), row.dataset.hit === "true" ? "hit" : "error");
  } catch {
    showGraphStatus("Не удалось проверить точку. Попробуйте ещё раз", "error");
  } finally {
    checkingGraphPoint = false;
  }
}

form.addEventListener("submit", (event) => {
  if (!validateForm()) {
    event.preventDefault();
  }
});

yInput.addEventListener("input", () => {
  yError.textContent = "";
});

rRadios.forEach((radio) => {
  radio.addEventListener("change", () => {
    rError.textContent = "";
    showGraphStatus("");
    drawCanvas();
  });
});

canvas.addEventListener("click", checkGraphPoint);
drawCanvas();
