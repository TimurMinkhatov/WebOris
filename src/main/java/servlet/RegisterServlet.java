package servlet;

import db.DatabaseConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String error = request.getParameter("error");

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>Регистрация</title>");
        out.println("<style>");
        out.println("body { font-family: Arial; max-width: 500px; margin: 50px auto; padding: 20px; }");
        out.println("input { width: 100%; padding: 10px; margin: 10px 0; box-sizing: border-box; }");
        out.println("button { width: 100%; padding: 10px; background: #28a745; color: white; border: none; cursor: pointer; }");
        out.println("button:hover { background: #218838; }");
        out.println(".error { color: red; margin: 10px 0; }");
        out.println("a { color: #007bff; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<h1>Регистрация</h1>");

        if (error != null) {
            out.println("<div class='error'>" + error + "</div>");
        }

        out.println("<form method='post' action='/OrisPractice/register'>");
        out.println("<input name='username' type='text' placeholder='Имя пользователя' required>");
        out.println("<input name='email' type='email' placeholder='Email' required>");
        out.println("<input name='password' type='password' placeholder='Пароль' required>");
        out.println("<button type='submit'>Зарегистрироваться</button>");
        out.println("</form>");
        out.println("<p>Уже есть аккаунт? <a href='/OrisPractice/login'>Войти</a></p>");
        out.println("</body>");
        out.println("</html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (username == null || username.trim().isEmpty()) {
            response.sendRedirect("/OrisPractice/register?error=" + URLEncoder.encode("Имя пользователя не может быть пустым", StandardCharsets.UTF_8));
            return;
        }

        if (email == null || email.trim().isEmpty()) {
            response.sendRedirect("/OrisPractice/register?error=" + URLEncoder.encode("Email не может быть пустым", StandardCharsets.UTF_8));
            return;
        }

        if (password == null || password.trim().isEmpty()) {
            response.sendRedirect("/OrisPractice/register?error=" + URLEncoder.encode("Пароль не может быть пустым", StandardCharsets.UTF_8));
            return;
        }

        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("INSERT INTO users (username, email, password) VALUES (?, ?, ?)");
            ps.setString(1, username);
            ps.setString(2, email);
            ps.setString(3, hashedPassword);
            ps.executeUpdate();

            response.sendRedirect("/OrisPractice/login");
        } catch (SQLException e) {
            if (e.getMessage().contains("unique")) {
                response.sendRedirect("/OrisPractice/register?error=" + URLEncoder.encode("Пользователь с таким именем или email уже существует", StandardCharsets.UTF_8));
            } else {
                response.sendRedirect("/OrisPractice/register?error=" + URLEncoder.encode("Ошибка регистрации", StandardCharsets.UTF_8));
            }
        }
    }
}