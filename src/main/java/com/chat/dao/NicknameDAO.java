package com.chat.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class NicknameDAO extends DAO{
    public NicknameDAO() {}

    public boolean setNickname(int conversationId, int setByPlayerId,
                               int targetPlayerId, String nickname) {
        String sql = "INSERT INTO tblNickname (conversationId, setByPlayerId, targetPlayerId, nickname) " +
                "VALUES (?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE nickname = ?";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, conversationId);
            stmt.setInt(2, setByPlayerId);
            stmt.setInt(3, targetPlayerId);
            stmt.setString(4, nickname);
            stmt.setString(5, nickname);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public String getNickname(int conversationId, int setByPlayerId, int targetPlayerId) {
        String sql = "SELECT nickname FROM tblNickname " +
                "WHERE conversationId = ? AND setByPlayerId = ? AND targetPlayerId = ?";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, conversationId);
            stmt.setInt(2, setByPlayerId);
            stmt.setInt(3, targetPlayerId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("nickname");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Map<Integer, String> getAllNicknamesInConversation(int conversationId, int setByPlayerId) {
        Map<Integer, String> nicknames = new HashMap<>();
        String sql = "SELECT targetPlayerId, nickname FROM tblNickname " +
                "WHERE conversationId = ? AND setByPlayerId = ?";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, conversationId);
            stmt.setInt(2, setByPlayerId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                nicknames.put(rs.getInt("targetPlayerId"), rs.getString("nickname"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return nicknames;
    }

    public boolean removeNickname(int conversationId, int setByPlayerId, int targetPlayerId) {
        String sql = "DELETE FROM tblNickname " +
                "WHERE conversationId = ? AND setByPlayerId = ? AND targetPlayerId = ?";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, conversationId);
            stmt.setInt(2, setByPlayerId);
            stmt.setInt(3, targetPlayerId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
