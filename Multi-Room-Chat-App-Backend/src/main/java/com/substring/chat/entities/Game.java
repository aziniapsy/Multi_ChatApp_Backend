package com.substring.chat.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "games")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Game {
    @Id
    private String id;
    private String gameId;
    private String roomId;
    private String player1; // X
    private String player2; // O
    private String[] board; // 9 cells: 0-8
    private String currentTurn; // player1 or player2
    private String winner; // player1, player2, draw, or null
    private String status; // waiting, playing, finished
    private LocalDateTime createdAt;
    private LocalDateTime finishedAt;

    public Game(String gameId, String roomId, String player1) {
        this.gameId = gameId;
        this.roomId = roomId;
        this.player1 = player1;
        this.board = new String[]{"", "", "", "", "", "", "", "", ""};
        this.currentTurn = player1;
        this.status = "waiting";
        this.createdAt = LocalDateTime.now();
    }
}
