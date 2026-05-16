package com.substring.chat.repositories;

import com.substring.chat.entities.Game;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface GameRepository extends MongoRepository<Game, String> {
    Game findByGameId(String gameId);
    List<Game> findByRoomIdAndStatus(String roomId, String status);
    List<Game> findByRoomId(String roomId);
}
