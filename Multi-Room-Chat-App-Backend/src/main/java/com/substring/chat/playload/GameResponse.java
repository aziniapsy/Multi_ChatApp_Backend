package com.substring.chat.playload;

import com.substring.chat.entities.Game;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class GameResponse {
    private Game game;
    private String message;
    private boolean success;
    private String action; // created, joined, moved, finished, error
}
