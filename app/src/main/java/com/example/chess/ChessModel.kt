package com.example.chess

import kotlin.math.abs

enum class ChessColor {
    WHITE, BLACK;
    fun opponent() = if (this == WHITE) BLACK else WHITE
}

enum class PieceType(val symbol: String, val baseValue: Int) {
    PAWN("P", 100),
    KNIGHT("N", 320),
    BISHOP("B", 330),
    ROOK("R", 500),
    QUEEN("Q", 900),
    KING("K", 20000)
}

data class ChessPiece(val type: PieceType, val color: ChessColor)

data class ChessMove(
    val fromRow: Int,
    val fromCol: Int,
    val toRow: Int,
    val toCol: Int,
    val isCastling: Boolean = false,
    val promotionTo: PieceType? = null
) {
    fun toNotation(): String {
        val files = "abcdefgh"
        val ranks = "87654321"
        return "${files[fromCol]}${ranks[fromRow]}${files[toCol]}${ranks[toRow]}"
    }
}

class ChessBoard {
    private var squares = Array(8) { Array<ChessPiece?>(8) { null } }
    var activeColor = ChessColor.WHITE
    var whiteCanCastleKingside = true
    var whiteCanCastleQueenside = true
    var blackCanCastleKingside = true
    var blackCanCastleQueenside = true
    var moveHistory = mutableListOf<ChessMove>()

    init {
        resetBoard()
    }

    fun getPiece(row: Int, col: Int): ChessPiece? {
        if (row in 0..7 && col in 0..7) {
            return squares[row][col]
        }
        return null
    }

    fun setPiece(row: Int, col: Int, piece: ChessPiece?) {
        if (row in 0..7 && col in 0..7) {
            squares[row][col] = piece
        }
    }

    fun clone(): ChessBoard {
        val newBoard = ChessBoard()
        newBoard.activeColor = this.activeColor
        newBoard.whiteCanCastleKingside = this.whiteCanCastleKingside
        newBoard.whiteCanCastleQueenside = this.whiteCanCastleQueenside
        newBoard.blackCanCastleKingside = this.blackCanCastleKingside
        newBoard.blackCanCastleQueenside = this.blackCanCastleQueenside
        newBoard.moveHistory = this.moveHistory.toMutableList()
        for (r in 0..7) {
            for (c in 0..7) {
                newBoard.squares[r][c] = this.squares[r][c]
            }
        }
        return newBoard
    }

    fun resetBoard() {
        squares = Array(8) { Array<ChessPiece?>(8) { null } }
        activeColor = ChessColor.WHITE
        whiteCanCastleKingside = true
        whiteCanCastleQueenside = true
        blackCanCastleKingside = true
        blackCanCastleQueenside = true
        moveHistory.clear()

        // Place black major pieces
        squares[0][0] = ChessPiece(PieceType.ROOK, ChessColor.BLACK)
        squares[0][1] = ChessPiece(PieceType.KNIGHT, ChessColor.BLACK)
        squares[0][2] = ChessPiece(PieceType.BISHOP, ChessColor.BLACK)
        squares[0][3] = ChessPiece(PieceType.QUEEN, ChessColor.BLACK)
        squares[0][4] = ChessPiece(PieceType.KING, ChessColor.BLACK)
        squares[0][5] = ChessPiece(PieceType.BISHOP, ChessColor.BLACK)
        squares[0][6] = ChessPiece(PieceType.KNIGHT, ChessColor.BLACK)
        squares[0][7] = ChessPiece(PieceType.ROOK, ChessColor.BLACK)

        // Place black pawns
        for (c in 0..7) {
            squares[1][c] = ChessPiece(PieceType.PAWN, ChessColor.BLACK)
            squares[6][c] = ChessPiece(PieceType.PAWN, ChessColor.WHITE)
        }

        // Place white major pieces
        squares[7][0] = ChessPiece(PieceType.ROOK, ChessColor.WHITE)
        squares[7][1] = ChessPiece(PieceType.KNIGHT, ChessColor.WHITE)
        squares[7][2] = ChessPiece(PieceType.BISHOP, ChessColor.WHITE)
        squares[7][3] = ChessPiece(PieceType.QUEEN, ChessColor.WHITE)
        squares[7][4] = ChessPiece(PieceType.KING, ChessColor.WHITE)
        squares[7][5] = ChessPiece(PieceType.BISHOP, ChessColor.WHITE)
        squares[7][6] = ChessPiece(PieceType.KNIGHT, ChessColor.WHITE)
        squares[7][7] = ChessPiece(PieceType.ROOK, ChessColor.WHITE)
    }

