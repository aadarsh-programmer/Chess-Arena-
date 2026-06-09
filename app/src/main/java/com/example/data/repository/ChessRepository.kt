package com.example.data.repository

import com.example.data.database.ChessDao
import com.example.data.model.ChessGameEntity
import com.example.data.model.SolvedPuzzleEntity
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow

class ChessRepository(private val chessDao: ChessDao) {

    fun getUserProfile(email: String): Flow<UserProfile?> {
        return chessDao.getUserProfileByEmail(email)
    }

    suspend fun getUserProfileDirect(email: String): UserProfile? {
        return chessDao.getUserProfileDirect(email)
    }

    suspend fun saveUserProfile(profile: UserProfile) {
        chessDao.insertUserProfile(profile)
    }

    suspend fun updateUserProfile(profile: UserProfile) {
        chessDao.updateUserProfile(profile)
    }

    val allGames: Flow<List<ChessGameEntity>> = chessDao.getAllGamesFlow()

    suspend fun saveGame(game: ChessGameEntity): Long {
        return chessDao.insertGame(game)
    }

    suspend fun deleteGame(id: Long) {
        chessDao.deleteGame(id)
    }

    suspend fun clearHistory() {
        chessDao.clearGameHistory()
    }

    val solvedPuzzles: Flow<List<SolvedPuzzleEntity>> = chessDao.getAllSolvedPuzzlesFlow()

    suspend fun isPuzzleSolved(puzzleId: String): Boolean {
        return chessDao.isPuzzleSolved(puzzleId)
    }

    suspend fun solvePuzzle(puzzleId: String) {
        chessDao.insertSolvedPuzzle(SolvedPuzzleEntity(puzzleId))
    }
}
