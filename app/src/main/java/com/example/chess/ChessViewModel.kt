package com.example.chess

import android.app.Application
import android.os.Vibrator
import android.os.VibrationEffect
import android.os.Build
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.ChessDatabase
import com.example.data.model.ChessGameEntity
import com.example.data.model.UserProfile
import com.example.data.repository.ChessRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface GameMode {
    object Welcome : GameMode
    object Menu : GameMode
    data class VsComputer(val difficulty: String, val playerColor: ChessColor) : GameMode
    data class RapidFire(val difficulty: String, val playerColor: ChessColor) : GameMode
    data class PassAndPlay(val whitePlayerName: String = "White Player", val blackPlayerName: String = "Black Player") : GameMode
    object Puzzles : GameMode
    object Analysis : GameMode
}

data class LeaderboardEntry(
    val rank: Int,
    val name: String,
    val initials: String,
    val rating: Int,
    val email: String?,
    val record: String,
    val isCurrentUser: Boolean = false
)

class ChessViewModel(application: Application) : AndroidViewModel(application) {

    private val db = ChessDatabase.getInstance(application)
    private val repository = ChessRepository(db.chessDao)

    // Flow from Room for matches history
    val allGames: StateFlow<List<ChessGameEntity>> = repository.allGames
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Flow for current User Sign In status
    private val _currentUser = MutableStateFlow<UserProfile?>(null)
    val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    // UI state for the Chessboard
    private val _gameState = MutableStateFlow(ChessBoard())
    val gameState: StateFlow<ChessBoard> = _gameState.asStateFlow()

    // The selected square coordinates
    private val _selectedSquare = MutableStateFlow<Pair<Int, Int>?>(null)
    val selectedSquare: StateFlow<Pair<Int, Int>?> = _selectedSquare.asStateFlow()

    // Available visual legal moves for the selected piece
    val legalMovesForSelected: StateFlow<List<ChessMove>> = MutableStateFlow<List<ChessMove>>(emptyList())

    // Active mode
    private val _activeMode = MutableStateFlow<GameMode>(GameMode.Menu)
    val activeMode: StateFlow<GameMode> = _activeMode.asStateFlow()

    // Difficulty and Player Color states
    private val _engineDifficulty = MutableStateFlow("Level 6")
    val engineDifficulty: StateFlow<String> = _engineDifficulty.asStateFlow()

    private val _playerColor = MutableStateFlow(ChessColor.WHITE)
    val playerColor: StateFlow<ChessColor> = _playerColor.asStateFlow()

    // Selected visual theme
    private val _boardTheme = MutableStateFlow("Classic Wood")
    val boardTheme: StateFlow<String> = _boardTheme.asStateFlow()

    // Selected board type (border & style)
    private val _boardType = MutableStateFlow("Standard")
    val boardType: StateFlow<String> = _boardType.asStateFlow()

    // Interactive Chess Tutor support
    private val _tutorMessage = MutableStateFlow<String?>(null)
    val tutorMessage: StateFlow<String?> = _tutorMessage.asStateFlow()

    private val _tutorRecommendedMove = MutableStateFlow<ChessMove?>(null)
    val tutorRecommendedMove: StateFlow<ChessMove?> = _tutorRecommendedMove.asStateFlow()

    // Live dynamic leaderboard entries (derived from currentUser profile and seeded bots)
    private val _leaderboard = MutableStateFlow<List<LeaderboardEntry>>(emptyList())
    val leaderboard: StateFlow<List<LeaderboardEntry>> = _leaderboard.asStateFlow()

    // Rapid Fire countdown clocks
    val playerTimeLeft = MutableStateFlow(60)
    val opponentTimeLeft = MutableStateFlow(60)
    private var rapidFireTimerJob: kotlinx.coroutines.Job? = null

    // Game variables: history, status overlays
    val isCheckmate = MutableStateFlow(false)
    val isStalemate = MutableStateFlow(false)
    val checkedKingSquare = MutableStateFlow<Pair<Int, Int>?>(null)