    // High level method to apply a move (includes castling logic & promotion handling)
    fun makeMove(move: ChessMove): Boolean {
        val piece = getPiece(move.fromRow, move.fromCol) ?: return false
        if (piece.color != activeColor) return false

        // Update castling rights
        if (piece.type == PieceType.KING) {
            if (piece.color == ChessColor.WHITE) {
                whiteCanCastleKingside = false
                whiteCanCastleQueenside = false
            } else {
                blackCanCastleKingside = false
                blackCanCastleQueenside = false
            }
        }
        if (piece.type == PieceType.ROOK) {
            if (piece.color == ChessColor.WHITE) {
                if (move.fromRow == 7 && move.fromCol == 0) whiteCanCastleQueenside = false
                if (move.fromRow == 7 && move.fromCol == 7) whiteCanCastleKingside = false
            } else {
                if (move.fromRow == 0 && move.fromCol == 0) blackCanCastleQueenside = false
                if (move.fromRow == 0 && move.fromCol == 7) blackCanCastleKingside = false
            }
        }

        // Handle Castling execution
        if (move.isCastling) {
            setPiece(move.fromRow, move.fromCol, null)
            setPiece(move.toRow, move.toCol, piece)
            if (move.toCol == 6) { // Kingside
                val rook = getPiece(move.fromRow, 7)
                setPiece(move.fromRow, 7, null)
                setPiece(move.fromRow, 5, rook)
            } else if (move.toCol == 2) { // Queenside
                val rook = getPiece(move.fromRow, 0)
                setPiece(move.fromRow, 0, null)
                setPiece(move.fromRow, 3, rook)
            }
        } else {
            // Standard Move or Promotion
            setPiece(move.fromRow, move.fromCol, null)
            val finalPiece = if (move.promotionTo != null) {
                ChessPiece(move.promotionTo, piece.color)
            } else {
                piece
            }
            setPiece(move.toRow, move.toCol, finalPiece)
        }

        moveHistory.add(move)
        activeColor = activeColor.opponent()
        return true
    }

    // Core generator for legal moves (filters moves that would put or leave king in check)
    fun getLegalMoves(): List<ChessMove> {
        val allPseudoMoves = getPseudoLegalMoves(activeColor)
        return allPseudoMoves.filter { move ->
            val simulatedBoard = this.clone()
            simulatedBoard.simulatedApply(move)
            !simulatedBoard.isKingInCheck(activeColor)
        }
    }

    // Simulates dynamic application without altering game states or turn counts
    private fun simulatedApply(move: ChessMove) {
        val piece = getPiece(move.fromRow, move.fromCol) ?: return
        setPiece(move.fromRow, move.fromCol, null)
        if (move.isCastling) {
            setPiece(move.toRow, move.toCol, piece)
            if (move.toCol == 6) {
                val rook = getPiece(move.fromRow, 7)
                setPiece(move.fromRow, 7, null)
                setPiece(move.fromRow, 5, rook)
            } else if (move.toCol == 2) {
                val rook = getPiece(move.fromRow, 0)
                setPiece(move.fromRow, 0, null)
                setPiece(move.fromRow, 3, rook)
            }
        } else {
            val finalPiece = if (move.promotionTo != null) {
                ChessPiece(move.promotionTo, piece.color)
            } else {
                piece
            }
            setPiece(move.toRow, move.toCol, finalPiece)
        }
    }

    fun isKingInCheck(color: ChessColor): Boolean {
        var kingRow = -1
        var kingCol = -1
        // Find king
        for (r in 0..7) {
            for (c in 0..7) {
                val p = getPiece(r, c)
                if (p != null && p.type == PieceType.KING && p.color == color) {
                    kingRow = r
                    kingCol = c
                    break
                }
            }
        }

        if (kingRow == -1) return false // King captured (shouldn't happen in legal games)

        // Check if any opponent piece can capture on king's square
        val opponentColor = color.opponent()
        val opponentPseudoMoves = getPseudoLegalMoves(opponentColor, checkingForKingThreats = true)
        return opponentPseudoMoves.any { it.toRow == kingRow && it.toCol == kingCol }
    }

    fun getPseudoLegalMoves(color: ChessColor, checkingForKingThreats: Boolean = false): List<ChessMove> {
        val list = mutableListOf<ChessMove>()
        for (r in 0..7) {
            for (c in 0..7) {
                val p = getPiece(r, c)
                if (p != null && p.color == color) {
                    getPseudoMovesForPiece(r, c, p, list, checkingForKingThreats)
                }
            }
        }
        return list
    }

