package com.chat.controller;

import com.chat.dao.MessageDAO;
import com.chat.model.Conversation;
import com.chat.model.Message;
import com.chat.model.Player;

import javax.servlet.RequestDispatcher;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

@WebServlet("/messages")
public class MessageServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("playerId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        Integer playerId = (Integer) session.getAttribute("playerId");
        request.setAttribute("currentUserId", playerId);

        String convIdStr = request.getParameter("conversationId");
        int conversationId = 0;
        if (convIdStr != null) {
            try { conversationId = Integer.parseInt(convIdStr); } catch (NumberFormatException ignored) {}
        }

        // Load messages - pass viewer/player id so nicknames set by this user are applied
        MessageDAO messageDAO = new MessageDAO();
        List<Message> messages = messageDAO.getMessages(conversationId, playerId);
        request.setAttribute("messages", messages);
        request.setAttribute("conversationId", conversationId);

        if (messages != null && !messages.isEmpty()) {
            if (messages.get(0).getConversation() != null) {
                Conversation conv = messages.get(0).getConversation();
                if (Objects.equals(conv.getType(), "direct")) {
                    for (Message msg : messages) {
                        Player sender = msg.getSender();
                        if (sender != null && sender.getId() != playerId && sender.getUsername() != null && sender.getImageUrl() != null) {
                            request.setAttribute("conversationTitle", sender.getUsername());
                            request.setAttribute("conversationImage", sender.getImageUrl());
                            break;
                        }
                    }
                } else {
                    request.setAttribute("conversationTitle", conv.getTitle());
                    request.setAttribute("conversationImage", conv.getImageUrl());
                }
            }
        }

        boolean isInclude = request.getAttribute("javax.servlet.include.request_uri") != null;
        if (isInclude) {
            try {
                RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/views/player/message.jsp");
                rd.include(request, response);
                return;
            } catch (Exception e) {
                throw new IOException(e);
            }
        }
        response.sendRedirect(request.getContextPath() + "/home?chat=open&conversationId=" + conversationId);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("playerId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String convIdStr = request.getParameter("conversationId");
        int conversationId = 0;
        try { conversationId = Integer.parseInt(convIdStr); } catch (Exception ignored) {}

        response.sendRedirect(request.getContextPath() + "/home?chat=open&conversationId=" + conversationId);
    }
}
