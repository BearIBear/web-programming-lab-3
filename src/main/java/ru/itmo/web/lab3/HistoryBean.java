package ru.itmo.web.lab3;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class HistoryBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<PointResult> results = new ArrayList<>();

    public synchronized void add(PointResult result) {
        results.add(0, result);
    }

    public synchronized List<PointResult> getResults() {
        // отдаём JSP копию списка, чтобы другие запросы могли добавлять точки
        return List.copyOf(results);
    }
}
