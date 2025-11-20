package servlet;

import db.DatabaseConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Product;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/products")
public class ProductServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");

        if ("add".equals(action)) {
            showAddForm(response);
        } else if ("edit".equals(action)) {
            showEditForm(request, response);
        } else if ("view".equals(action)) {
            showProduct(request, response);
        } else {
            showAllProducts(response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");

        if ("create".equals(action)) {
            createProduct(request, response);
        } else if ("update".equals(action)) {
            updateProduct(request, response);
        } else if ("delete".equals(action)) {
            deleteProduct(request, response);
        }
    }

    private void showAllProducts(HttpServletResponse response) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>Список товаров</title>");
        out.println("<style>");
        out.println("body { font-family: Arial; max-width: 1000px; margin: 50px auto; padding: 20px; }");
        out.println("table { width: 100%; border-collapse: collapse; margin: 20px 0; }");
        out.println("th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }");
        out.println("th { background: #007bff; color: white; }");
        out.println("a { color: #007bff; text-decoration: none; margin: 0 5px; }");
        out.println("a:hover { text-decoration: underline; }");
        out.println(".btn { display: inline-block; padding: 10px 20px; background: #28a745; color: white; text-decoration: none; margin: 20px 10px 20px 0; }");
        out.println(".btn:hover { background: #218838; }");
        out.println(".logout { background: #dc3545; }");
        out.println(".logout:hover { background: #c82333; }");
        out.println(".header { display: flex; justify-content: space-between; align-items: center; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='header'>");
        out.println("<h1>Список товаров</h1>");
        out.println("<a class='btn logout' href='/OrisPractice/logout'>Выход</a>");
        out.println("</div>");
        out.println("<a class='btn' href='/OrisPractice/products?action=add'>Добавить товар</a>");
        out.println("<a class='btn' href='/OrisPractice/cart'>Корзина</a>");

        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM products ORDER BY id");

            out.println("<table>");
            out.println("<tr><th>ID</th><th>Название</th><th>Цена</th><th>Описание</th><th>Действия</th></tr>");

            while (rs.next()) {
                out.println("<tr>");
                out.println("<td>" + rs.getInt("id") + "</td>");
                out.println("<td>" + rs.getString("name") + "</td>");
                out.println("<td>" + rs.getDouble("price") + " ₽</td>");
                out.println("<td>" + rs.getString("description") + "</td>");
                out.println("<td>");
                out.println("<a href='/OrisPractice/products?action=view&id=" + rs.getInt("id") + "'>Просмотр</a> | ");
                out.println("<a href='/OrisPractice/products?action=edit&id=" + rs.getInt("id") + "'>Редактировать</a> | ");
                out.println("<a href='/OrisPractice/cart?action=add&id=" + rs.getInt("id") + "'>В корзину</a>");
                out.println("</td>");
                out.println("</tr>");
            }

            out.println("</table>");

        } catch (SQLException e) {
            out.println("<p>Ошибка: " + e.getMessage() + "</p>");
        }

        out.println("</body>");
        out.println("</html>");
    }

    private void showAddForm(HttpServletResponse response) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>Добавить товар</title>");
        out.println("<style>");
        out.println("body { font-family: Arial; max-width: 600px; margin: 50px auto; padding: 20px; }");
        out.println("input, textarea { width: 100%; padding: 10px; margin: 10px 0; box-sizing: border-box; }");
        out.println("button { width: 100%; padding: 10px; background: #28a745; color: white; border: none; cursor: pointer; }");
        out.println("button:hover { background: #218838; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<h1>Добавить товар</h1>");
        out.println("<form method='post' action='/OrisPractice/products'>");
        out.println("<input type='hidden' name='action' value='create'>");
        out.println("<input name='name' placeholder='Название' required>");
        out.println("<input name='price' type='number' step='0.01' placeholder='Цена' required>");
        out.println("<textarea name='description' placeholder='Описание' rows='5'></textarea>");
        out.println("<button type='submit'>Добавить</button>");
        out.println("</form>");
        out.println("<a href='/OrisPractice/products'>Назад к списку</a>");
        out.println("</body>");
        out.println("</html>");
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        int id = Integer.parseInt(request.getParameter("id"));

        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM products WHERE id = ?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                out.println("<!DOCTYPE html>");
                out.println("<html>");
                out.println("<head>");
                out.println("<meta charset='UTF-8'>");
                out.println("<title>Редактировать товар</title>");
                out.println("<style>");
                out.println("body { font-family: Arial; max-width: 600px; margin: 50px auto; padding: 20px; }");
                out.println("input, textarea { width: 100%; padding: 10px; margin: 10px 0; box-sizing: border-box; }");
                out.println("button { width: 100%; padding: 10px; margin: 5px 0; border: none; cursor: pointer; color: white; }");
                out.println(".save { background: #007bff; }");
                out.println(".save:hover { background: #0056b3; }");
                out.println(".delete { background: #dc3545; }");
                out.println(".delete:hover { background: #c82333; }");
                out.println("</style>");
                out.println("</head>");
                out.println("<body>");
                out.println("<h1>Редактировать товар</h1>");
                out.println("<form method='post' action='/OrisPractice/products'>");
                out.println("<input type='hidden' name='action' value='update'>");
                out.println("<input type='hidden' name='id' value='" + rs.getInt("id") + "'>");
                out.println("<input name='name' value='" + rs.getString("name") + "' required>");
                out.println("<input name='price' type='number' step='0.01' value='" + rs.getDouble("price") + "' required>");
                out.println("<textarea name='description' rows='5'>" + rs.getString("description") + "</textarea>");
                out.println("<button type='submit' class='save'>Сохранить</button>");
                out.println("</form>");
                out.println("<form method='post' action='/OrisPractice/products'>");
                out.println("<input type='hidden' name='action' value='delete'>");
                out.println("<input type='hidden' name='id' value='" + rs.getInt("id") + "'>");
                out.println("<button type='submit' class='delete'>Удалить</button>");
                out.println("</form>");
                out.println("<a href='/OrisPractice/products'>Назад к списку</a>");
                out.println("</body>");
                out.println("</html>");
            }
        } catch (SQLException e) {
            out.println("<p>Ошибка: " + e.getMessage() + "</p>");
        }
    }

    private void showProduct(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        int id = Integer.parseInt(request.getParameter("id"));

        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM products WHERE id = ?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                out.println("<!DOCTYPE html>");
                out.println("<html>");
                out.println("<head>");
                out.println("<meta charset='UTF-8'>");
                out.println("<title>" + rs.getString("name") + "</title>");
                out.println("<style>");
                out.println("body { font-family: Arial; max-width: 600px; margin: 50px auto; padding: 20px; }");
                out.println("h1 { color: #333; }");
                out.println("p { line-height: 1.6; }");
                out.println(".price { font-size: 24px; color: #28a745; font-weight: bold; }");
                out.println("a { color: #007bff; text-decoration: none; }");
                out.println("</style>");
                out.println("</head>");
                out.println("<body>");
                out.println("<h1>" + rs.getString("name") + "</h1>");
                out.println("<p class='price'>" + rs.getDouble("price") + " ₽</p>");
                out.println("<p>" + rs.getString("description") + "</p>");
                out.println("<a href='/OrisPractice/products'>Назад к списку</a>");
                out.println("</body>");
                out.println("</html>");
            }
        } catch (SQLException e) {
            out.println("<p>Ошибка: " + e.getMessage() + "</p>");
        }
    }

    private void createProduct(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String name = request.getParameter("name");
        double price = Double.parseDouble(request.getParameter("price"));
        String description = request.getParameter("description");

        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("INSERT INTO products (name, price, description) VALUES (?, ?, ?)");
            ps.setString(1, name);
            ps.setDouble(2, price);
            ps.setString(3, description);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        response.sendRedirect("/OrisPractice/products");
    }

    private void updateProduct(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        String name = request.getParameter("name");
        double price = Double.parseDouble(request.getParameter("price"));
        String description = request.getParameter("description");

        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("UPDATE products SET name = ?, price = ?, description = ? WHERE id = ?");
            ps.setString(1, name);
            ps.setDouble(2, price);
            ps.setString(3, description);
            ps.setInt(4, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        response.sendRedirect("/OrisPractice/products");
    }

    private void deleteProduct(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int id = Integer.parseInt(request.getParameter("id"));

        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM products WHERE id = ?");
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        response.sendRedirect("/OrisPractice/products");
    }
}