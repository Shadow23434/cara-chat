package com.chat.dao;

import com.chat.model.Conversation;
import com.chat.model.Message;
import com.chat.model.Player;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MessageDAO extends DAO {
    public MessageDAO() {}

    public List<Message> getMessages(int conversationId) {
        return getMessages(conversationId, -1);
    }

    public List<Message> getMessages(int conversationId, int viewerPlayerId) {
        List<Message> messages = new ArrayList<>();

        Map<Integer, String> nicknames = null;
        if (viewerPlayerId > 0) {
            NicknameDAO nicknameDAO = new NicknameDAO();
            nicknames = nicknameDAO.getAllNicknamesInConversation(conversationId, viewerPlayerId);
        }

        String sql = "SELECT m.id, m.content, m.createdAt, m.tblConversationId, m.tblPlayerId, " +
                     "       c.title AS convTitle, c.imageUrl AS convImageUrl, c.type AS convType, " +
                     "       p.username AS senderUsername, p.imageUrl AS senderImageUrl " +
                     "FROM tblMessage m " +
                     "JOIN tblConversation c ON m.tblConversationId = c.id " +
                     "JOIN tblPlayer p ON m.tblPlayerId = p.id " +
                     "WHERE m.tblConversationId = ? " +
                     "ORDER BY m.createdAt ASC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, conversationId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Message msg = new Message();
                    msg.setId(rs.getInt("id"));
                    msg.setContent(rs.getString("content"));
                    java.sql.Timestamp ts = rs.getTimestamp("createdAt");
                    if (ts != null) {
                        msg.setCreatedAt(ts.toLocalDateTime());
                    }

                    // Set Conversation (id, title, imageUrl)
                    Conversation conv = new Conversation();
                    conv.setId(rs.getInt("tblConversationId"));
                    conv.setTitle(rs.getString("convTitle"));
                    conv.setImageUrl(rs.getString("convImageUrl"));
                    conv.setType(rs.getString("convType"));
                    msg.setConversation(conv);

                    // Set Sender (id, username, imageUrl)
                    Player sender = new Player();
                    int senderId = rs.getInt("tblPlayerId");
                    sender.setId(senderId);

                    String displayName = rs.getString("senderUsername");

                    // Apply nickname if available
                    if (nicknames != null) {
                        String nick = nicknames.get(senderId);
                        if (nick != null && !nick.trim().isEmpty()) {
                            displayName = nick;
                        }
                    }

                    sender.setUsername(displayName);
                    sender.setImageUrl(rs.getString("senderImageUrl"));
                    msg.setSender(sender);
                    messages.add(msg);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return messages;
    }

    public boolean saveMessage(Message message) {
        String sql = "INSERT INTO tblMessage (content, createdAt, tblConversationId, tblPlayerId) " +
                "VALUES (?, ?, ?, ?)";
        System.out.println("   Đang lưu message:");
        System.out.println("   Content: " + message.getContent());
        System.out.println("   ConversationId: " + message.getConversation().getId());
        System.out.println("   SenderId: " + message.getSender().getId());

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, message.getContent());
            Timestamp created = message.getCreatedAt() != null ? Timestamp.valueOf(message.getCreatedAt()) : new Timestamp(System.currentTimeMillis());
            ps.setTimestamp(2, created);
            ps.setInt(3, message.getConversation().getId());
            ps.setInt(4, message.getSender().getId());

            int rowsAffected = ps.executeUpdate();
            System.out.println("   Rows affected: " + rowsAffected);

            if (rowsAffected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        message.setId(keys.getInt(1));
                        System.out.println("   Message ID: " + message.getId());
                    }
                }
                if (message.getCreatedAt() == null) {
                    message.setCreatedAt(created.toLocalDateTime());
                }
                return true;
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
