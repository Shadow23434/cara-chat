package com.chat.dao;

import com.chat.model.Conversation;
import com.chat.model.Player;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ConversationDAO extends DAO{
    public ConversationDAO() {}

    public List<Conversation> getConversations(int playerId) {
        List<Conversation> conversations = new ArrayList<>();

        String sql = "SELECT c.id, c.type, c.title, c.imageUrl, " +
                "       (SELECT m2.content FROM tblMessage m2 " +
                "        WHERE m2.tblConversationid = c.id " +
                "        ORDER BY m2.createdAt DESC LIMIT 1) AS lastMessage, " +
                "       (SELECT m2.createdAt FROM tblMessage m2 " +
                "        WHERE m2.tblConversationid = c.id " +
                "        ORDER BY m2.createdAt DESC LIMIT 1) AS lastMessageAt, " +
                "       (SELECT pl.username FROM tblMessage m2 " +
                "        JOIN tblPlayer pl ON m2.tblPlayerId = pl.id " +
                "        WHERE m2.tblConversationid = c.id " +
                "        ORDER BY m2.createdAt DESC LIMIT 1) AS senderName, " +
                "       (SELECT m2.tblPlayerId FROM tblMessage m2 " +
                "        WHERE m2.tblConversationid = c.id " +
                "        ORDER BY m2.createdAt DESC LIMIT 1) AS senderId, " +
                "       (SELECT pl.imageUrl FROM tblMessage m2 " +
                "        JOIN tblPlayer pl ON m2.tblPlayerId = pl.id " +
                "        WHERE m2.tblConversationid = c.id " +
                "        ORDER BY m2.createdAt DESC LIMIT 1) AS senderImageUrl, " +
                // other participant info for direct conversations (exclude current player)
                "       (SELECT pl.id FROM tblParticipant pa JOIN tblPlayer pl ON pa.tblPlayerid = pl.id " +
                "         WHERE pa.tblConversationid = c.id AND pa.tblPlayerid <> ? LIMIT 1) AS otherId, " +
                "       (SELECT pl.username FROM tblParticipant pa JOIN tblPlayer pl ON pa.tblPlayerid = pl.id " +
                "         WHERE pa.tblConversationid = c.id AND pa.tblPlayerid <> ? LIMIT 1) AS otherUsername, " +
                "       (SELECT pl.imageUrl FROM tblParticipant pa JOIN tblPlayer pl ON pa.tblPlayerid = pl.id " +
                "         WHERE pa.tblConversationid = c.id AND pa.tblPlayerid <> ? LIMIT 1) AS otherImageUrl " +
                "FROM tblConversation c " +
                "JOIN tblParticipant p ON c.id = p.tblConversationid " +
                "WHERE p.tblPlayerid = ? " +
                "ORDER BY lastMessageAt DESC";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            // Bind parameters for otherUsername, otherImageUrl and current player's membership
            ps.setInt(1, playerId);
            ps.setInt(2, playerId);
            ps.setInt(3, playerId);
            ps.setInt(4, playerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Conversation conv = new Conversation();
                    conv.setId(rs.getInt("id"));
                    conv.setType(rs.getString("type"));
                    conv.setTitle(rs.getString("title"));
                    conv.setImageUrl(rs.getString("imageUrl"));
                    conv.setLastMessage(rs.getString("lastMessage"));
                    conv.setLastMessageAt(rs.getTimestamp("lastMessageAt") != null ?
                            rs.getTimestamp("lastMessageAt").toLocalDateTime() : null);

                    // Build last-message sender if present
                    Number sidNum = (Number) rs.getObject("senderId");
                    String sname = rs.getString("senderName");
                    String sImg = rs.getString("senderImageUrl");
                    Player sender = new Player();
                    if (sidNum != null) {
                        sender.setId(sidNum.intValue());
                        sender.setUsername(sname);
                        sender.setImageUrl(sImg);
                    }

                    // For direct conversations, display the OTHER participant, not the last sender/current user
                    if ("direct".equals(conv.getType())) {
                        int otherId = rs.getInt("otherId");
                        String otherName = rs.getString("otherUsername");
                        String otherImg = rs.getString("otherImageUrl");

                        // Set nickname if available
                        Map<Integer, String> nicknames = null;
                        if (playerId > 0) {
                            NicknameDAO nicknameDAO = new NicknameDAO();
                            nicknames = nicknameDAO.getAllNicknamesInConversation(conv.getId(), playerId);
                        }
                        if (nicknames != null) {
                            String nick = nicknames.get(otherId);
                            if (nick != null && !nick.trim().isEmpty()) {
                                otherName = nick;
                            }
                        }

                        if (sidNum != null) {
                            if (sidNum.intValue() == otherId) {
                                sender.setUsername(otherName);
                            }
                            conv.setSender(sender);
                        }

                        if (otherName != null) conv.setTitle(otherName);
                        if (otherImg != null) conv.setImageUrl(otherImg);
                    }
                    conversations.add(conv);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return conversations;
    }

    public List<Conversation> searchConversationsByTitle(String keyword, int playerId) {
        List<Conversation> conversations = new ArrayList<>();
        String sql = "SELECT c.id, c.type, c.title, c.imageUrl, " +
                "       (SELECT m2.content FROM tblMessage m2 WHERE m2.tblConversationid = c.id ORDER BY m2.createdAt DESC LIMIT 1) AS lastMessage, " +
                "       (SELECT m2.createdAt FROM tblMessage m2 WHERE m2.tblConversationid = c.id ORDER BY m2.createdAt DESC LIMIT 1) AS lastMessageAt, " +
                "       (SELECT pl2.username FROM tblMessage m2 JOIN tblPlayer pl2 ON m2.tblPlayerId = pl2.id WHERE m2.tblConversationid = c.id ORDER BY m2.createdAt DESC LIMIT 1) AS senderName, " +
                "       (SELECT m2.tblPlayerId FROM tblMessage m2 WHERE m2.tblConversationid = c.id ORDER BY m2.createdAt DESC LIMIT 1) AS senderId, " +
                "       (SELECT pl2.imageUrl FROM tblMessage m2 JOIN tblPlayer pl2 ON m2.tblPlayerId = pl2.id WHERE m2.tblConversationid = c.id ORDER BY m2.createdAt DESC LIMIT 1) AS senderImageUrl, " +
                // other participant info for direct conversations
                "       (SELECT pl.id FROM tblParticipant pa JOIN tblPlayer pl ON pa.tblPlayerid = pl.id " +
                "         WHERE pa.tblConversationid = c.id AND pa.tblPlayerid <> ? LIMIT 1) AS otherId, " +
                "       (SELECT pl.username FROM tblParticipant pa JOIN tblPlayer pl ON pa.tblPlayerid = pl.id " +
                "         WHERE pa.tblConversationid = c.id AND pa.tblPlayerid <> ? LIMIT 1) AS otherUsername, " +
                "       (SELECT pl.imageUrl FROM tblParticipant pa JOIN tblPlayer pl ON pa.tblPlayerid = pl.id " +
                "         WHERE pa.tblConversationid = c.id AND pa.tblPlayerid <> ? LIMIT 1) AS otherImageUrl " +
                "FROM tblConversation c " +
                "JOIN tblParticipant p ON c.id = p.tblConversationid " +
                // match by conversation title OR direct participant username OR direct participant nickname set by current player
                "WHERE p.tblPlayerid = ? AND ( c.title LIKE ? OR (c.type = 'direct' AND EXISTS ( " +
                "    SELECT 1 FROM tblParticipant pa JOIN tblPlayer pl ON pa.tblPlayerid = pl.id " +
                "    WHERE pa.tblConversationid = c.id AND pa.tblPlayerid <> ? AND (pl.username LIKE ? OR EXISTS (" +
                "        SELECT 1 FROM tblNickname nk WHERE nk.conversationId = c.id AND nk.setByPlayerId = ? AND nk.targetPlayerId = pa.tblPlayerid AND nk.nickname LIKE ?" +
                "    )) ))) " +
                "ORDER BY lastMessageAt DESC";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            ps.setInt(1, playerId);
            ps.setInt(2, playerId);
            ps.setInt(3, playerId);
            ps.setInt(4, playerId);
            ps.setString(5, like);
            ps.setInt(6, playerId);
            ps.setString(7, like);
            ps.setInt(8, playerId);
            ps.setString(9, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Conversation conv = new Conversation();
                    conv.setId(rs.getInt("id"));
                    conv.setType(rs.getString("type"));
                    conv.setLastMessage(rs.getString("lastMessage"));
                    conv.setTitle(rs.getString("title"));
                    conv.setImageUrl(rs.getString("imageUrl"));
                    conv.setLastMessageAt(rs.getTimestamp("lastMessageAt") != null ? rs.getTimestamp("lastMessageAt").toLocalDateTime() : null);

                    Number sidNum = (Number) rs.getObject("senderId");
                    String sname = rs.getString("senderName");
                    String sImg = rs.getString("senderImageUrl");
                    Player sender = new Player();
                    if (sidNum != null) {
                        sender.setId(sidNum.intValue());
                        sender.setUsername(sname);
                        sender.setImageUrl(sImg);
                        conv.setSender(sender);
                    }

                    if ("direct".equals(conv.getType())) {
                        int otherId = rs.getInt("otherId");
                        String otherName = rs.getString("otherUsername");
                        String otherImg = rs.getString("otherImageUrl");

                        // Apply nickname if available
                        Map<Integer, String> nicknames = null;
                        if (playerId > 0) {
                            NicknameDAO nicknameDAO = new NicknameDAO();
                            nicknames = nicknameDAO.getAllNicknamesInConversation(conv.getId(), playerId);
                        }
                        if (nicknames != null) {
                            String nick = nicknames.get(otherId);
                            if (nick != null && !nick.trim().isEmpty()) {
                                otherName = nick;
                            }
                        }

                        if (otherName != null) conv.setTitle(otherName);
                        if (otherImg != null) conv.setImageUrl(otherImg);
                    }
                    conversations.add(conv);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return conversations;
    }
}
