<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    request.setAttribute("title", request.getAttribute("product") == null ? "Добавить товар" : "Редактировать товар");
%>
<%@ include file="WEB-INF/header.jsp" %>

<form method="post" action="/OrisPractice/products" style="max-width: 600px;">
    <input type="hidden" name="action" value="${product == null ? 'create' : 'update'}">
    <% if (request.getAttribute("product") != null) { %>
        <input type="hidden" name="id" value="${product.id}">
    <% } %>
    <input name="name" placeholder="Название" value="${product.name}" required>
    <input name="price" type="number" step="0.01" placeholder="Цена" value="${product.price}" required>
    <textarea name="description" placeholder="Описание" rows="5">${product.description}</textarea>
    <button type="submit" class="btn">${product == null ? 'Добавить' : 'Сохранить'}</button>
</form>

<% if (request.getAttribute("product") != null) { %>
    <form method="post" action="/OrisPractice/products" style="max-width: 600px;">
        <input type="hidden" name="action" value="delete">
        <input type="hidden" name="id" value="${product.id}">
        <button type="submit" class="btn btn-danger">Удалить</button>
    </form>
<% } %>

<a href="/OrisPractice/products">Назад к списку</a>

<%@ include file="WEB-INF/footer.jsp" %>