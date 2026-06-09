package com.example.chess

import kotlin.random.Random

object ChessEngine {

    // Simple Positional Tables for White (flip row for Black)
    private val KNIGHT_TABLE = arrayOf(
        intArrayOf(-50, -40, -30, -30, -30, -30, -40, -50),
        intArrayOf(-40, -20,   0,   5,   5,   0, -20, -40),
        intArrayOf(-30,   5,  10,  15,  15,  10,   5, -30),
        intArrayOf(-30,   0,  15,  20,  20,  15,   0, -30),
        intArrayOf(-30,   5,  15,  20,  20,  15,   5, -30),
        intArrayOf(-30,   0,  10,  15,  15,  10,   0, -30),
        intArrayOf(-40, -20,   0,   0,   0,   0, -20, -40),
        intArrayOf(-50, -40, -30, -30, -30, -30, -40, -50)
    )

    private val PAWN_TABLE = arrayOf(
        intArrayOf(  0,   0,   0,   0,   0,   0,   0,   0),
        intArrayOf( 50,  50,  50,  50,  50,  50,  50,  50),
        intArrayOf( 10,  10,  20,  30,  30,  20,  10,  10),
        intArrayOf(  5,   5,  10,  25,  25,  10,   5,   5),
        intArrayOf(  0,   0,   0,  20,  20,   0,   0,   0),
        intArrayOf(  5,  -5, -10,   0,   0, -10,  -5,   5),
        intArrayOf(  5,  10,  10, -20, -20,  10,  10,   5),
        intArrayOf(  0,   0,   0,   0,   0,   0,   0,   0)
    )

    private val BISHOP_TABLE = arrayOf(
        intArrayOf(-20, -10, -10, -10, -10, -10, -10, -20),
        intArrayOf(-10,   5,   0,   0,   0,   0,   5, -10),
        intArrayOf(-10,  10,  10,  10,  10,  10,  10, -10),
        intArrayOf(-10,   0,  10,  10,  10,  10,   0, -10),
        intArrayOf(-10,   5,   5,  10,  10,   5,   5, -10),
        intArrayOf(-10,   0,   0,  10,  10,   0,   0, -10),
        intArrayOf(-10,   0,   0,   0,   0,   0,   0, -10),
        intArrayOf(-20, -10, -10, -10, -10, -10, -10, -20)
    )

    fun findBestMove(board: ChessBoard, difficulty: String): ChessMove? {
        val legalMoves = board.getLegalMoves()
        if (legalMoves.isEmpty()) return null

        val cleanDiff = difficulty.lowercase().trim()
        val levelNum = cleanDiff.replace("level", "").trim().toIntOrNull()

        if (levelNum != null) {
            val (depth, randomChance) = when {
                levelNum <= 1 -> Pair(1, 0.80f)
                levelNum == 2 -> Pair(1, 0.60f)
                levelNum == 3 -> Pair(1, 0.45f)
                levelNum == 4 -> Pair(1, 0.30f)
                levelNum == 5 -> Pair(1, 0.15f)
                levelNum == 6 -> Pair(2, 0.40f)
                levelNum == 7 -> Pair(2, 0.25f)
                levelNum == 8 -> Pair(2, 0.10f)
                levelNum == 9 -> Pair(2, 0.00f)
                levelNum == 10 -> Pair(3, 0.15f)
                levelNum == 11 -> Pair(3, 0.00f)
                levelNum >= 12 -> Pair(4, 0.00f)
                else -> Pair(2, 0.10f)
            }
            if (Random.nextFloat() < randomChance) {
                return legalMoves.random()
            }
            return minimaxDecision(board, depth = depth)
        }

        when (cleanDiff) {
            "easy" -> {
                if (Random.nextFloat() < 0.45f) {
                    return legalMoves.random()
                }
                return minimaxDecision(board, depth = 1)
            }
            "medium" -> {
                return minimaxDecision(board, depth = 2)
            }
            "hard" -> {
                return minimaxDecision(board, depth = 3)
            }
            "extreme" -> {
                return minimaxDecision(board, depth = 4)
            }
            else -> return legalMoves.random()
        }
    }

    private fun minimaxDecision(board: ChessBoard, depth: Int): ChessMove? {
        val legalMoves = board.getLegalMoves()
        if (legalMoves.isEmpty()) return null

        val myColor = board.activeColor
        var bestMove: ChessMove? = null
        var bestScore = if (myColor == ChessColor.WHITE) Int.MIN_VALUE else Int.MAX_VALUE

        // Shuffle moves to make the bot play variably on equal positions
        val shuffledMoves = legalMoves.shuffled()

        for (move in shuffledMoves) {
            val stepBoard = board.clone()
            stepBoard.makeMove(move)

            val score = minimax(stepBoard, depth - 1, Int.MIN_VALUE, Int.MAX_VALUE, myColor == ChessColor.BLACK)

            if (myColor == ChessColor.WHITE) {
                if (score > bestScore) {
                    bestScore = score
                    bestMove = move
                }
            } else {
                if (score < bestScore) {
                    bestScore = score
                    bestMove = move
                }
            }
        }
        return bestMove
    }

