<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    request.setAttribute("title", request.getAttribute("product") != null ? ((model.Product)request.getAttribute("product")).getName() : "Товар");
%>
<%@ include file="WEB-INF/header.jsp" %>

<h2>${product.name}</h2>
<p style="font-size: 24px; color: #28a745; font-weight: bold;">${product.price} ₽</p>
<p>${product.description}</p>
<a href="/OrisPractice/products">Назад к списку</a>

<%@ include file="WEB-INF/footer.jsp" %>