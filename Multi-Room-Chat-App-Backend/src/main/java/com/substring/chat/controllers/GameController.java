package com.substring.chat.controllers;

import com.substring.chat.entities.Game;
import com.substring.chat.entities.GameScore;
import com.substring.chat.playload.GameRequest;
import com.substring.chat.playload.GameResponse;
import com.substring.chat.service.GameService;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RestController
@RequestMapping("/api/game")
@CrossOrigin("http://localhost:5173")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    // WebSocket endpoints for real-time game updates
    @MessageMapping("/game/{roomId}")
    @SendTo("/topic/game/{roomId}")
    public GameResponse handleGameAction(
            @DestinationVariable String roomId,
            @RequestBody GameRequest request
    ) {
        System.out.println("=== Game Action Debug ===");
        System.out.println("Room ID: " + roomId);
        System.out.println("Action: '" + request.getAction() + "'");
        System.out.println("Game ID: " + request.getGameId());
        System.out.println("Player ID: " + request.getPlayerId());
        System.out.println("Position: " + request.getPosition());
        
        if (request.getAction() == null) {
            return new GameResponse(null, "Action is null", false, "error");
        }
        
        String action = request.getAction().trim().toLowerCase();
        System.out.println("Normalized action: '" + action + "'");
        
        switch (action) {
            case "create":
                return gameService.createGame(request.getRoomId(), request.getPlayerId());
            
            case "join":
                return gameService.joinGame(request.getGameId(), request.getPlayerId());
            
            case "move":
                return gameService.makeMove(request.getGameId(), request.getPlayerId(), request.getPosition());
            
            case "quit":
                return gameService.quitGame(request.getGameId(), request.getPlayerId());
            
            case "rematch":
                System.out.println("Processing rematch for game: " + request.getGameId());
                return gameService.rematch(request.getGameId(), request.getPlayerId());
            
            default:
                System.out.println("Invalid action received: '" + request.getAction() + "'");
                return new GameResponse(null, "Invalid action: " + request.getAction(), false, "error");
        }
    }

    // REST endpoints for initial data loading
    @GetMapping("/waiting/{roomId}")
    public ResponseEntity<List<Game>> getWaitingGames(@PathVariable String roomId) {
        return ResponseEntity.ok(gameService.getWaitingGames(roomId));
    }

    @GetMapping("/active/{roomId}")
    public ResponseEntity<List<Game>> getActiveGames(@PathVariable String roomId) {
        return ResponseEntity.ok(gameService.getActiveGames(roomId));
    }

    @GetMapping("/{gameId}")
    public ResponseEntity<Game> getGame(@PathVariable String gameId) {
        Game game = gameService.getGame(gameId);
        if (game != null) {
            return ResponseEntity.ok(game);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/score/{roomId}/{player1}/{player2}")
    public ResponseEntity<GameScore> getScore(
            @PathVariable String roomId,
            @PathVariable String player1,
            @PathVariable String player2
    ) {
        GameScore score = gameService.getScore(roomId, player1, player2);
        if (score != null) {
            return ResponseEntity.ok(score);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/scores/{roomId}")
    public ResponseEntity<List<GameScore>> getRoomScores(@PathVariable String roomId) {
        return ResponseEntity.ok(gameService.getRoomScores(roomId));
    }
}
