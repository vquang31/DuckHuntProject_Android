package com.example.duckhuntproject.models;

import java.util.Date;

public class HistoryPlay {
    private String username;
    private int score;
    private String mode;
    private int round;
    private Date createdAt; // dùng khi nhận response (server tạo createdAt)

    public HistoryPlay() {}

    public HistoryPlay(String username, int score, String mode, int round) {
        this.username = username;
        this.score = score;
        this.mode = mode;
        this.round = round;
    }

    // getters & setters
    public String getUsername() { return username; }
    public int getScore() { return score; }
    public String getMode() { return mode; }
    public int getRound() { return round; }
    public Date getCreatedAt() { return createdAt; }

    public void setUsername(String username) { this.username = username; }
    public void setScore(int score) { this.score = score; }
    public void setMode(String mode) { this.mode = mode; }
    public void setRound(int round) { this.round = round; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}
