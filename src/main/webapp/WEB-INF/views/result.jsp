<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="point" value="${requestScope.result}" />
<!doctype html>
<html lang="ru">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Результат проверки</title>
    <link rel="stylesheet" href="<c:url value='/assets/style.css' />" />
  </head>
  <body>
    <%@ include file="header.jspf" %>

    <main class="result-container">
      <section class="card">
        <h2>Результат проверки</h2>
        <div class="table-wrap">
          <table id="point-result">
            <thead>
              <tr>
                <th scope="col">X</th>
                <th scope="col">Y</th>
                <th scope="col">R</th>
                <th scope="col">Результат</th>
              </tr>
            </thead>
            <tbody>
              <%@ include file="point-row.jspf" %>
            </tbody>
          </table>
        </div>
        <a class="back-link" href="<c:url value='/' />">К форме проверки</a>
      </section>
    </main>
  </body>
</html>
