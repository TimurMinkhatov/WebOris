<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%
    request.setAttribute("title", "Корзина");
%>
<%@ include file="WEB-INF/header.jsp" %>

<c:choose>
    <c:when test="${empty cartProducts}">
        <p>Корзина пуста</p>
    </c:when>
    <c:otherwise>
        <table>
            <tr>
                <th>ID</th>
                <th>Название</th>
                <th>Цена</th>
                <th>Действия</th>
            </tr>
            <c:forEach var="product" items="${cartProducts}">
                <tr>
                    <td>${product.id}</td>
                    <td>${product.name}</td>
                    <td>${product.price} ₽</td>
                    <td><a href="/OrisPractice/cart?action=remove&id=${product.id}">Удалить</a></td>
                </tr>
            </c:forEach>
        </table>
        <p style="font-size: 20px; font-weight: bold;">Итого: ${total} ₽</p>
    </c:otherwise>
</c:choose>

<a href="/OrisPractice/products">Вернуться к товарам</a>

<%@ include file="WEB-INF/footer.jsp" %>