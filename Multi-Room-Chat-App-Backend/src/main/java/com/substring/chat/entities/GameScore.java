package com.substring.chat.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.HashMap;
import java.util.Map;

@Document(collection = "game_scores")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GameScore {
    @Id
    private String id;
    private String roomId;
    private String player1;
    private String player2;
    private int player1Wins;
    private int player2Wins;
    private int draws;
    private int totalGames;

    public GameScore(String roomId, String player1, String player2) {
        this.roomId = roomId;
        this.player1 = player1;
        this.player2 = player2;
        this.player1Wins = 0;
        this.player2Wins = 0;
        this.draws = 0;
        this.totalGames = 0;
    }
}
