package com.chat.controller;

import com.chat.dao.PlayerDAO;
import com.chat.model.Player;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/player/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            request.setAttribute("error", "Please enter both username and password.");
            request.getRequestDispatcher("/WEB-INF/views/player/login.jsp").forward(request, response);
            return;
        }

        String u = username.trim();
        PlayerDAO playerDAO = new PlayerDAO();
        Player dbUser = playerDAO.findByUsername(u);

        if (dbUser == null) {
            request.setAttribute("error", "Username does not exist.");
            request.setAttribute("username", u);
            request.getRequestDispatcher("/WEB-INF/views/player/login.jsp").forward(request, response);
            return;
        }

        String stored = dbUser.getPassword();
        boolean matched = false;

        if (stored != null && !stored.isEmpty()) {
            stored = stored.trim();
            try {
                if (stored.startsWith("$2a$") || stored.startsWith("$2b$") || stored.startsWith("$2y$")) {
                    matched = encoder.matches(password, stored);
                } else {
                    // Fallback plain compare (legacy/dev only)
                    matched = stored.equals(password);
                }
            } catch (Exception e) {
                System.err.println("Password check error: " + e.getMessage());
                e.printStackTrace();
            }
        }

        if (!matched) {
            request.setAttribute("error", "Incorrect password.");
            request.setAttribute("username", u);
            request.getRequestDispatcher("/WEB-INF/views/player/login.jsp").forward(request, response);
            return;
        }

        HttpSession session = request.getSession();
        session.setAttribute("playerId", dbUser.getId());
        session.setAttribute("username", dbUser.getUsername());
        session.setAttribute("imageUrl", dbUser.getImageUrl());

        response.sendRedirect(request.getContextPath() + "/home");
    }
}