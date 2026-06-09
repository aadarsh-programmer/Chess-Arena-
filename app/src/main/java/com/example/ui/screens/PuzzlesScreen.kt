package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.ChessColor
import com.example.chess.ChessMove
import com.example.chess.ChessPuzzle
import com.example.chess.ChessPuzzles
import com.example.chess.ChessViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PuzzlesScreen(
    viewModel: ChessViewModel,
    onBack: () -> Unit
) {
    val activePuzzle by viewModel.activePuzzle.collectAsState()
    val gameState by viewModel.gameState.collectAsState()
    val selectedSquare by viewModel.selectedSquare.collectAsState()
    val legalMoves by viewModel.legalMovesForSelected.collectAsState()
    val lastMoveTrack by viewModel.lastMoveTrack.collectAsState()

    val boardTheme by viewModel.boardTheme.collectAsState()
    val puzzleMessage by viewModel.puzzleMessage.collectAsState()
    val isSolved by viewModel.isPuzzleSolvedState.collectAsState()

    // Color theme setups
    val (lightColor, darkColor) = when (boardTheme) {
        "Forest Green" -> Pair(BoardLightClassic, BoardDarkClassic)
        "Cosmic Indigo" -> Pair(BoardLightCosmic, BoardDarkCosmic)
        "Elegant Grey" -> Pair(BoardLightGrey, BoardDarkGrey)
        else -> Pair(BoardLightWood, BoardDarkWood)
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("puzzles_screen"),
        topBar = {
            TopAppBar(
                title = { Text(text = "Tactical Puzzles", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = {
                        if (activePuzzle != null) {
                            viewModel.returnToMainMenu()
                        } else {
                            onBack()
                        }
                    }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            if (activePuzzle == null) {
                // RENDER LIST OF AVAILABLE PUZZLES
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                ) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "PUZZLE PLAYGROUND",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(start = 8.dp, bottom = 12.dp)
                    )

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(ChessPuzzles.list) { pz ->
                            PuzzleCard(puzzle = pz, onClick = { viewModel.selectPuzzle(pz) })
                        }
                    }
                }
            } else {
                // RENDER ACTIVE PUZZLE GAME INTERFACE
                val currentPz = activePuzzle ?: return@Box

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                            .shadow(4.dp, RoundedCornerShape(12.dp)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = currentPz.title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFE29112).copy(alpha = 0.15f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${currentPz.rating} ELO",
                                        color = Color(0xFFE29112),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = currentPz.description,
                                fontSize = 12.sp,
                                color = Color.Gray,
                                lineHeight = 15.sp
                            )
                        }
                    }

                    // Solve status card alert
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSolved) Color(0x3381B64C)
                                else if (puzzleMessage.contains("not selected", ignoreCase = true)) Color(0x33D32F2F)
                                else MaterialTheme.colorScheme.surface
                            )
                            .padding(vertical = 10.dp, horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = puzzleMessage,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSolved) ChessGreen else if (puzzleMessage.contains("not selected")) Color(0xFFD32F2F) else MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Chessboard
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .shadow(12.dp, RoundedCornerShape(8.dp))
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            for (row in 0..7) {
                                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                    for (col in 0..7) {
                                        val isCellDark = (row + col) % 2 != 0
                                        val cellBg = if (isCellDark) darkColor else lightColor

                                        // Highlights
                                        val isSelected = selectedSquare?.first == row && selectedSquare?.second == col
                                        val isLastMoveSource = lastMoveTrack?.first?.first == row && lastMoveTrack?.first?.second == col
                                        val isLastMoveDest = lastMoveTrack?.second?.first == row && lastMoveTrack?.second?.second == col

                                        val hasPiece = gameState.getPiece(row, col) != null
                                        val legalMoveTarget = legalMoves.find { it.toRow == row && it.toCol == col }

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .background(cellBg)
                                                .clickable { viewModel.selectPuzzleSquare(row, col) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isSelected) {
                                                Box(modifier = Modifier.fillMaxSize().background(HighlightYellow))
                                            } else if (isLastMoveSource || isLastMoveDest) {
                                                Box(modifier = Modifier.fillMaxSize().background(HighlightMove))
                                            }

                                            // Render piece
                                            val piece = gameState.getPiece(row, col)
                                            if (piece != null) {
                                                PieceSymbol(piece = piece)
                                            }

                                            // Draw guide dot
                                            if (legalMoveTarget != null) {
                                                if (hasPiece) {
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
                                                    Box(
                                                        modifier = Modifier
                                                            .size(12.dp)
                                                            .clip(CircleShape)
                                                            .background(HighlightLegal)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Action controllers
                    Row(
                        modifier = Modifier
                            .navigationBarsPadding()
                            .fillMaxWidth()
                            .padding(vertical = 18.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // Exit puzzle
                        OutlinedButton(
                            onClick = { viewModel.returnToMainMenu() },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(text = "Quit Puzzle", color = Color.Gray, fontWeight = FontWeight.Bold)
                        }

                        // Restart puzzle
                        Button(
                            onClick = { viewModel.restartPuzzle() },
                            colors = ButtonDefaults.buttonColors(containerColor = ChessGreen),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Retry Steps", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PuzzleCard(
    puzzle: ChessPuzzle,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Puzzle Icon decoration
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFB703).copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Extension,
                        contentDescription = null,
                        tint = Color(0xFFFFB703)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = puzzle.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${puzzle.difficulty} • Solve level for incremental stats",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }

            // Rating tag
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFE29112).copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${puzzle.rating} ELO",
                        color = Color(0xFFE29112),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color.Gray
                )
            }
        }
    }
}
