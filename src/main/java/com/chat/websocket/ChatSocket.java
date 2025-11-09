package com.chat.websocket;

import com.chat.dao.MessageDAO;
import com.chat.dao.PlayerDAO;
import com.chat.model.Conversation;
import com.chat.model.Message;
import com.chat.model.Player;
import com.google.gson.Gson;

import javax.servlet.http.HttpSession;
import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint(value = "/ws/{conversationId}", configurator = HttpSessionConfigurator.class)
public class ChatSocket {
    private static final Gson gson = new Gson();
    // Map conversationId -> (sessionId -> Session)
    private static final Map<Integer, Map<String, Session>> rooms = new ConcurrentHashMap<>();

    private int conversationId;
    private Integer playerId;
    private String username;
    private String imageUrl;

    @OnOpen
    public void onOpen(Session session, @PathParam("conversationId") int convId, EndpointConfig config) {
        this.conversationId = convId;

        // Prefer pid from WebSocket query parameter to reliably identify the connecting player for this socket.
        try {
            Map<String, List<String>> paramMap = session.getRequestParameterMap();
            if (paramMap != null) {
                List<String> pvals = paramMap.get("pid");
                if (pvals != null && !pvals.isEmpty()) {
                    try {
                        this.playerId = Integer.valueOf(pvals.get(0));
                    } catch (NumberFormatException ignored) {
                        System.out.println("WebSocket pid parameter invalid: " + pvals.get(0));
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Unable to read WebSocket request parameters: " + e.getMessage());
        }

        // Fallback to HttpSession attributes if pid is not provided
        if (this.playerId == null) {
            HttpSession httpSession = (HttpSession) config.getUserProperties().get(HttpSessionConfigurator.HTTP_SESSION);
            if (httpSession != null) {
                Object pid = httpSession.getAttribute("playerId");
                Object uname = httpSession.getAttribute("username");
                Object img = httpSession.getAttribute("imageUrl");
                if (pid instanceof Integer) {
                    this.playerId = (Integer) pid;
                } else if (pid instanceof String) {
                    try { this.playerId = Integer.valueOf((String) pid); } catch (Exception ignored) {}
                }
                if (uname instanceof String) this.username = (String) uname;
                if (img instanceof String) this.imageUrl = (String) img;
            }
        }

        // If we have playerId but no username/imageUrl yet, try loading from DB
        if (this.playerId != null && (this.username == null || this.imageUrl == null)) {
            try {
                PlayerDAO pdao = new PlayerDAO();
                Player p = pdao.findById(this.playerId);
                if (p != null) {
                    if (this.username == null) this.username = p.getUsername();
                    if (this.imageUrl == null) this.imageUrl = p.getImageUrl();
                }
            } catch (Exception e) {
                System.err.println("Failed to load player info for pid=" + this.playerId + ": " + e.getMessage());
            }
        }

        // rooms map holds sessions per conversation
        rooms.computeIfAbsent(convId, k -> new ConcurrentHashMap<>()).put(session.getId(), session);

        System.out.println("WebSocket opened: conv=" + convId + " pid=" + this.playerId + " sessId=" + session.getId());
    }

    @OnMessage
    public void onMessage(Session session, String text) {
        try {
            Map<?,?> payload = gson.fromJson(text, Map.class);
            String type = payload != null ? String.valueOf(payload.get("type")) : null;
            if (!"message".equals(type)) {
                System.out.println("Message type không hợp lệ: " + type);
                return;
            }
            String content = payload.get("content") != null ? payload.get("content").toString().trim() : null;

            System.out.println(" Nhận tin nhắn: " + content);
            System.out.println("   PlayerId: " + playerId);
            System.out.println("   ConversationId: " + conversationId);

            if (content == null || content.isEmpty() || playerId == null || conversationId <= 0) {
                System.out.println("Dữ liệu không hợp lệ");
                return;
            }

            MessageDAO dao = new MessageDAO();

            // Persist message
            Message msg = new Message();
            msg.setContent(content);
            msg.setCreatedAt(LocalDateTime.now());
            Conversation conv = new Conversation();
            conv.setId(conversationId);
            msg.setConversation(conv);
            Player sender = new Player();
            sender.setId(playerId);
            sender.setUsername(username);
            sender.setImageUrl(imageUrl);
            msg.setSender(sender);

            boolean ok = dao.saveMessage(msg);
            System.out.println("   Save result: " + ok);
            System.out.println("   Message ID sau khi lưu: " + msg.getId());

            if (!ok) {
                System.out.println("Lưu tin nhắn thất bại");
                return;
            }

            // Broadcast to room
            OutgoingMessage out = new OutgoingMessage();
            out.type = "message";
            out.id = msg.getId();
            out.content = msg.getContent();
            out.createdAt = msg.getCreatedAt().toString();
            out.conversationId = conversationId;
            out.senderId = playerId;
            out.senderUsername = username;
            out.senderImageUrl = imageUrl;
            String json = gson.toJson(out);

            System.out.println("✅ Broadcast tin nhắn ID: " + msg.getId());
            broadcast(conversationId, json);
        } catch (Exception e) {
            System.err.println("❌ WebSocket onMessage error: " + e.getMessage());
            e.printStackTrace(); // In full stack trace
        }
    }

    @OnClose
    public void onClose(Session session, CloseReason reason) {
        Map<String, Session> map = rooms.get(conversationId);
        if (map != null) {
            map.remove(session.getId());
            if (map.isEmpty()) rooms.remove(conversationId);
        }
    }

    @OnError
    public void onError(Session session, Throwable thr) {
        System.err.println("WebSocket error: " + (thr != null ? thr.getMessage() : "unknown"));
    }

    private void broadcast(int convId, String message) {
        Map<String, Session> map = rooms.get(convId);
        if (map == null) return;
        Set<Map.Entry<String, Session>> entries = map.entrySet();
        for (Map.Entry<String, Session> e : entries) {
            Session s = e.getValue();
            if (s.isOpen()) {
                try { s.getBasicRemote().sendText(message); } catch (IOException ignored) {}
            }
        }
    }

    // DTO for outgoing payload
    static class OutgoingMessage {
        String type;
        int id;
        int conversationId;
        int senderId;
        String senderUsername;
        String senderImageUrl;
        String content;
        String createdAt; // ISO string
    }
}
