<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    request.setAttribute("title", "Вход");
%>
<%@ include file="WEB-INF/header.jsp" %>

<% if (request.getParameter("error") != null) { %>
    <div class="error"><%= request.getParameter("error") %></div>
<% } %>

<form method="post" action="/OrisPractice/login" style="max-width: 500px;">
    <input name="username" type="text" placeholder="Имя пользователя" required>
    <input name="password" type="password" placeholder="Пароль" required>
    <button type="submit" class="btn btn-primary">Войти</button>
</form>
<p>Нет аккаунта? <a href="/OrisPractice/register.jsp">Зарегистрироваться</a></p>

<%@ include file="WEB-INF/footer.jsp" %>