    private fun getPseudoMovesForPiece(
        row: Int,
        col: Int,
        piece: ChessPiece,
        list: MutableList<ChessMove>,
        checkingForKingThreats: Boolean
    ) {
        when (piece.type) {
            PieceType.PAWN -> getPawnMoves(row, col, piece.color, list)
            PieceType.KNIGHT -> getKnightMoves(row, col, piece.color, list)
            PieceType.BISHOP -> getSlidingMoves(row, col, piece.color, list, listOf(Pair(1, 1), Pair(1, -1), Pair(-1, 1), Pair(-1, -1)))
            PieceType.ROOK -> getSlidingMoves(row, col, piece.color, list, listOf(Pair(1, 0), Pair(-1, 0), Pair(0, 1), Pair(0, -1)))
            PieceType.QUEEN -> getSlidingMoves(row, col, piece.color, list, listOf(Pair(1, 1), Pair(1, -1), Pair(-1, 1), Pair(-1, -1), Pair(1, 0), Pair(-1, 0), Pair(0, 1), Pair(0, -1)))
            PieceType.KING -> getKingMoves(row, col, piece.color, list, checkingForKingThreats)
        }
    }

    private fun getPawnMoves(row: Int, col: Int, color: ChessColor, list: MutableList<ChessMove>) {
        val dir = if (color == ChessColor.WHITE) -1 else 1
        val startRow = if (color == ChessColor.WHITE) 6 else 1
        val promoRow = if (color == ChessColor.WHITE) 0 else 7

        // Forward moves
        val nextRow = row + dir
        if (nextRow in 0..7) {
            if (getPiece(nextRow, col) == null) {
                // Check if promotion
                if (nextRow == promoRow) {
                    addPromotions(row, col, nextRow, col, list)
                } else {
                    list.add(ChessMove(row, col, nextRow, col))
                    // Double step
                    val doubleRow = row + 2 * dir
                    if (row == startRow && doubleRow in 0..7 && getPiece(doubleRow, col) == null) {
                        list.add(ChessMove(row, col, doubleRow, col))
                    }
                }
            }
        }

        // Captures (including diagonals)
        for (dc in listOf(-1, 1)) {
            val tc = col + dc
            if (tc in 0..7 && nextRow in 0..7) {
                val targetPiece = getPiece(nextRow, tc)
                if (targetPiece != null && targetPiece.color != color) {
                    if (nextRow == promoRow) {
                        addPromotions(row, col, nextRow, tc, list)
                    } else {
                        list.add(ChessMove(row, col, nextRow, tc))
                    }
                }
            }
        }
    }

    private fun addPromotions(fr: Int, fc: Int, tr: Int, tc: Int, list: MutableList<ChessMove>) {
        list.add(ChessMove(fr, fc, tr, tc, promotionTo = PieceType.QUEEN))
        list.add(ChessMove(fr, fc, tr, tc, promotionTo = PieceType.ROOK))
        list.add(ChessMove(fr, fc, tr, tc, promotionTo = PieceType.BISHOP))
        list.add(ChessMove(fr, fc, tr, tc, promotionTo = PieceType.KNIGHT))
    }

    private fun getKnightMoves(row: Int, col: Int, color: ChessColor, list: MutableList<ChessMove>) {
        val offsets = listOf(
            Pair(-2, -1), Pair(-2, 1), Pair(-1, -2), Pair(-1, 2),
            Pair(1, -2), Pair(1, 2), Pair(2, -1), Pair(2, 1)
        )
        for (off in offsets) {
            val tr = row + off.first
            val tc = col + off.second
            if (tr in 0..7 && tc in 0..7) {
                val target = getPiece(tr, tc)
                if (target == null || target.color != color) {
                    list.add(ChessMove(row, col, tr, tc))
                }
            }
        }
    }

    private fun getSlidingMoves(
        row: Int,
        col: Int,
        color: ChessColor,
        list: MutableList<ChessMove>,
        dirs: List<Pair<Int, Int>>
    ) {
        for (dir in dirs) {
            var tr = row + dir.first
            var tc = col + dir.second
            while (tr in 0..7 && tc in 0..7) {
                val target = getPiece(tr, tc)
                if (target == null) {
                    list.add(ChessMove(row, col, tr, tc))
                } else {
                    if (target.color != color) {
                        list.add(ChessMove(row, col, tr, tc))
                    }
                    break // Blocked
                }
                tr += dir.first
                tc += dir.second
            }
        }
    }

