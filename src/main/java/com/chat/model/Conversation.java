package com.chat.model;

import java.time.LocalDateTime;

public class Conversation {
    private int id;
    private String title;
    private String imageUrl;
    private String type;
    private String lastMessage;
    private LocalDateTime lastMessageAt;
    private Player sender;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    public LocalDateTime getLastMessageAt() {
        return lastMessageAt;
    }

    public void setLastMessageAt(LocalDateTime lastMessageAt) {
        this.lastMessageAt = lastMessageAt;
    }

    public Player getSender() {
        return sender;
    }

    public void setSender(Player sender) {
        this.sender = sender;
    }

    // Expose as java.util.Date for JSTL fmt:formatDate
    public java.util.Date getLastMessageAtDate() {
        if (lastMessageAt == null) return null;
        return java.util.Date.from(lastMessageAt.atZone(java.time.ZoneId.systemDefault()).toInstant());
    }
}
