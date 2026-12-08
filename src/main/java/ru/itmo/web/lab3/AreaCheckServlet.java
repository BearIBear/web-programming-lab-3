package ru.itmo.web.lab3;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class AreaCheckServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PointInput point;
        try {
            point = PointInput.read(request);
        } catch (IllegalArgumentException error) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("error", error.getMessage());
            request.getRequestDispatcher(ControllerServlet.FORM_VIEW).forward(request, response);
            return;
        }

        boolean hit = AreaChecker.isHit(point.x(), point.y(), point.r());
        PointResult result = new PointResult(point, hit);
        HistoryBean history = (HistoryBean) request.getSession().getAttribute("history");
        history.add(result);

        request.setAttribute("result", result);
        request.getRequestDispatcher("/WEB-INF/views/result.jsp").forward(request, response);
    }
}
