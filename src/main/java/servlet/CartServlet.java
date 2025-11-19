package servlet;

import db.DatabaseConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");

        if ("add".equals(action)) {
            addToCart(request, response);
        } else if ("remove".equals(action)) {
            removeFromCart(request, response);
        } else {
            showCart(request, response);
        }
    }

    private void addToCart(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int productId = Integer.parseInt(request.getParameter("id"));
        HttpSession session = request.getSession();

        List<Integer> cart = (List<Integer>) session.getAttribute("cart");
        if (cart == null) {
            cart = new ArrayList<>();
        }

        cart.add(productId);
        session.setAttribute("cart", cart);

        response.sendRedirect("/OrisPractice/products");
    }

    private void removeFromCart(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int productId = Integer.parseInt(request.getParameter("id"));
        HttpSession session = request.getSession();

        List<Integer> cart = (List<Integer>) session.getAttribute("cart");
        if (cart != null) {
            cart.remove(Integer.valueOf(productId));
            session.setAttribute("cart", cart);
        }

        response.sendRedirect("/OrisPractice/cart");
    }

    private void showCart(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        HttpSession session = request.getSession();

        List<Integer> cart = (List<Integer>) session.getAttribute("cart");

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>Корзина</title>");
        out.println("<style>");
        out.println("body { font-family: Arial; max-width: 1000px; margin: 50px auto; padding: 20px; }");
        out.println("table { width: 100%; border-collapse: collapse; margin: 20px 0; }");
        out.println("th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }");
        out.println("th { background: #007bff; color: white; }");
        out.println("a { color: #007bff; text-decoration: none; }");
        out.println(".total { font-size: 20px; font-weight: bold; margin: 20px 0; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<h1>Корзина</h1>");

        if (cart == null || cart.isEmpty()) {
            out.println("<p>Корзина пуста</p>");
        } else {
            out.println("<table>");
            out.println("<tr><th>ID</th><th>Название</th><th>Цена</th><th>Действия</th></tr>");

            double total = 0;

            try (Connection conn = DatabaseConnection.getConnection()) {
                for (Integer productId : cart) {
                    PreparedStatement ps = conn.prepareStatement("SELECT * FROM products WHERE id = ?");
                    ps.setInt(1, productId);
                    ResultSet rs = ps.executeQuery();

                    if (rs.next()) {
                        double price = rs.getDouble("price");
                        total += price;

                        out.println("<tr>");
                        out.println("<td>" + rs.getInt("id") + "</td>");
                        out.println("<td>" + rs.getString("name") + "</td>");
                        out.println("<td>" + price + " ₽</td>");
                        out.println("<td><a href='/OrisPractice/cart?action=remove&id=" + productId + "'>Удалить</a></td>");
                        out.println("</tr>");
                    }
                }
            } catch (SQLException e) {
                out.println("<p>Ошибка: " + e.getMessage() + "</p>");
            }

            out.println("</table>");
            out.println("<p class='total'>Итого: " + total + " ₽</p>");
        }

        out.println("<a href='/OrisPractice/products'>Вернуться к товарам</a>");
        out.println("</body>");
        out.println("</html>");
    }
}