    // Last Move indices for visual path tracing (fromRow, fromCol, toRow, toCol)
    val lastMoveTrack = MutableStateFlow<Triple<Pair<Int, Int>, Pair<Int, Int>, ChessColor>?>(null)

    // Active Chess Puzzle
    private val _activePuzzle = MutableStateFlow<ChessPuzzle?>(null)
    val activePuzzle: StateFlow<ChessPuzzle?> = _activePuzzle.asStateFlow()
    val activePuzzleStep = MutableStateFlow(0)
    val puzzleMessage = MutableStateFlow("Find the winning line!")
    val isPuzzleSolvedState = MutableStateFlow(false)

    // Sound effects / vibrations triggers
    private val vibrator = application.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator

    init {
        // Start by showing the Onboarding / Sign-in with Google screen
        loadGuestSession()
        updateLeaderboard(null)
    }

    fun setBoardType(type: String) {
        _boardType.value = type
    }

    fun askTutor() {
        viewModelScope.launch {
            _tutorRecommendedMove.value = null
            _tutorMessage.value = "Tutor is analyzing board..."
            delay(400)
            val board = _gameState.value
            val isWhite = board.activeColor == ChessColor.WHITE
            val activeColorStr = if (isWhite) "White" else "Black"
            
            // Query minimax AI engine for the best possible next move
            val bestMove = ChessEngine.findBestMove(board, "level 6")
            if (bestMove != null) {
                val piece = board.getPiece(bestMove.fromRow, bestMove.fromCol)
                val pieceName = piece?.type?.name?.lowercase() ?: "piece"
                val files = "abcdefgh"
                val ranks = "87654321"
                val fromSquare = "${files[bestMove.fromCol]}${ranks[bestMove.fromRow]}"
                val toSquare = "${files[bestMove.toCol]}${ranks[bestMove.toRow]}"
                
                val moveCount = board.moveHistory.size
                val strategyTips = when {
                    moveCount < 8 -> "💡 Opening Strategy:\nIn the early game, look to control the interior center (d4, d5, e4, e5 squares), develop knights/bishops early to prepare for castling, and secure king safety."
                    moveCount in 8..20 -> "💡 Middlegame Tactics:\nOpen visual lines of attack, seek pins/forks (such as attacking the queen or king), and coordinate rooks behind advanced pawn structures."
                    else -> "💡 Endgame Strategy:\nActivate your King! A king is a powerful attacking piece in endgames. Push passed pawns to target promotion."
                }
                
                _tutorRecommendedMove.value = bestMove
                _tutorMessage.value = "🧑‍🏫 Chess Tutor Guidance:\nTry moving the $activeColorStr $pieceName from $fromSquare to $toSquare.\n\n$strategyTips"
            } else {
                _tutorRecommendedMove.value = null
                _tutorMessage.value = "🧑‍🏫 Chess Tutor Guidance:\nNo moves predicted. The current position has resolved or is fully locked!"
            }
        }
    }

    fun dismissTutor() {
        _tutorMessage.value = null
        _tutorRecommendedMove.value = null
    }

    fun updateLeaderboard(user: UserProfile?) {
        val baseCompetitors = mutableListOf(
            LeaderboardEntry(1, "Magnus Bot 👑", "MB", 2880, "magnus@chessarena.io", "98-12-4"),
            LeaderboardEntry(2, "Hikaru Bot ⚡", "HB", 2820, "hikaru@chessarena.io", "92-15-8"),
            LeaderboardEntry(3, "GM Chessmaster", "GM", 2400, "chessmaster@gmail.com", "82-35-15"),
            LeaderboardEntry(4, "Bot Stockfish", "SF", 1600, "bot_sf@chessarena.io", "45-42-20"),
            LeaderboardEntry(5, "Novice Bot", "NV", 1000, "bot_nv@chessarena.io", "12-64-10")
        )
        if (user != null && user.email != "guest@chessarena.io") {
            val userEntry = LeaderboardEntry(
                rank = -1,
                name = "${user.name} (You)",
                initials = user.name.take(2).uppercase(),
                rating = user.blitzRating,
                email = user.email,
                record = "${user.gamesWon}-${user.gamesLost}-${user.gamesDrawn}",
                isCurrentUser = true
            )
            val filtered = baseCompetitors.filterNot { it.email == user.email }
            val combined = (filtered + userEntry).sortedByDescending { it.rating }
            _leaderboard.value = combined.mapIndexed { idx, entry ->
                entry.copy(rank = idx + 1)
            }
        } else {
            _leaderboard.value = baseCompetitors.sortedByDescending { it.rating }.mapIndexed { idx, entry ->
                entry.copy(rank = idx + 1)
            }
        }
    }

