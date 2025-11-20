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
        request.getRequestDispatcher("/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (username == null || username.trim().isEmpty()) {
            response.sendRedirect("/OrisPractice/register.jsp?error=" + URLEncoder.encode("Имя пользователя не может быть пустым", StandardCharsets.UTF_8));
            return;
        }

        if (email == null || email.trim().isEmpty()) {
            response.sendRedirect("/OrisPractice/register.jsp?error=" + URLEncoder.encode("Email не может быть пустым", StandardCharsets.UTF_8));
            return;
        }

        if (password == null || password.trim().isEmpty()) {
            response.sendRedirect("/OrisPractice/register.jsp?error=" + URLEncoder.encode("Пароль не может быть пустым", StandardCharsets.UTF_8));
            return;
        }

        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("INSERT INTO users (username, email, password) VALUES (?, ?, ?)");
            ps.setString(1, username);
            ps.setString(2, email);
            ps.setString(3, hashedPassword);
            ps.executeUpdate();

            response.sendRedirect("/OrisPractice/login.jsp");
        } catch (SQLException e) {
            if (e.getMessage().contains("unique")) {
                response.sendRedirect("/OrisPractice/register.jsp?error=" + URLEncoder.encode("Пользователь с таким именем или email уже существует", StandardCharsets.UTF_8));
            } else {
                response.sendRedirect("/OrisPractice/register.jsp?error=" + URLEncoder.encode("Ошибка регистрации", StandardCharsets.UTF_8));
            }
        }
    }
}