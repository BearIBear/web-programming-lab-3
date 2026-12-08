package ru.itmo.web.lab3;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class ControllerServlet extends HttpServlet {
    static final String FORM_VIEW = "/WEB-INF/views/index.jsp";

    @Override
    public void init() {
        getServletContext().setAttribute("xValues", PointInput.X_VALUES);
        getServletContext().setAttribute("rValues", PointInput.R_VALUES);
        getServletContext().setAttribute("maxNumberLength", PointInput.MAX_NUMBER_LENGTH);
        getServletContext().setAttribute("graphLimit", PointInput.GRAPH_LIMIT);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        if (hasPointParameters(request)) {
            response.setHeader("Allow", "POST");
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }

        request.getRequestDispatcher(FORM_VIEW).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        if (hasPointParameters(request)) {
            // передаём запрос по имени сервлета
            getServletContext().getNamedDispatcher("AreaCheckServlet").forward(request, response);
        } else {
            request.getRequestDispatcher(FORM_VIEW).forward(request, response);
        }
    }

    private boolean hasPointParameters(HttpServletRequest request) {
        return request.getParameter("x") != null
                || request.getParameter("y") != null
                || request.getParameter("r") != null;
    }
}
