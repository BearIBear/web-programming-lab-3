package ru.itmo.web.lab3;

import jakarta.servlet.http.HttpServletRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Pattern;

record PointInput(BigDecimal x, BigDecimal y, BigDecimal r) {
    static final List<String> X_VALUES = List.of("-2", "-1.5", "-1", "-0.5", "0", "0.5", "1", "1.5", "2");
    static final List<String> R_VALUES = List.of("1", "1.5", "2", "2.5", "3");
    static final int MAX_NUMBER_LENGTH = 1024;
    static final int GRAPH_LIMIT = 5;

    private static final Pattern DECIMAL = Pattern.compile("-?[0-9]+(\\.[0-9]+)?");
    private static final BigDecimal MIN_Y = new BigDecimal("-3");
    private static final BigDecimal MAX_Y = new BigDecimal("5");
    private static final BigDecimal GRAPH_EDGE = BigDecimal.valueOf(GRAPH_LIMIT);

    static PointInput read(HttpServletRequest request) {
        BigDecimal x = readNumber(request, "x", "X");
        BigDecimal y = readNumber(request, "y", "Y");
        BigDecimal r = readNumber(request, "r", "R");

        if (!R_VALUES.contains(r.toPlainString())) {
            throw new IllegalArgumentException("Выберите R из списка");
        }

        String[] source = request.getParameterValues("source");
        if (source == null) {
            if (!X_VALUES.contains(x.toPlainString())) {
                throw new IllegalArgumentException("Выберите X из списка");
            }
            if (y.compareTo(MIN_Y) <= 0 || y.compareTo(MAX_Y) >= 0) {
                throw new IllegalArgumentException("Y должен быть строго между -3 и 5");
            }
        } else {
            if (source.length != 1 || !source[0].equals("graph")) {
                throw new IllegalArgumentException("Неизвестный способ задания точки");
            }
            if (x.abs().compareTo(GRAPH_EDGE) > 0 || y.abs().compareTo(GRAPH_EDGE) > 0) {
                throw new IllegalArgumentException("Точка находится за пределами графика");
            }
        }

        return new PointInput(x, y, r);
    }

    private static BigDecimal readNumber(HttpServletRequest request, String name, String label) {
        String[] values = request.getParameterValues(name);
        if (values == null || values.length != 1) {
            throw new IllegalArgumentException("Укажите одно значение " + label);
        }
        if (values[0].length() > MAX_NUMBER_LENGTH) {
            throw new IllegalArgumentException(label + ": не более " + MAX_NUMBER_LENGTH + " символов");
        }

        String value = values[0].strip().replace(',', '.');
        if (!DECIMAL.matcher(value).matches()) {
            throw new IllegalArgumentException(label + " должен быть десятичным числом");
        }

        return new BigDecimal(value).stripTrailingZeros();
    }
}
