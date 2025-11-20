<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%
    request.setAttribute("title", "Список товаров");
%>
<%@ include file="WEB-INF/header.jsp" %>

<a class="btn" href="/OrisPractice/products?action=add">Добавить товар</a>
<a class="btn" href="/OrisPractice/cart">Корзина</a>

<table>
    <tr>
        <th>ID</th>
        <th>Название</th>
        <th>Цена</th>
        <th>Описание</th>
        <th>Действия</th>
    </tr>
    <c:forEach var="product" items="${products}">
        <tr>
            <td>${product.id}</td>
            <td>${product.name}</td>
            <td>${product.price} ₽</td>
            <td>${product.description}</td>
            <td>
                <a href="/OrisPractice/products?action=view&id=${product.id}">Просмотр</a> |
                <a href="/OrisPractice/products?action=edit&id=${product.id}">Редактировать</a> |
                <a href="/OrisPractice/cart?action=add&id=${product.id}">В корзину</a>
            </td>
        </tr>
    </c:forEach>
</table>

<%@ include file="WEB-INF/footer.jsp" %>