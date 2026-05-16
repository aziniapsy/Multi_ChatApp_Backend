package com.substring.chat.playload;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class GameRequest {
    private String gameId;
    private String roomId;
    private String playerId;
    private Integer position; // 0-8 for board position
    private String action; // create, join, move, quit, rematch
}