    private fun minimax(
        board: ChessBoard,
        depth: Int,
        alpha: Int,
        beta: Int,
        isMaximizing: Boolean
    ): Int {
        if (depth == 0 || board.isCheckmate() || board.isStalemate()) {
            return evaluateBoard(board)
        }

        var currentAlpha = alpha
        var currentBeta = beta

        if (isMaximizing) {
            var maxEval = Int.MIN_VALUE
            val moves = board.getLegalMoves()
            for (move in moves) {
                val nextBoard = board.clone()
                nextBoard.makeMove(move)
                val evaluation = minimax(nextBoard, depth - 1, currentAlpha, currentBeta, false)
                maxEval = maxOf(maxEval, evaluation)
                currentAlpha = maxOf(currentAlpha, evaluation)
                if (currentBeta <= currentAlpha) break
            }
            return maxEval
        } else {
            var minEval = Int.MAX_VALUE
            val moves = board.getLegalMoves()
            for (move in moves) {
                val nextBoard = board.clone()
                nextBoard.makeMove(move)
                val evaluation = minimax(nextBoard, depth - 1, currentAlpha, currentBeta, true)
                minEval = minOf(minEval, evaluation)
                currentBeta = minOf(currentBeta, evaluation)
                if (currentBeta <= currentAlpha) break
            }
            return minEval
        }
    }

    fun evaluateBoard(board: ChessBoard): Int {
        if (board.isCheckmate()) {
            // Checkmate: active side loses!
            return if (board.activeColor == ChessColor.WHITE) -100000 else 100000
        }
        if (board.isStalemate()) {
            return 0
        }

        var totalEvaluation = 0
        for (r in 0..7) {
            for (c in 0..7) {
                val piece = board.getPiece(r, c) ?: continue
                var valScore = piece.type.baseValue

                // Apply positional advantages
                valScore += getPositionalBonus(piece, r, c)

                if (piece.color == ChessColor.WHITE) {
                    totalEvaluation += valScore
                } else {
                    totalEvaluation -= valScore
                }
            }
        }
        return totalEvaluation
    }

    fun evaluateMove(boardBefore: ChessBoard, movePlayed: ChessMove): MoveEvaluation {
        val playerColor = boardBefore.activeColor
        val legalMoves = boardBefore.getLegalMoves()

        var bestMovePossible: ChessMove? = null
        var bestEval = if (playerColor == ChessColor.WHITE) Int.MIN_VALUE else Int.MAX_VALUE

        // Evaluate the played move
        val clonedPlayed = boardBefore.clone()
        clonedPlayed.makeMove(movePlayed)
        val evalPlayed = evaluateBoard(clonedPlayed)

        // Find the best possible move
        for (m in legalMoves) {
            val clonedStep = boardBefore.clone()
            clonedStep.makeMove(m)
            val score = evaluateBoard(clonedStep)

            if (playerColor == ChessColor.WHITE) {
                if (score > bestEval) {
                    bestEval = score
                    bestMovePossible = m
                }
            } else {
                if (score < bestEval) {
                    bestEval = score
                    bestMovePossible = m
                }
            }
        }

        if (bestMovePossible == null) {
            bestMovePossible = movePlayed
            bestEval = evalPlayed
        }

        // Difference in centipawns
        val difference = if (playerColor == ChessColor.WHITE) {
            bestEval - evalPlayed
        } else {
            evalPlayed - bestEval
        }

        val assessment = when {
            difference <= 15 -> MoveAssessment.BEST_MOVE
            difference <= 50 -> MoveAssessment.GOOD
            difference <= 150 -> MoveAssessment.INACCURACY
            else -> MoveAssessment.BLUNDER
        }

        val evalVal = evalPlayed / 100.0f
        val ratingText = if (evalVal >= 0) "+${String.format("%.2f", evalVal)}" else String.format("%.2f", evalVal)

        return MoveEvaluation(
            move = movePlayed,
            bestMove = bestMovePossible,
            evalBefore = evaluateBoard(boardBefore),
            evalAfter = evalPlayed,
            difference = difference,
            assessment = assessment,
            ratingText = ratingText
        )
    }

    private fun getPositionalBonus(piece: ChessPiece, r: Int, c: Int): Int {
        val row = if (piece.color == ChessColor.WHITE) r else 7 - r
        val col = c
        return when (piece.type) {
            PieceType.PAWN -> PAWN_TABLE[row][col]
            PieceType.KNIGHT -> KNIGHT_TABLE[row][col]
            PieceType.BISHOP -> BISHOP_TABLE[row][col]
            else -> 0
        }
    }
}

data class MoveEvaluation(
    val move: ChessMove,
    val bestMove: ChessMove?,
    val evalBefore: Int,
    val evalAfter: Int,
    val difference: Int,
    val assessment: MoveAssessment,
    val ratingText: String
)

enum class MoveAssessment(val label: String, val emoji: String, val colorHex: Long) {
    BEST_MOVE("Best Move", "⭐", 0xFF81B64C),
    GOOD("Good Move", "✅", 0xFF00E5FF),
    INACCURACY("Inaccuracy", "❓", 0xFFE29112),
    BLUNDER("Blunder", "⚠️", 0xFFF44336)
}

