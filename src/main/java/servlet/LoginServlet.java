package servlet;

import db.DatabaseConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String error = request.getParameter("error");

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>Вход</title>");
        out.println("<style>");
        out.println("body { font-family: Arial; max-width: 500px; margin: 50px auto; padding: 20px; }");
        out.println("input { width: 100%; padding: 10px; margin: 10px 0; box-sizing: border-box; }");
        out.println("button { width: 100%; padding: 10px; background: #007bff; color: white; border: none; cursor: pointer; }");
        out.println("button:hover { background: #0056b3; }");
        out.println(".error { color: red; margin: 10px 0; }");
        out.println("a { color: #007bff; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<h1>Вход</h1>");

        if (error != null) {
            out.println("<div class='error'>" + error + "</div>");
        }

        out.println("<form method='post' action='/OrisPractice/login'>");
        out.println("<input name='username' type='text' placeholder='Имя пользователя' required>");
        out.println("<input name='password' type='password' placeholder='Пароль' required>");
        out.println("<button type='submit'>Войти</button>");
        out.println("</form>");
        out.println("<p>Нет аккаунта? <a href='/OrisPractice/register'>Зарегистрироваться</a></p>");
        out.println("</body>");
        out.println("</html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE username = ?");
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String hashedPassword = rs.getString("password");
                if (BCrypt.checkpw(password, hashedPassword)) {
                    HttpSession session = request.getSession();
                    session.setAttribute("userId", rs.getInt("id"));
                    session.setAttribute("username", rs.getString("username"));
                    response.sendRedirect("/OrisPractice/cart");
                    return;
                }
            }
            response.sendRedirect("/OrisPractice/login?error=" + URLEncoder.encode("Неверное имя пользователя или пароль", StandardCharsets.UTF_8));
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("/OrisPractice/login?error=" + URLEncoder.encode("Ошибка при входе", StandardCharsets.UTF_8));
        }
    }
}