    fun startRapidFireTimer() {
        rapidFireTimerJob?.cancel()
        playerTimeLeft.value = 60
        opponentTimeLeft.value = 60
        rapidFireTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val currentMode = _activeMode.value
                val board = _gameState.value
                if (currentMode is GameMode.RapidFire && !isCheckmate.value && !isStalemate.value) {
                    val activeColorVal = board.activeColor
                    val userColor = currentMode.playerColor
                    if (activeColorVal == userColor) {
                        playerTimeLeft.value = maxOf(0, playerTimeLeft.value - 1)
                        if (playerTimeLeft.value <= 0) {
                            isCheckmate.value = true
                            saveGameResolutionTimeout(isPlayerTimeout = true, currentMode)
                            break
                        }
                    } else {
                        opponentTimeLeft.value = maxOf(0, opponentTimeLeft.value - 1)
                        if (opponentTimeLeft.value <= 0) {
                            isCheckmate.value = true
                            saveGameResolutionTimeout(isPlayerTimeout = false, currentMode)
                            break
                        }
                    }
                } else {
                    break
                }
            }
        }
    }

    fun cancelRapidFireTimer() {
        rapidFireTimerJob?.cancel()
        rapidFireTimerJob = null
    }

    private fun saveGameResolutionTimeout(isPlayerTimeout: Boolean, currentMode: GameMode.RapidFire) {
        val user = _currentUser.value ?: return
        val board = _gameState.value
        viewModelScope.launch {
            val resultStr = if (isPlayerTimeout) "Lost" else "Won"
            val newGame = ChessGameEntity(
                playerColor = if (currentMode.playerColor == ChessColor.WHITE) "W" else "B",
                opponentName = "Computer (${currentMode.difficulty}) [Rapid Fire]",
                opponentDifficulty = currentMode.difficulty,
                gameResult = resultStr,
                pgnMoves = board.moveHistory.joinToString(";") { it.toNotation() },
                durationSeconds = (60 - playerTimeLeft.value).toLong() + (60 - opponentTimeLeft.value).toLong()
            )
            repository.saveGame(newGame)
            val updatedProfile = if (resultStr == "Won") {
                user.copy(
                    gamesWon = user.gamesWon + 1,
                    rapidPoints = user.rapidPoints + 20
                )
            } else {
                user.copy(
                    gamesLost = user.gamesLost + 1,
                    rapidPoints = maxOf(600, user.rapidPoints - 12)
                )
            }
            repository.saveUserProfile(updatedProfile)
            _currentUser.value = updatedProfile
            updateLeaderboard(updatedProfile)
        }
    }

    private fun loadGuestSession() {
        viewModelScope.launch {
            val guestProfile = repository.getUserProfileDirect("guest@chessarena.io")
            if (guestProfile == null) {
                val newGuest = UserProfile(
                    email = "guest@chessarena.io",
                    name = "Guest Challenger",
                    imageUrl = null,
                    blitzRating = 1200,
                    puzzlesRating = 1000,
                    rapidPoints = 1200
                )
                repository.saveUserProfile(newGuest)
                _currentUser.value = newGuest
                updateLeaderboard(newGuest)
            } else {
                _currentUser.value = guestProfile
                updateLeaderboard(guestProfile)
            }
        }
    }

    fun signInWithGoogle(email: String, name: String, avatarUrl: String?) {
        viewModelScope.launch {
            val existing = repository.getUserProfileDirect(email)
            if (existing == null) {
                val profile = UserProfile(
                    email = email,
                    name = name,
                    imageUrl = avatarUrl,
                    blitzRating = 1200,
                    puzzlesRating = 1000,
                    rapidPoints = 1200
                )
                repository.saveUserProfile(profile)
                _currentUser.value = profile
                updateLeaderboard(profile)
            } else {
                _currentUser.value = existing
                updateLeaderboard(existing)
            }
            _activeMode.value = GameMode.Menu
        }
    }

    fun signOut() {
        cancelRapidFireTimer()
        _currentUser.value = null
        _activeMode.value = GameMode.Welcome
        loadGuestSession()
    }

    fun startNewGame(mode: GameMode) {
        cancelRapidFireTimer()
        _selectedSquare.value = null
        (legalMovesForSelected as MutableStateFlow).value = emptyList()
        isCheckmate.value = false
        isStalemate.value = false
        checkedKingSquare.value = null
        lastMoveTrack.value = null
        _activePuzzle.value = null
        _tutorMessage.value = null
        _tutorRecommendedMove.value = null

        val newBoard = ChessBoard()
        _gameState.value = newBoard
        _activeMode.value = mode

        if (mode is GameMode.VsComputer) {
            _engineDifficulty.value = mode.difficulty
            _playerColor.value = mode.playerColor
            // If computerized and player is black, let engine make first move instantly!
            if (mode.playerColor == ChessColor.BLACK) {
                triggerBotMove()
            }
        } else if (mode is GameMode.RapidFire) {
            _engineDifficulty.value = mode.difficulty
            _playerColor.value = mode.playerColor
            startRapidFireTimer()
            if (mode.playerColor == ChessColor.BLACK) {
                triggerBotMove()
            }
        }
    }

    fun setBoardTheme(themeName: String) {
        _boardTheme.value = themeName
    }

    fun selectSquare(row: Int, col: Int) {
        if (isCheckmate.value || isStalemate.value) return

        val board = _gameState.value
        val selected = _selectedSquare.value
        val activeCol = board.activeColor

        // Stop if not computer mode and activeColor != playerColor
        val mode = _activeMode.value
        if ((mode is GameMode.VsComputer || mode is GameMode.RapidFire) && activeCol != _playerColor.value) {
            return // Not player's turn (waiting for computerized bot)
        }

        if (selected == null) {
            // First tap: Select piece
            val piece = board.getPiece(row, col)
            if (piece != null && piece.color == activeCol) {
                _selectedSquare.value = Pair(row, col)
                // Filter legal moves originating from safety checks
                val allLegals = board.getLegalMoves()
                (legalMovesForSelected as MutableStateFlow).value = allLegals.filter {
                    it.fromRow == row && it.fromCol == col
                }
                triggerVibration(20)
            }
        } else {
            // Second tap: Target coordinates
            val fromRow = selected.first
            val fromCol = selected.second

            val matchedMove = legalMovesForSelected.value.find {
                it.toRow == row && it.toCol == col
            }

            if (matchedMove != null) {
                executePlayerMove(matchedMove)
            } else {
                // Clicked other square: select other piece if it's yours
                val piece = board.getPiece(row, col)
                if (piece != null && piece.color == activeCol) {
                    _selectedSquare.value = Pair(row, col)
                    val allLegals = board.getLegalMoves()
                    (legalMovesForSelected as MutableStateFlow).value = allLegals.filter {
                        it.fromRow == row && it.fromCol == col
                    }
                    triggerVibration(20)
                } else {
                    _selectedSquare.value = null
                    (legalMovesForSelected as MutableStateFlow).value = emptyList()
                }
            }
        }
    }

    private fun executePlayerMove(move: ChessMove) {
        val board = _gameState.value
        val pieceType = board.getPiece(move.fromRow, move.fromCol)?.type ?: PieceType.PAWN
        board.makeMove(move)

        // Reset variables
        _selectedSquare.value = null
        (legalMovesForSelected as MutableStateFlow).value = emptyList()
        lastMoveTrack.value = Triple(Pair(move.fromRow, move.fromCol), Pair(move.toRow, move.toCol), board.activeColor.opponent())
        _tutorMessage.value = null
        _tutorRecommendedMove.value = null

        postMoveChecks()

        // Handle bot responses if Computerized is active
        if ((_activeMode.value is GameMode.VsComputer || _activeMode.value is GameMode.RapidFire) && !isCheckmate.value && !isStalemate.value) {
            triggerBotMove()
        }
    }

    private fun triggerBotMove() {
        viewModelScope.launch {
            delay(500) // slight organic-feeling delay
            val board = _gameState.value
            val bestMove = ChessEngine.findBestMove(board, _engineDifficulty.value)
            if (bestMove != null) {
                board.makeMove(bestMove)
                lastMoveTrack.value = Triple(Pair(bestMove.fromRow, bestMove.fromCol), Pair(bestMove.toRow, bestMove.toCol), board.activeColor.opponent())
                postMoveChecks()
                _gameState.value = board // trigger compose state redraw
            }
        }
    }

    private fun postMoveChecks() {
        val board = _gameState.value

        // Check if King is checked
        if (board.isKingInCheck(board.activeColor)) {
            // Find King
            for (r in 0..7) {
                for (c in 0..7) {
                    val p = board.getPiece(r, c)
                    if (p != null && p.type == PieceType.KING && p.color == board.activeColor) {
                        checkedKingSquare.value = Pair(r, c)
                        break
                    }
                }
            }
            triggerVibration(120)
        } else {
            checkedKingSquare.value = null
            triggerVibration(40)
        }

        // Check limits
        if (board.isCheckmate()) {
            isCheckmate.value = true
            checkedKingSquare.value = null
            saveGameResolution(true)
        } else if (board.isStalemate()) {
            isStalemate.value = true
            checkedKingSquare.value = null
            saveGameResolution(false)
        }
    }

    private fun saveGameResolution(isMate: Boolean) {
        val user = _currentUser.value ?: return
        val currentMode = _activeMode.value
        val board = _gameState.value

        viewModelScope.launch {
            if (currentMode is GameMode.VsComputer) {
                val playerColorVal = currentMode.playerColor
                // Winner is the side which is NOT activeColor when checkmate occurs
                val activeWinner = if (isMate) {
                    if (board.activeColor == playerColorVal) "Computer" else "Player"
                } else "None" // Stalemate is a draw

                val resultStr = when (activeWinner) {
                    "Player" -> "Won"
                    "Computer" -> "Lost"
                    else -> "Drawn"
                }

                // Append matching historical record
                val newGame = ChessGameEntity(
                    playerColor = if (playerColorVal == ChessColor.WHITE) "W" else "B",
                    opponentName = "Computer (${currentMode.difficulty})",
                    opponentDifficulty = currentMode.difficulty,
                    gameResult = resultStr,
                    pgnMoves = board.moveHistory.joinToString(";") { it.toNotation() },
                    durationSeconds = 120 // mock value for duration
                )
                repository.saveGame(newGame)

                // Update ratings and win stats
                val updatedProfile = when (resultStr) {
                    "Won" -> user.copy(
                        gamesWon = user.gamesWon + 1,
                        blitzRating = user.blitzRating + 15
                    )
                    "Lost" -> user.copy(
                        gamesLost = user.gamesLost + 1,
                        blitzRating = maxOf(600, user.blitzRating - 12)
                    )
                    else -> user.copy(
                        gamesDrawn = user.gamesDrawn + 1
                    )
                }
                repository.saveUserProfile(updatedProfile)
                _currentUser.value = updatedProfile
                updateLeaderboard(updatedProfile)
            } else if (currentMode is GameMode.RapidFire) {
                cancelRapidFireTimer()
                val playerColorVal = currentMode.playerColor
                val activeWinner = if (isMate) {
                    if (board.activeColor == playerColorVal) "Computer" else "Player"
                } else "None"

                val resultStr = when (activeWinner) {
                    "Player" -> "Won"
                    "Computer" -> "Lost"
                    else -> "Drawn"
                }

                val newGame = ChessGameEntity(
                    playerColor = if (playerColorVal == ChessColor.WHITE) "W" else "B",
                    opponentName = "Computer (${currentMode.difficulty}) [Rapid Fire]",
                    opponentDifficulty = currentMode.difficulty,
                    gameResult = resultStr,
                    pgnMoves = board.moveHistory.joinToString(";") { it.toNotation() },
                    durationSeconds = (60 - playerTimeLeft.value).toLong() + (60 - opponentTimeLeft.value).toLong()
                )
                repository.saveGame(newGame)

                val updatedProfile = when (resultStr) {
                    "Won" -> user.copy(
                        gamesWon = user.gamesWon + 1,
                        rapidPoints = user.rapidPoints + 20
                    )
                    "Lost" -> user.copy(
                        gamesLost = user.gamesLost + 1,
                        rapidPoints = maxOf(600, user.rapidPoints - 12)
                    )
                    else -> user.copy(
                        gamesDrawn = user.gamesDrawn + 1
                    )
                }
                repository.saveUserProfile(updatedProfile)
                _currentUser.value = updatedProfile
                updateLeaderboard(updatedProfile)
            } else if (currentMode is GameMode.PassAndPlay) {
                val newGame = ChessGameEntity(
                    playerColor = "W",
                    opponentName = "Local Challenger",
                    opponentDifficulty = null,
                    gameResult = if (isMate) "Finished" else "Drawn",
                    pgnMoves = board.moveHistory.joinToString(";") { it.toNotation() },
                    durationSeconds = 180
                )
                repository.saveGame(newGame)
            }
        }
    }

    // Puzzles implementation
    fun selectPuzzle(puzzle: ChessPuzzle) {
        _activePuzzle.value = puzzle
        activePuzzleStep.value = 0
        puzzleMessage.value = "Find the winning continuation!"
        isPuzzleSolvedState.value = false
        _selectedSquare.value = null
        (legalMovesForSelected as MutableStateFlow).value = emptyList()
        lastMoveTrack.value = null

        val pBoard = ChessBoard()
        pBoard.setFen(puzzle.fen)
        _gameState.value = pBoard
        _activeMode.value = GameMode.Puzzles
    }

    fun selectPuzzleSquare(row: Int, col: Int) {
        val puzzle = _activePuzzle.value ?: return
        if (isPuzzleSolvedState.value) return

        val board = _gameState.value
        val selected = _selectedSquare.value

        if (selected == null) {
            val piece = board.getPiece(row, col)
            if (piece != null && piece.color == board.activeColor) {
                _selectedSquare.value = Pair(row, col)
                val allLegals = board.getLegalMoves()
                (legalMovesForSelected as MutableStateFlow).value = allLegals.filter {
                    it.fromRow == row && it.fromCol == col
                }
                triggerVibration(20)
            }
        } else {
            val fromRow = selected.first
            val fromCol = selected.second

            val matchedMove = legalMovesForSelected.value.find {
                it.toRow == row && it.toCol == col
            }

            if (matchedMove != null) {
                attemptPuzzleMove(matchedMove)
            } else {
                val piece = board.getPiece(row, col)
                if (piece != null && piece.color == board.activeColor) {
                    _selectedSquare.value = Pair(row, col)
                    val allLegals = board.getLegalMoves()
                    (legalMovesForSelected as MutableStateFlow).value = allLegals.filter {
                        it.fromRow == row && it.fromCol == col
                    }
                    triggerVibration(20)
                } else {
                    _selectedSquare.value = null
                    (legalMovesForSelected as MutableStateFlow).value = emptyList()
                }
            }
        }
    }

    private fun attemptPuzzleMove(move: ChessMove) {
        val puzzle = _activePuzzle.value ?: return
        val board = _gameState.value
        val step = activePuzzleStep.value

        val targetSolution = puzzle.sequence[step]

        // Compare piece indices and targets to verify correctness
        if (move.fromRow == targetSolution.fromRow && move.fromCol == targetSolution.fromCol &&
            move.toRow == targetSolution.toRow && move.toCol == targetSolution.toCol) {

            // Perfect! Play player's solving move
            board.makeMove(move)
            lastMoveTrack.value = Triple(Pair(move.fromRow, move.fromCol), Pair(move.toRow, move.toCol), board.activeColor.opponent())

            _selectedSquare.value = null
            (legalMovesForSelected as MutableStateFlow).value = emptyList()
            triggerVibration(60)

            val nextStep = step + 1
            if (nextStep >= puzzle.sequence.size) {
                // Completed!
                isPuzzleSolvedState.value = true
                puzzleMessage.value = "Magnificent! Puzzle Solved!"
                triggerVibration(200)
                markPuzzleCompletedInDb(puzzle)
            } else {
                // If there are more moves in succession, auto play opponent response
                viewModelScope.launch {
                    puzzleMessage.value = "Great move! Opponent's turn..."
                    delay(500)
                    val opponentMove = puzzle.sequence[nextStep]
                    board.makeMove(opponentMove)
                    lastMoveTrack.value = Triple(Pair(opponentMove.fromRow, opponentMove.fromCol), Pair(opponentMove.toRow, opponentMove.toCol), board.activeColor.opponent())
                    activePuzzleStep.value = nextStep + 1
                    puzzleMessage.value = "Now find the following sequence..."
                    triggerVibration(80)
                    _gameState.value = board // trigger redraw
                }
            }
        } else {
            // Incorrect
            puzzleMessage.value = "That is not selected! Try something else."
            triggerVibration(100)
            _selectedSquare.value = null
            (legalMovesForSelected as MutableStateFlow).value = emptyList()
        }
    }

    private fun markPuzzleCompletedInDb(puzzle: ChessPuzzle) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            if (!repository.isPuzzleSolved(puzzle.id)) {
                repository.solvePuzzle(puzzle.id)
                // Award puzzles progress rating increase
                val updatedProfile = user.copy(
                    puzzlesRating = user.puzzlesRating + 20
                )
                repository.saveUserProfile(updatedProfile)
                _currentUser.value = updatedProfile
            }
        }
    }

    fun restartPuzzle() {
        val puzzle = _activePuzzle.value ?: return
        selectPuzzle(puzzle)
    }

    fun undoMove() {
        val board = _gameState.value
        val history = board.moveHistory
        if (history.size >= 2 && _activeMode.value is GameMode.VsComputer) {
            // Undo player move and bot move
            history.removeAt(history.size - 1)
            history.removeAt(history.size - 1)
            rebuildBoardFromHistory(history)
        } else if (history.isNotEmpty() && _activeMode.value is GameMode.PassAndPlay) {
            history.removeAt(history.size - 1)
            rebuildBoardFromHistory(history)
        }
    }

    private fun rebuildBoardFromHistory(history: List<ChessMove>) {
        val targetHistory = history.toList()
        _selectedSquare.value = null
        (legalMovesForSelected as MutableStateFlow).value = emptyList()
        isCheckmate.value = false
        isStalemate.value = false
        checkedKingSquare.value = null

        val pBoard = ChessBoard()
        val puzzle = _activePuzzle.value
        if (puzzle != null) {
            pBoard.setFen(puzzle.fen)
        }

        // Reply all saved moves
        for (mv in targetHistory) {
            pBoard.makeMove(mv)
        }
        _gameState.value = pBoard
        if (targetHistory.isNotEmpty()) {
            val last = targetHistory.last()
            lastMoveTrack.value = Triple(Pair(last.fromRow, last.fromCol), Pair(last.toRow, last.toCol), pBoard.activeColor.opponent())
        } else {
            lastMoveTrack.value = null
        }
    }

    fun resignGame() {
        cancelRapidFireTimer()
        val board = _gameState.value
        isCheckmate.value = true
        saveGameResolution(true)
    }

    fun returnToMainMenu() {
        cancelRapidFireTimer()
        _activeMode.value = GameMode.Menu
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    private fun triggerVibration(duration: Long) {
        try {
            if (vibrator != null && vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(duration)
                }
            }
        } catch (e: Exception) {
            // Logs or ignores the vibration error gracefully if permission was not fully granted or is restricted on the device
            android.util.Log.e("ChessViewModel", "Failed to trigger vibration: ${e.message}")
        }
    }
}
