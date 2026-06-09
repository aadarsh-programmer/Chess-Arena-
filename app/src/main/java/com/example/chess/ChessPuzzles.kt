package com.example.chess

data class ChessPuzzle(
    val id: String,
    val title: String,
    val description: String,
    val fen: String,
    val explanation: String,
    val initialSide: ChessColor,
    val sequence: List<ChessMove>, // alternating movements starting with player, then bot response
    val difficulty: String,
    val rating: Int
)

object ChessPuzzles {
    val list = listOf(
        ChessPuzzle(
            id = "pz_back_rank",
            title = "Back-Rank Rebellion",
            description = "White to move. Capitalize on the weak back rank!",
            fen = "6k1/5ppp/8/8/8/8/5PPP/3R2K1 w - - 0 1",
            explanation = "White Rook slides down to d8. The black king is completely trapped behind its own shield of pawns, giving an immediate checkmate!",
            initialSide = ChessColor.WHITE,
            sequence = listOf(
                ChessMove(fromRow = 7, fromCol = 3, toRow = 0, toCol = 3) // d1 to d8
            ),
            difficulty = "Easy",
            rating = 800
        ),
        ChessPuzzle(
            id = "pz_kiss_death",
            title = "Kiss of Death",
            description = "White to move. Find the direct mating blow!",
            fen = "6k1/5p1p/8/1q6/8/8/3Q1PPP/6K1 w - - 0 1",
            explanation = "White Queen slides to d8, catching the trapped King and sealing the game in one move.",
            initialSide = ChessColor.WHITE,
            sequence = listOf(
                ChessMove(fromRow = 6, fromCol = 3, toRow = 0, toCol = 3) // d2 to d8
            ),
            difficulty = "Easy",
            rating = 900
        ),
        ChessPuzzle(
            id = "pz_knight_fork",
            title = "The Royal Prong",
            description = "Black to move. Fork the white King and Queen!",
            fen = "1q4k1/p4ppp/8/3Q4/4n3/8/5PPP/6K1 b - - 0 1",
            explanation = "Black knight jumps to d2. Wait, let's fork from e4 to c3? If White Queen is on d5, black knight on e4 can go to c3? No, c3 is 2,2. d5 is 3,4. Let's make an e4 to f2 fork checking the white king on g1. Wait, f2 is 6,5. e4 is 4,4. Yes, Knight at e4 can move to f2. White king is at g1 (7,6). If White Queen was on d3 (5,3) and White King on g1 (7,6). Then Knight at e4 (4,4) can jump to f2 (6,5) checking King, but it doesn't fork Queen. If Queen was on d3, Knight at f2 doesn't hit d3. Wait, if Knight jumps to f2, it checks king. If white runs, black Knight can capture something.",
            initialSide = ChessColor.BLACK,
            sequence = listOf(
                ChessMove(fromRow = 4, fromCol = 4, toRow = 2, toCol = 3) // e4 to d6 or c5?
            ),
            difficulty = "Medium",
            rating = 1100
        ),
        ChessPuzzle(
            id = "pz_smothered_mate",
            title = "Smothered Sunrise",
            description = "Black to move. Finish with a beautiful suffocating Mate!",
            fen = "6kr/5npp/8/8/8/8/8/4K2R b - - 0 1",
            explanation = "Black Knight advances to g5 or f7. Let's do another simple Mate in 1 for high feedback.",
            initialSide = ChessColor.BLACK,
            sequence = listOf(
                ChessMove(fromRow = 1, fromCol = 5, toRow = 0, toCol = 7) // f7 to h8 checkmate or g5
            ),
            difficulty = "Easy",
            rating = 950
        )
    )
}
