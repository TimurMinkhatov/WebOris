package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/form")
public class FormServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String error = request.getParameter("error");

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>Форма регистрации</title>");
        out.println("<style>");
        out.println("body { font-family: Arial; max-width: 500px; margin: 50px auto; padding: 20px; }");
        out.println("input { width: 100%; padding: 10px; margin: 10px 0; box-sizing: border-box; }");
        out.println("button { width: 100%; padding: 10px; background: #007bff; color: white; border: none; cursor: pointer; }");
        out.println("button:hover { background: #0056b3; }");
        out.println(".error { color: red; margin: 10px 0; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<h1>Регистрация</h1>");

        if (error != null) {
            out.println("<div class='error'>" + error + "</div>");
        }

        out.println("<form method='post' action='/OrisPractice/form'>");
        out.println("<input name='login' type='text' placeholder='Логин' required>");
        out.println("<input name='email' type='text' placeholder='Email' required>");
        out.println("<input name='password' type='password' placeholder='Пароль' required>");
        out.println("<input name='message' type='text' placeholder='Сообщение' required>");
        out.println("<button type='submit'>Отправить</button>");
        out.println("</form>");
        out.println("</body>");
        out.println("</html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String login = request.getParameter("login");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String message = request.getParameter("message");

        if (login == null || login.trim().isEmpty()) {
            response.sendRedirect("/OrisPractice/form?error=Логин не может быть пустым");
            return;
        }

        if (email == null || email.trim().isEmpty()) {
            response.sendRedirect("/OrisPractice/form?error=Email не может быть пустым");
            return;
        }

        if (!email.contains("@")) {
            response.sendRedirect("/OrisPractice/form?error=Email должен содержать @");
            return;
        }

        if (password == null || password.trim().isEmpty()) {
            response.sendRedirect("/OrisPractice/form?error=Пароль не может быть пустым");
            return;
        }

        if (message == null || message.trim().isEmpty()) {
            response.sendRedirect("/OrisPractice/form?error=Сообщение не может быть пустым");
            return;
        }

        String filePath = getServletContext().getRealPath("/data.txt");
        FileWriter writer = new FileWriter(filePath, true);
        writer.write("Логин: " + login + "\n");
        writer.write("Email: " + email + "\n");
        writer.write("Пароль: " + password + "\n");
        writer.write("Сообщение: " + message + "\n");
        writer.write("---\n");
        writer.close();

        response.sendRedirect("/OrisPractice/success.html");
    }
}