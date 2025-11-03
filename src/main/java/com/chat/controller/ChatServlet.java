package com.chat.controller;

import com.chat.dao.ConversationDAO;

import javax.servlet.RequestDispatcher;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet("/chat")
public class ChatServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("playerId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        Integer playerId = (Integer) session.getAttribute("playerId");

        String q = request.getParameter("q");
        ConversationDAO conversationDAO = new ConversationDAO();
        if (q != null && !q.trim().isEmpty()) {
            request.setAttribute("conversations", conversationDAO.searchConversationsByTitle(q.trim(), playerId));
        } else {
            request.setAttribute("conversations", conversationDAO.getConversations(playerId));
        }

        boolean isInclude = request.getAttribute("javax.servlet.include.request_uri") != null;
        if (isInclude) {
            try {
                RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/views/player/chat.jsp");
                rd.include(request, response);
                return;
            } catch (Exception e) {
                throw new IOException(e);
            }
        }

        StringBuilder redirectUrl = new StringBuilder(request.getContextPath()).append("/home?chat=open");
        if (q != null && !q.trim().isEmpty()) {
            redirectUrl.append("&q=").append(URLEncoder.encode(q.trim(), StandardCharsets.UTF_8));
        }
        response.sendRedirect(redirectUrl.toString());
    }
}