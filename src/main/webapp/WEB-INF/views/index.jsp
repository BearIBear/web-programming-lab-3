<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:useBean id="history" type="ru.itmo.web.lab3.HistoryBean" scope="session" />
<c:set var="points" value="${history.results}" />
<c:set var="selectedR" value="${empty points ? '' : points[0].r}" />
<!doctype html>
<html lang="ru">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Лабораторная работа №3</title>
    <link rel="stylesheet" href="<c:url value='/assets/style.css' />" />
    <script src="<c:url value='/assets/script.js' />" defer></script>
  </head>
  <body>
    <%@ include file="header.jspf" %>

    <main class="main-container">
      <section class="card canvas-card">
        <h2>Координатная плоскость</h2>
        <canvas id="graphCanvas" width="360" height="360" data-limit="${applicationScope.graphLimit}"
          aria-label="Область проверки на координатной плоскости">
          Для проверки точки используйте форму
        </canvas>
        <p class="hint">Кликните по графику, чтобы проверить точку</p>
        <p class="status" id="graph-status" role="status"></p>
      </section>

      <section class="card">
        <h2>Параметры точки</h2>
        <form id="point-form" action="<c:url value='/' />" method="post" novalidate>
          <fieldset class="form-group">
            <legend>Координата X</legend>
            <div class="radio-group">
              <c:forEach var="x" items="${applicationScope.xValues}">
                <label>
                  <input type="radio" name="x" value="${x}" ${x eq '0' ? 'checked' : ''} /> ${x}
                </label>
              </c:forEach>
            </div>
            <p class="error-message" id="x-error" role="status"></p>
          </fieldset>

          <div class="form-group">
            <label class="form-label" for="y-val">Координата Y</label>
            <input type="text" id="y-val" name="y" inputmode="decimal" autocomplete="off"
              maxlength="${applicationScope.maxNumberLength}" placeholder="-3 &lt; Y &lt; 5"
              aria-describedby="y-error" />
            <p class="error-message" id="y-error" role="status"></p>
          </div>

          <fieldset class="form-group">
            <legend>Радиус R</legend>
            <div class="radio-group">
              <c:forEach var="r" items="${applicationScope.rValues}">
                <label>
                  <input type="radio" name="r" value="${r}" ${r eq selectedR ? 'checked' : ''} /> ${r}
                </label>
              </c:forEach>
            </div>
            <p class="error-message" id="r-error" role="status"></p>
          </fieldset>

          <button type="submit" class="submit-button">Проверить точку</button>
          <c:if test="${not empty requestScope.error}">
            <p class="error-message server-error" id="request-error" role="alert">
              <c:out value="${requestScope.error}" />
            </p>
          </c:if>
        </form>
      </section>

      <section class="card table-card">
        <h2>История проверок</h2>
        <div class="table-wrap">
          <table id="result-table">
            <thead>
              <tr>
                <th scope="col">X</th>
                <th scope="col">Y</th>
                <th scope="col">R</th>
                <th scope="col">Результат</th>
              </tr>
            </thead>
            <tbody id="result-body">
              <c:if test="${empty points}">
                <tr id="empty-history">
                  <td colspan="4">Проверок пока нет</td>
                </tr>
              </c:if>
              <c:forEach var="point" items="${points}">
                <%@ include file="point-row.jspf" %>
              </c:forEach>
            </tbody>
          </table>
        </div>
      </section>
    </main>
  </body>
</html>
