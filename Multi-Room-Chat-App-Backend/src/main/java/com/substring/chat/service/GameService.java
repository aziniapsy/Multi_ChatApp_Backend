package com.substring.chat.service;

import com.substring.chat.entities.Game;
import com.substring.chat.entities.GameScore;
import com.substring.chat.playload.GameResponse;
import com.substring.chat.repositories.GameRepository;
import com.substring.chat.repositories.GameScoreRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class GameService {

    private final GameRepository gameRepository;
    private final GameScoreRepository gameScoreRepository;

    public GameService(GameRepository gameRepository, GameScoreRepository gameScoreRepository) {
        this.gameRepository = gameRepository;
        this.gameScoreRepository = gameScoreRepository;
    }

    public GameResponse createGame(String roomId, String player1) {
        String gameId = UUID.randomUUID().toString().substring(0, 8);
        Game game = new Game(gameId, roomId, player1);
        gameRepository.save(game);
        
        return new GameResponse(game, "Game created! Waiting for opponent...", true, "created");
    }

    public GameResponse joinGame(String gameId, String player2) {
        Game game = gameRepository.findByGameId(gameId);
        
        if (game == null) {
            return new GameResponse(null, "Game not found", false, "error");
        }
        
        if (!game.getStatus().equals("waiting")) {
            return new GameResponse(null, "Game already started or finished", false, "error");
        }
        
        if (game.getPlayer1().equals(player2)) {
            return new GameResponse(null, "Cannot play against yourself", false, "error");
        }
        
        game.setPlayer2(player2);
        game.setStatus("playing");
        gameRepository.save(game);
        
        return new GameResponse(game, player2 + " joined the game!", true, "joined");
    }

    public GameResponse makeMove(String gameId, String playerId, int position) {
        Game game = gameRepository.findByGameId(gameId);
        
        if (game == null) {
            return new GameResponse(null, "Game not found", false, "error");
        }
        
        if (!game.getStatus().equals("playing")) {
            return new GameResponse(null, "Game is not active", false, "error");
        }
        
        if (!game.getCurrentTurn().equals(playerId)) {
            return new GameResponse(null, "Not your turn", false, "error");
        }
        
        if (position < 0 || position > 8) {
            return new GameResponse(null, "Invalid position", false, "error");
        }
        
        if (!game.getBoard()[position].isEmpty()) {
            return new GameResponse(null, "Position already taken", false, "error");
        }
        
        // Make the move
        String symbol = playerId.equals(game.getPlayer1()) ? "X" : "O";
        game.getBoard()[position] = symbol;
        
        // Check for winner
        String winner = checkWinner(game.getBoard());
        if (winner != null) {
            game.setWinner(winner);
            game.setStatus("finished");
            game.setFinishedAt(LocalDateTime.now());
            gameRepository.save(game);
            
            // Update scores
            updateScore(game);
            
            String message = winner.equals("draw") ? "Game ended in a draw!" : playerId + " wins!";
            return new GameResponse(game, message, true, "finished");
        }
        
        // Switch turn
        game.setCurrentTurn(playerId.equals(game.getPlayer1()) ? game.getPlayer2() : game.getPlayer1());
        gameRepository.save(game);
        
        return new GameResponse(game, "Move successful", true, "moved");
    }

    private String checkWinner(String[] board) {
        // Check rows, columns, and diagonals
        int[][] winPatterns = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8}, // rows
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8}, // columns
            {0, 4, 8}, {2, 4, 6}              // diagonals
        };
        
        for (int[] pattern : winPatterns) {
            String a = board[pattern[0]];
            String b = board[pattern[1]];
            String c = board[pattern[2]];
            
            if (!a.isEmpty() && a.equals(b) && b.equals(c)) {
                return a; // Return "X" or "O"
            }
        }
        
        // Check for draw
        boolean isFull = true;
        for (String cell : board) {
            if (cell.isEmpty()) {
                isFull = false;
                break;
            }
        }
        
        if (isFull) {
            return "draw";
        }
        
        return null; // Game continues
    }

    public List<Game> getActiveGames(String roomId) {
        return gameRepository.findByRoomIdAndStatus(roomId, "playing");
    }

    public List<Game> getWaitingGames(String roomId) {
        return gameRepository.findByRoomIdAndStatus(roomId, "waiting");
    }

    public Game getGame(String gameId) {
        return gameRepository.findByGameId(gameId);
    }

    public GameResponse quitGame(String gameId, String playerId) {
        Game game = gameRepository.findByGameId(gameId);
        
        if (game == null) {
            return new GameResponse(null, "Game not found", false, "error");
        }
        
        if (game.getStatus().equals("finished")) {
            return new GameResponse(null, "Game already finished", false, "error");
        }
        
        // Set the winner symbol (X or O) not the player name
        String winnerSymbol = playerId.equals(game.getPlayer1()) ? "O" : "X";
        game.setWinner(winnerSymbol);
        game.setStatus("finished");
        game.setFinishedAt(LocalDateTime.now());
        gameRepository.save(game);
        
        // Update scores for quit
        updateScore(game);
        
        String opponent = playerId.equals(game.getPlayer1()) ? game.getPlayer2() : game.getPlayer1();
        return new GameResponse(game, playerId + " quit the game. " + opponent + " wins!", true, "finished");
    }

    private void updateScore(Game game) {
        if (game.getPlayer2() == null) {
            return; // No score update if game never started
        }
        
        GameScore score = gameScoreRepository.findByRoomIdAndPlayer1AndPlayer2(
            game.getRoomId(), game.getPlayer1(), game.getPlayer2()
        );
        
        if (score == null) {
            score = gameScoreRepository.findByRoomIdAndPlayer1AndPlayer2(
                game.getRoomId(), game.getPlayer2(), game.getPlayer1()
            );
        }
        
        if (score == null) {
            score = new GameScore(game.getRoomId(), game.getPlayer1(), game.getPlayer2());
        }
        
        score.setTotalGames(score.getTotalGames() + 1);
        
        if ("draw".equals(game.getWinner())) {
            score.setDraws(score.getDraws() + 1);
        } else if ("X".equals(game.getWinner())) {
            // Player1 (X) won
            if (game.getPlayer1().equals(score.getPlayer1())) {
                score.setPlayer1Wins(score.getPlayer1Wins() + 1);
            } else {
                score.setPlayer2Wins(score.getPlayer2Wins() + 1);
            }
        } else if ("O".equals(game.getWinner())) {
            // Player2 (O) won
            if (game.getPlayer2().equals(score.getPlayer1())) {
                score.setPlayer1Wins(score.getPlayer1Wins() + 1);
            } else {
                score.setPlayer2Wins(score.getPlayer2Wins() + 1);
            }
        }
        
        gameScoreRepository.save(score);
    }

    public GameResponse rematch(String oldGameId, String requesterId) {
        Game oldGame = gameRepository.findByGameId(oldGameId);
        
        if (oldGame == null) {
            return new GameResponse(null, "Original game not found", false, "error");
        }
        
        if (!oldGame.getStatus().equals("finished")) {
            return new GameResponse(null, "Can only rematch finished games", false, "error");
        }
        
        if (oldGame.getPlayer2() == null) {
            return new GameResponse(null, "Cannot rematch - no opponent", false, "error");
        }
        
        // Create new game with same players
        String gameId = UUID.randomUUID().toString().substring(0, 8);
        Game newGame = new Game(gameId, oldGame.getRoomId(), oldGame.getPlayer1());
        newGame.setPlayer2(oldGame.getPlayer2());
        newGame.setStatus("playing");
        gameRepository.save(newGame);
        
        return new GameResponse(newGame, "Rematch started!", true, "rematch");
    }

    public GameScore getScore(String roomId, String player1, String player2) {
        GameScore score = gameScoreRepository.findByRoomIdAndPlayer1AndPlayer2(roomId, player1, player2);
        if (score == null) {
            score = gameScoreRepository.findByRoomIdAndPlayer1AndPlayer2(roomId, player2, player1);
        }
        return score;
    }

    public List<GameScore> getRoomScores(String roomId) {
        return gameScoreRepository.findByRoomId(roomId);
    }
}
