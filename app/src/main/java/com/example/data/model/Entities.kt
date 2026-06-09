package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val email: String,
    val name: String,
    val imageUrl: String?,
    val blitzRating: Int = 1200,
    val puzzlesRating: Int = 1000,
    val gamesWon: Int = 0,
    val gamesLost: Int = 0,
    val gamesDrawn: Int = 0,
    val rapidPoints: Int = 1200
)

@Entity(tableName = "chess_games")
data class ChessGameEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val playerColor: String, // "W" or "B"
    val opponentName: String, // "Computer (Easy)", "Pass & Play", etc.
    val opponentDifficulty: String?, // "Easy", "Medium", "Hard", null for pass-n-play
    val gameResult: String, // "Won", "Lost", "Drawn", "Active"
    val pgnMoves: String, // Semicolon-separated list: "e2e4;e7e5;g1f3;b8c6"
    val durationSeconds: Long,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "solved_puzzles")
data class SolvedPuzzleEntity(
    @PrimaryKey val puzzleId: String,
    val solvedAt: Long = System.currentTimeMillis()
)