    private fun getKingMoves(
        row: Int,
        col: Int,
        color: ChessColor,
        list: MutableList<ChessMove>,
        checkingForKingThreats: Boolean
    ) {
        val dirs = listOf(
            Pair(-1, -1), Pair(-1, 0), Pair(-1, 1),
            Pair(0, -1),               Pair(0, 1),
            Pair(1, -1),  Pair(1, 0),  Pair(1, 1)
        )
        for (dir in dirs) {
            val tr = row + dir.first
            val tc = col + dir.second
            if (tr in 0..7 && tc in 0..7) {
                val target = getPiece(tr, tc)
                if (target == null || target.color != color) {
                    list.add(ChessMove(row, col, tr, tc))
                }
            }
        }

        // Castling moves (skip if we are checking for king threats, to avoid infinite recursion)
        if (!checkingForKingThreats) {
            val kingsideAllowed = if (color == ChessColor.WHITE) whiteCanCastleKingside else blackCanCastleKingside
            val queensideAllowed = if (color == ChessColor.WHITE) whiteCanCastleQueenside else blackCanCastleQueenside

            if (kingsideAllowed && getPiece(row, 5) == null && getPiece(row, 6) == null) {
                if (!isKingInCheck(color)) {
                    // Check intermediate square
                    val stepBoard = this.clone()
                    stepBoard.setPiece(row, col, null)
                    stepBoard.setPiece(row, 5, ChessPiece(PieceType.KING, color))
                    if (!stepBoard.isKingInCheck(color)) {
                        list.add(ChessMove(row, col, row, 6, isCastling = true))
                    }
                }
            }

            if (queensideAllowed && getPiece(row, 1) == null && getPiece(row, 2) == null && getPiece(row, 3) == null) {
                if (!isKingInCheck(color)) {
                    val stepBoard = this.clone()
                    stepBoard.setPiece(row, col, null)
                    stepBoard.setPiece(row, 3, ChessPiece(PieceType.KING, color))
                    if (!stepBoard.isKingInCheck(color)) {
                        list.add(ChessMove(row, col, row, 2, isCastling = true))
                    }
                }
            }
        }
    }

    fun isCheckmate(): Boolean {
        return isKingInCheck(activeColor) && getLegalMoves().isEmpty()
    }

    fun isStalemate(): Boolean {
        return !isKingInCheck(activeColor) && getLegalMoves().isEmpty()
    }

    fun getMaterialAdvantage(playerColor: ChessColor): Int {
        var score = 0
        for (r in 0..7) {
            for (c in 0..7) {
                val p = getPiece(r, c) ?: continue
                val value = when (p.type) {
                    PieceType.PAWN -> 1
                    PieceType.KNIGHT -> 3
                    PieceType.BISHOP -> 3
                    PieceType.ROOK -> 5
                    PieceType.QUEEN -> 9
                    PieceType.KING -> 0
                }
                if (p.color == playerColor) {
                    score += value
                } else {
                    score -= value
                }
            }
        }
        return score
    }

    // Set board state from generic FEN for puzzles setup
    fun setFen(fen: String) {
        // Clear board
        squares = Array(8) { Array<ChessPiece?>(8) { null } }
        val parts = fen.split(" ")
        if (parts.isEmpty()) return

        val boardRows = parts[0].split("/")
        for (r in 0 until minOf(8, boardRows.size)) {
            val rowStr = boardRows[r]
            var col = 0
            for (char in rowStr) {
                if (col >= 8) break
                if (char.isDigit()) {
                    col += char.toString().toInt()
                } else {
                    val color = if (char.isUpperCase()) ChessColor.WHITE else ChessColor.BLACK
                    val type = when (char.lowercaseChar()) {
                        'p' -> PieceType.PAWN
                        'n' -> PieceType.KNIGHT
                        'b' -> PieceType.BISHOP
                        'r' -> PieceType.ROOK
                        'q' -> PieceType.QUEEN
                        'k' -> PieceType.KING
                        else -> PieceType.PAWN
                    }
                    squares[r][col] = ChessPiece(type, color)
                    col++
                }
            }
        }

        if (parts.size > 1) {
            activeColor = if (parts[1] == "w") ChessColor.WHITE else ChessColor.BLACK
        }
        if (parts.size > 2) {
            val rights = parts[2]
            whiteCanCastleKingside = "K" in rights
            whiteCanCastleQueenside = "Q" in rights
            blackCanCastleKingside = "k" in rights
            blackCanCastleQueenside = "q" in rights
        } else {
            whiteCanCastleKingside = false
            whiteCanCastleQueenside = false
            blackCanCastleKingside = false
            blackCanCastleQueenside = false
        }
    }
}
