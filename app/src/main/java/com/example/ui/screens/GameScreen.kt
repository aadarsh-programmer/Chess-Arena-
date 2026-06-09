package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Undo
import com.example.data.model.UserProfile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.ChessBoard
import com.example.chess.ChessColor
import com.example.chess.ChessMove
import com.example.chess.ChessPiece
import com.example.chess.ChessViewModel
import com.example.chess.GameMode
import com.example.chess.PieceType
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    viewModel: ChessViewModel,
    onBack: () -> Unit
) {
    val gameState by viewModel.gameState.collectAsState()
    val activeMode by viewModel.activeMode.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val boardTheme by viewModel.boardTheme.collectAsState()
    val boardType by viewModel.boardType.collectAsState()
    val selectedSquare by viewModel.selectedSquare.collectAsState()
    val legalMoves by viewModel.legalMovesForSelected.collectAsState()

    val checkedKing by viewModel.checkedKingSquare.collectAsState()
    val lastMoveTrack by viewModel.lastMoveTrack.collectAsState()

    val isCheckmate by viewModel.isCheckmate.collectAsState()
    val isStalemate by viewModel.isStalemate.collectAsState()

    val playerTimeLeft by viewModel.playerTimeLeft.collectAsState()
    val opponentTimeLeft by viewModel.opponentTimeLeft.collectAsState()
    val tutorRecommendedMove by viewModel.tutorRecommendedMove.collectAsState()

    // Map Board Colors dynamically according to theme configuration
    val (lightColor, darkColor) = when (boardTheme) {
        "Forest Green" -> Pair(BoardLightClassic, BoardDarkClassic)
        "Cosmic Indigo" -> Pair(BoardLightCosmic, BoardDarkCosmic)
        "Elegant Grey" -> Pair(BoardLightGrey, BoardDarkGrey)
        else -> Pair(BoardLightWood, BoardDarkWood) // "Classic Wood"
    }

    // Identify side perspective relative to the active player
    val playerColorVal = remember(activeMode) {
        if (activeMode is GameMode.VsComputer) {
            (activeMode as GameMode.VsComputer).playerColor
        } else if (activeMode is GameMode.RapidFire) {
            (activeMode as GameMode.RapidFire).playerColor
        } else {
            ChessColor.WHITE
        }
    }

    // Custom Board Frame Modifiers for Board Styles settings
    val boardModifier = when (boardType) {
        "Brutalist Flat" -> Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(0.dp))
            .background(Color.Transparent)
        "Glass Bevelled" -> Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .shadow(24.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .border(2.5.dp, Color(0x66FFFFFF), RoundedCornerShape(16.dp))
            .background(Color(0x1AFFFFFF))
        "Retro Arcade" -> Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .shadow(20.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .border(3.1.dp, Color(0xFF00F0FF), RoundedCornerShape(12.dp))
            .background(Color(0xFF0D0221))
        else -> Modifier // "Standard"
            .fillMaxWidth()
            .aspectRatio(1f)
            .shadow(16.dp, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black)
    }

    // Flip the indices mapping (row and col) for black views
    val rowRange = if (playerColorVal == ChessColor.BLACK) 7 downTo 0 else 0..7
    val colRange = if (playerColorVal == ChessColor.BLACK) 7 downTo 0 else 0..7

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("game_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (activeMode) {
                            is GameMode.VsComputer -> "Computer Bot Mod"
                            is GameMode.RapidFire -> "⚡ Rapid Fire Arena"
                            is GameMode.PassAndPlay -> "Local Multiplayer"
                            else -> "Analysis Board"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Return")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. OPPONENT INFO STRIP
            Column {
                OpponentStrip(
                    mode = activeMode,
                    gameState = gameState,
                    playerColor = playerColorVal,
                    timeLeft = if (activeMode is GameMode.RapidFire) opponentTimeLeft else null
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // 2. THE CHESSBOARD GRID
            Box(
                modifier = boardModifier,
                contentAlignment = Alignment.Center
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    for (row in rowRange) {
                        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            for (col in colRange) {
                                val isCellDark = (row + col) % 2 != 0
                                var cellBg = if (isCellDark) darkColor else lightColor

                                if (boardType == "Retro Arcade") {
                                    cellBg = if (isCellDark) Color(0xFF140D2F) else Color(0xFF22184C)
                                }

                                // Check cell states
                                val isSelected = selectedSquare?.first == row && selectedSquare?.second == col
                                val isLastMoveSource = lastMoveTrack?.first?.first == row && lastMoveTrack?.first?.second == col
                                val isLastMoveDest = lastMoveTrack?.second?.first == row && lastMoveTrack?.second?.second == col
                                val isCheckedKing = checkedKing?.first == row && checkedKing?.second == col
                                val isTutorFrom = tutorRecommendedMove?.fromRow == row && tutorRecommendedMove?.fromCol == col
                                val isTutorTo = tutorRecommendedMove?.toRow == row && tutorRecommendedMove?.toCol == col

                                val legalMoveTarget = legalMoves.find { it.toRow == row && it.toCol == col }
                                val hasPiece = gameState.getPiece(row, col) != null

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(cellBg)
                                        .clickable { viewModel.selectSquare(row, col) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    // Base highlights
                                    if (isSelected) {
                                        Box(modifier = Modifier.fillMaxSize().background(HighlightYellow))
                                    } else if (isLastMoveSource || isLastMoveDest) {
                                        Box(modifier = Modifier.fillMaxSize().background(HighlightMove))
                                    } else if (isCheckedKing) {
                                        Box(modifier = Modifier.fillMaxSize().background(HighlightCheck))
                                    }

                                    // Interactive Coach Tutor movement guidance overlays
                                    if (isTutorFrom) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color(0x3B2196F3))
                                                .border(width = 3.dp, color = Color(0xFF2196F3)),
                                            contentAlignment = Alignment.TopStart
                                        ) {
                                            Text(
                                                "From",
                                                color = Color.White,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier
                                                    .background(Color(0xFF2196F3), RoundedCornerShape(bottomEnd = 4.dp))
                                                    .padding(horizontal = 3.dp, vertical = 1.dp)
                                            )
                                        }
                                    } else if (isTutorTo) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color(0x4000C853))
                                                .border(width = 3.dp, color = Color(0xFF00C853)),
                                            contentAlignment = Alignment.TopStart
                                        ) {
                                            Text(
                                                "To",
                                                color = Color.White,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier
                                                    .background(Color(0xFF00C853), RoundedCornerShape(bottomEnd = 4.dp))
                                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                                            )
                                        }
                                    }

                                    // Render Piece (uses beautifully shadowed high quality Unicode symbols)
                                    val piece = gameState.getPiece(row, col)
                                    if (piece != null) {
                                        PieceSymbol(piece = piece)
                                    }

                                    // Legal Move guides: subtle circles or corner guides
                                    if (legalMoveTarget != null) {
                                        if (hasPiece) {
                                            // Capture bracket overlays
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .border(
                                                        width = 2.5.dp,
                                                        color = HighlightLegal,
                                                        shape = CircleShape
                                                    )
                                            )
                                        } else {
                                            // Empty target indicator
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .clip(CircleShape)
                                                    .background(HighlightLegal)
                                            )
                                        }
                                    }

                                    // Overlay board coordinate letters (Draw column letters on row 7, and row numbers on col 0)
                                    val isBottomRow = if (playerColorVal == ChessColor.BLACK) row == 0 else row == 7
                                    val isLeftCol = if (playerColorVal == ChessColor.BLACK) col == 7 else col == 0

                                    if (isBottomRow) {
                                        val files = "abcdefgh"
                                        Text(
                                            text = files[col].toString(),
                                            color = if (isCellDark) lightColor else darkColor,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(end = 2.dp, bottom = 1.dp)
                                        )
                                    }
                                    if (isLeftCol) {
                                        val ranks = "87654321"
                                        Text(
                                            text = ranks[row].toString(),
                                            color = if (isCellDark) lightColor else darkColor,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(start = 2.dp, top = 1.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Checkmate/Stalemate End Overlays
                if (isCheckmate || isStalemate) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.75f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "🏆 GAME RESOLVED",
                                color = GoldAccent,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (isCheckmate) {
                                    val winner = if (gameState.activeColor == ChessColor.WHITE) "Black Wins!" else "White Wins!"
                                    "Checkmate\n$winner"
                                } else "Stalemate\nDraw!",
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Button(
                                onClick = { viewModel.startNewGame(activeMode) },
                                colors = ButtonDefaults.buttonColors(containerColor = ChessGreen)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(ButtonDefaults.IconSize)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Play Again", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // 2.5 INTERACTIVE CHESS TUTOR ADVICE PANEL
            val tutorMessage by viewModel.tutorMessage.collectAsState()
            
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                if (tutorMessage != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(width = 1.5.dp, color = MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("🧑‍🏫", fontSize = 20.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Coach's Advice",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                TextButton(
                                    onClick = { viewModel.dismissTutor() },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                ) {
                                    Text("Dismiss", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = tutorMessage ?: "",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 16.sp
                            )
                        }
                    }
                } else {
                    Button(
                        onClick = { viewModel.askTutor() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🧑‍🏫 Ask Coach Tutor", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }

            // 3. PLAYER INFO STRIP
            Column {
                Spacer(modifier = Modifier.height(12.dp))
                PlayerStrip(
                    currentUser = currentUser,
                    gameState = gameState,
                    playerColor = playerColorVal,
                    timeLeft = if (activeMode is GameMode.RapidFire) playerTimeLeft else null,
                    mode = activeMode
                )
            }

            // 4. ACTION CONTROLS BUTTONS BAR
            Row(
                modifier = Modifier
                    .navigationBarsPadding()
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Game back undo action
                Card(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { viewModel.undoMove() },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Undo, contentDescription = "Undo Move", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Takeback", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.LightGray)
                    }
                }

                // Restart action
                Card(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { viewModel.startNewGame(activeMode) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset Board", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.LightGray)
                    }
                }

                // Resign option
                Card(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { viewModel.resignGame() },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Flag, contentDescription = "Resign Match", tint = Color(0xFFD32F2F), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Resign", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFD32F2F))
                    }
                }
            }
        }
    }
}

@Composable
fun PieceSymbol(piece: ChessPiece) {
    // Unicode symbol maps
    val symbolChar = when (piece.type) {
        PieceType.KING -> "♚"
        PieceType.QUEEN -> "♛"
        PieceType.ROOK -> "♜"
        PieceType.BISHOP -> "♝"
        PieceType.KNIGHT -> "♞"
        PieceType.PAWN -> "♟"
    }

    // Configure high fidelity 3D style shadowing offsets
    val pieceColor = if (piece.color == ChessColor.WHITE) Color(0xFFFFFFFF) else Color(0xFF1E1E1E)
    val shadowColor = if (piece.color == ChessColor.WHITE) Color.Black.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.35f)

    // Landing Bounce scale animation
    val scaleAnim = remember { Animatable(0.40f) }
    LaunchedEffect(piece) {
        scaleAnim.snapTo(0.40f)
        scaleAnim.animateTo(
            targetValue = 1.0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    Text(
        text = symbolChar,
        fontSize = 38.sp,
        style = TextStyle(
            color = pieceColor,
            shadow = Shadow(
                color = shadowColor,
                blurRadius = 4f,
                offset = androidx.compose.ui.geometry.Offset(if (piece.color == ChessColor.WHITE) 3f else -1f, 3f)
            )
        ),
        textAlign = TextAlign.Center,
        modifier = Modifier.scale(scaleAnim.value)
    )
}

@Composable
fun OpponentStrip(
    mode: GameMode,
    gameState: ChessBoard,
    playerColor: ChessColor,
    timeLeft: Int? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val opponentName = when (mode) {
            is GameMode.VsComputer -> "Computer Bot Mod (${mode.difficulty})"
            is GameMode.RapidFire -> "Computer Bot (${mode.difficulty}) [Rapid Fire]"
            is GameMode.PassAndPlay -> mode.blackPlayerName
            else -> "Analysis Board"
        }

        val opponentRating = when (mode) {
            is GameMode.VsComputer -> {
                val num = mode.difficulty.lowercase().removePrefix("level").trim().toIntOrNull() ?: 6
                "${600 + num * 150} ELO"
            }
            is GameMode.RapidFire -> {
                val num = mode.difficulty.lowercase().removePrefix("level").trim().toIntOrNull() ?: 6
                "${600 + num * 150} ELO"
            }
            else -> "Offline"
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.DarkGray),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "💻", fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = opponentName,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = opponentRating,
                    fontSize = 10.sp,
                    color = Color.Gray
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            timeLeft?.let { time ->
                val warningBg = if (time <= 10) Color(0x33FF0000) else if (time <= 30) Color(0x33FF8800) else Color(0x1AFFFFFF)
                val warningColor = if (time <= 10) Color(0xFFFF4D4D) else if (time <= 30) Color(0xFFFF9F1C) else Color.White
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(warningBg)
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "⏳ ${time}s",
                        color = warningColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
            }

            val materialAdv = gameState.getMaterialAdvantage(playerColor.opponent())
            if (materialAdv > 0) {
                Text(
                    text = "+$materialAdv",
                    color = Color.Gray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0x33FFFFFF))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun PlayerStrip(
    currentUser: UserProfile?,
    gameState: ChessBoard,
    playerColor: ChessColor,
    timeLeft: Int? = null,
    mode: GameMode = GameMode.Analysis
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(ChessGreen),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "♟", fontSize = 14.sp, color = Color.White)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = if (mode is GameMode.PassAndPlay) mode.whitePlayerName else (currentUser?.name ?: "Guest Player"),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (mode is GameMode.PassAndPlay) "Offline PVP" else "${currentUser?.blitzRating ?: 1200} ELO (Blitz)",
                    fontSize = 10.sp,
                    color = Color.Gray
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            timeLeft?.let { time ->
                val warningBg = if (time <= 10) Color(0x33FF0000) else if (time <= 30) Color(0x33FF8800) else Color(0x1AFFFFFF)
                val warningColor = if (time <= 10) Color(0xFFFF4D4D) else if (time <= 30) Color(0xFFFF9F1C) else Color.White
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(warningBg)
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "⏳ ${time}s",
                        color = warningColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
            }

            val materialAdv = gameState.getMaterialAdvantage(playerColor)
            if (materialAdv > 0) {
                Text(
                    text = "+$materialAdv",
                    color = ChessGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0x1F81B64C))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}
