package com.substring.chat.repositories;

import com.substring.chat.entities.GameScore;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface GameScoreRepository extends MongoRepository<GameScore, String> {
    GameScore findByRoomIdAndPlayer1AndPlayer2(String roomId, String player1, String player2);
    List<GameScore> findByRoomId(String roomId);
}
