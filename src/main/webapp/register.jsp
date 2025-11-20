<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    request.setAttribute("title", "Регистрация");
%>
<%@ include file="WEB-INF/header.jsp" %>

<% if (request.getParameter("error") != null) { %>
    <div class="error"><%= request.getParameter("error") %></div>
<% } %>

<form method="post" action="/OrisPractice/register" style="max-width: 500px;">
    <input name="username" type="text" placeholder="Имя пользователя" required>
    <input name="email" type="email" placeholder="Email" required>
    <input name="password" type="password" placeholder="Пароль" required>
    <button type="submit" class="btn">Зарегистрироваться</button>
</form>
<p>Уже есть аккаунт? <a href="/OrisPractice/login.jsp">Войти</a></p>

<%@ include file="WEB-INF/footer.jsp" %>