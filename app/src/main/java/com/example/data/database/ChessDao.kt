package com.example.data.database

import androidx.room.*
import com.example.data.model.ChessGameEntity
import com.example.data.model.SolvedPuzzleEntity
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface ChessDao {
    // User Profile Queries
    @Query("SELECT * FROM user_profiles WHERE email = :email LIMIT 1")
    fun getUserProfileByEmail(email: String): Flow<UserProfile?>

    @Query("SELECT * FROM user_profiles WHERE email = :email LIMIT 1")
    suspend fun getUserProfileDirect(email: String): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)

    @Update
    suspend fun updateUserProfile(profile: UserProfile)

    // Game History Queries
    @Query("SELECT * FROM chess_games ORDER BY timestamp DESC")
    fun getAllGamesFlow(): Flow<List<ChessGameEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGame(game: ChessGameEntity): Long

    @Query("DELETE FROM chess_games WHERE id = :gameId")
    suspend fun deleteGame(gameId: Long)

    @Query("DELETE FROM chess_games")
    suspend fun clearGameHistory()

    // Solved Puzzles Queries
    @Query("SELECT * FROM solved_puzzles")
    fun getAllSolvedPuzzlesFlow(): Flow<List<SolvedPuzzleEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM solved_puzzles WHERE puzzleId = :puzzleId)")
    suspend fun isPuzzleSolved(puzzleId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSolvedPuzzle(puzzle: SolvedPuzzleEntity)
}
