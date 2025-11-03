package com.chat.dao;

import com.chat.model.Player;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class PlayerDAO extends DAO {
    public PlayerDAO() {}

    public Player findByUsername(String username) {
        if (username == null) return null;
        String sql = "SELECT id, username, password, imageUrl, gender FROM tblPlayer WHERE username = ? LIMIT 1";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Player p = new Player();
                    p.setId(rs.getInt("id"));
                    p.setUsername(rs.getString("username"));
                    p.setPassword(rs.getString("password"));
                    p.setImageUrl(rs.getString("imageUrl"));
                    p.setGender(rs.getString("gender"));
                    return p;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}

