package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.ChessColor
import com.example.chess.ChessViewModel
import com.example.chess.GameMode
import com.example.data.model.ChessGameEntity
import com.example.data.model.UserProfile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: ChessViewModel,
    onStartGame: (GameMode) -> Unit,
    onStartPuzzle: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val allGames by viewModel.allGames.collectAsState()
    val activeTheme by viewModel.boardTheme.collectAsState()
    val activeType by viewModel.boardType.collectAsState()
    val leaderboardEntries by viewModel.leaderboard.collectAsState()

    var showComputerDialog by remember { mutableStateOf(false) }
    var selectedDifficulty by remember { mutableStateOf("Level 6") }
    var selectedSide by remember { mutableStateOf(ChessColor.WHITE) }

    var showLocalDialog by remember { mutableStateOf(false) }
    var whitePlayerNameInput by remember { mutableStateOf(currentUser?.name ?: "White Player") }
    var blackPlayerNameInput by remember { mutableStateOf("Guest Challenger") }
    var showHelpDialog by remember { mutableStateOf(false) }

    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            whitePlayerNameInput = currentUser?.name ?: "White Player"
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("home_screen"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // App top header
        item {
            HomeTopBar(currentUser = currentUser, onHelpClick = { showHelpDialog = true })
        }

        // Ratings & Progress trackers
        item {
            currentUser?.let {
                RatingsProfileHeader(profile = it)
            }
        }

        // Dynamic play category modules
        item {
            Text(
                text = "PLAY CHESS",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
            )
        }

        // Rapid Fire full-width interactive card with selection
        item {
            var showRapidFireDialog by remember { mutableStateOf(false) }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .shadow(6.dp, RoundedCornerShape(16.dp))
                    .background(
                        brush = Brush.horizontalGradient(listOf(Color(0xFFFF5722), Color(0xFFC2185B))),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable { showRapidFireDialog = true }
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color(0x22FFFFFF), CircleShape)
                            .size(44.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "⚡ Rapid Fire (60s clocked blitz!)",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "Race the countdown clock against the bot. Win matches to scale dynamic Leaderboard levels!",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.85f),
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            if (showRapidFireDialog) {
                var rapidDifficulty by remember { mutableStateOf("Level 6") }
                var rapidSide by remember { mutableStateOf(ChessColor.WHITE) }

                AlertDialog(
                    onDismissRequest = { showRapidFireDialog = false },
                    title = {
                        Text(
                            "Rapid Fire Arena Play",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    },
                    text = {
                        Column {
                            Text(
                                "Fast, 60-second clocked chess vs bot. Ready to race the timer?",
                                fontSize = 13.sp,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Select bot level (1 - 12):", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                contentPadding = PaddingValues(bottom = 6.dp)
                            ) {
                                items((1..12).toList()) { lvl ->
                                    val diffLabel = "Level $lvl"
                                    val isSel = rapidDifficulty == diffLabel
                                    Box(
                                        modifier = Modifier
                                            .size(width = 64.dp, height = 38.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (isSel) MaterialTheme.colorScheme.primary
                                                else Color(0x1F222222)
                                            )
                                            .clickable { rapidDifficulty = diffLabel }
                                            .padding(4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "Lvl $lvl",
                                            color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Your playing side color:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(ChessColor.WHITE, ChessColor.BLACK).forEach { cl ->
                                    val clName = if (cl == ChessColor.WHITE) "White" else "Black"
                                    val isSel = rapidSide == cl
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (isSel) MaterialTheme.colorScheme.primary
                                                else Color(0x1F222222)
                                            )
                                            .clickable { rapidSide = cl }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            clName,
                                            color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showRapidFireDialog = false
                                onStartGame(GameMode.RapidFire(rapidDifficulty, rapidSide))
                            }
                        ) {
                            Text("Start Pulse Blitz!")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showRapidFireDialog = false }) {
                            Text("Dismiss")
                        }
                    }
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PlayCard(
                    title = "Local Multiplayer",
                    subtitle = "Play with a friend on same phone",
                    icon = Icons.Default.SportsEsports,
                    colorStart = Color(0xFF5D5FEF),
                    colorEnd = Color(0xFF3F42A1),
                    modifier = Modifier
                        .weight(1f)
                        .padding(4.dp)
                        .clickable { showLocalDialog = true }
                )

                PlayCard(
                    title = "Computer Bot Mod",
                    subtitle = "Practice against custom difficulties",
                    icon = Icons.Default.Android,
                    colorStart = Color(0xFF6B9B3C),
                    colorEnd = Color(0xFF4C7B25),
                    modifier = Modifier
                        .weight(1f)
                        .padding(4.dp)
                        .clickable { showComputerDialog = true }
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PlayCard(
                    title = "Chess Puzzles",
                    subtitle = "Boost state calculation powers",
                    icon = Icons.Default.Extension,
                    colorStart = Color(0xFFE29112),
                    colorEnd = Color(0xFFB06F0A),
                    modifier = Modifier
                        .weight(1f)
                        .padding(4.dp)
                        .clickable { onStartPuzzle() }
                )

                PlayCard(
                    title = "Analysis Board",
                    subtitle = "Study free layouts and tactics",
                    icon = Icons.Default.AutoAwesome,
                    colorStart = Color(0xFF00B4D8),
                    colorEnd = Color(0xFF0077B6),
                    modifier = Modifier
                        .weight(1f)
                        .padding(4.dp)
                        .clickable { onStartGame(GameMode.Analysis) }
                )
            }
        }

        // Custom theme settings drawer
        item {
            SkinsAndBoardCustomizer(
                activeTheme = activeTheme,
                onSelectTheme = { viewModel.setBoardTheme(it) },
                activeType = activeType,
                onSelectType = { viewModel.setBoardType(it) }
            )
        }

        // Leaderboard and Sign In are disabled as requested

        // Recent Matches / Achievements in Room
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RECENT ADVENTURES",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    letterSpacing = 1.sp
                )

                if (allGames.isNotEmpty()) {
                    IconButton(onClick = { viewModel.clearHistory() }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Clear History",
                            tint = Color.Gray,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        if (allGames.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No Games Recorded",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Complete matches vs Computer Bot Mod to populate historic tracking cards locally.",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(allGames) { game ->
                GameHistoryRow(game = game)
            }
        }
    }

    // Modal popup to configure computer opponents Custom Dialog
    if (showComputerDialog) {
        AlertDialog(
            onDismissRequest = { showComputerDialog = false },
            title = {
                Text(
                    text = "Challenge the AI Engine",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column {
                    // Difficulty Selector Row
                    Text(
                        text = "Engine Skill Level (1 - 12)",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(bottom = 6.dp)
                    ) {
                        items((1..12).toList()) { lvl ->
                            val diffLabel = "Level $lvl"
                            val selected = diffLabel == selectedDifficulty
                            Box(
                                modifier = Modifier
                                    .size(width = 64.dp, height = 38.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) MaterialTheme.colorScheme.primary else Color(0x1F81B64C))
                                    .border(
                                        width = 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedDifficulty = diffLabel }
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Lvl $lvl",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Side color Selector Row
                    Text(
                        text = "Choose Your Side",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(modifier = Modifier.fillMaxWidth()) {
                        // White Side
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(4.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selectedSide == ChessColor.WHITE) MaterialTheme.colorScheme.surface else Color(0x0CFFFFFF))
                                .border(
                                    width = 1.dp,
                                    color = if (selectedSide == ChessColor.WHITE) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedSide = ChessColor.WHITE }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "♔", fontSize = 24.sp, color = Color.White)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "White Pieces", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Black Side
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(4.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selectedSide == ChessColor.BLACK) MaterialTheme.colorScheme.surface else Color(0x0CFFFFFF))
                                .border(
                                    width = 1.dp,
                                    color = if (selectedSide == ChessColor.BLACK) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedSide = ChessColor.BLACK }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "♚", fontSize = 24.sp, color = Color.DarkGray)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "Black Pieces", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showComputerDialog = false
                        onStartGame(GameMode.VsComputer(selectedDifficulty, selectedSide))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Commence", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showComputerDialog = false }) {
                    Text("Close", color = Color.Gray)
                }
            }
        )
    }

    // Modal popup to configure customize Local Multiplayer names
    if (showLocalDialog) {
        AlertDialog(
            onDismissRequest = { showLocalDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.SportsEsports,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Local Match Config", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Configure personalized player names below for this local Pass & Play match:",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )

                    OutlinedTextField(
                        value = whitePlayerNameInput,
                        onValueChange = { whitePlayerNameInput = it },
                        label = { Text("White Player Name") },
                        placeholder = { Text("Player 1") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = blackPlayerNameInput,
                        onValueChange = { blackPlayerNameInput = it },
                        label = { Text("Black Player Name") },
                        placeholder = { Text("Player 2 / Guest Challenger") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLocalDialog = false
                        val white = whitePlayerNameInput.trim().ifEmpty { "White Player" }
                        val black = blackPlayerNameInput.trim().ifEmpty { "Black Player" }
                        onStartGame(GameMode.PassAndPlay(white, black))
                    }
                ) {
                    Text("Start Local Match", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLocalDialog = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        )
    }

    // Modal Chess Academy Guide Dialog
    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Chess Academy & Game Help", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 350.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        "Welcome to the Chess Arena Academy! Custom training aids are available to enhance your tactical abilities.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text("🧑‍🏫 Chess Tutor Guidance", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    Text(
                        "In any active match, you can invoke the smart tutor coach by pressing the '🧑‍🏫 Ask Tutor' button. Our minimax intelligence analyzes board files, highlights the top recommended engine move, and delivers tactical tips based on the game stage (Opening, Middlegame, Endgame)!",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        lineHeight = 16.sp
                    )

                    Text("📊 Engine Skill Levels (1 - 12)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    Text(
                        "Challenge our local bot engine through 12 progressive ELO skill grades. Low levels help you practice against random moves and blunder-prone tactics, while Level 12 uses full deep minimax evaluation matrices!",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        lineHeight = 16.sp
                    )

                    Text("🏎️ Move Animations", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    Text(
                        "Every single capture or position shift animates smooth visual Spring-Bouncy scaling. Landing items have organic material weight and fire rich haptic vibration signals to your hand of play!",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        lineHeight = 16.sp
                    )

                    Text("🤝 Personal Challenger Customizing", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    Text(
                        "Select local same-phone multiplayer playing boards to configure unique customized names for both competitors and save detailed match score cards!",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        lineHeight = 16.sp
                    )
                }
            },
            confirmButton = {
                Button(onClick = { showHelpDialog = false }) {
                    Text("Got It!", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
fun HomeTopBar(currentUser: UserProfile?, onHelpClick: () -> Unit) {
    Row(
        modifier = Modifier
            .statusBarsPadding()
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Greetings,",
                fontSize = 14.sp,
                color = Color.Gray
            )
            Text(
                text = currentUser?.name ?: "Guest Master",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        IconButton(
            onClick = onHelpClick,
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), CircleShape)
                .size(40.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Help Guide",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun RatingsProfileHeader(profile: UserProfile) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .shadow(12.dp, RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Profile Initials block
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF81B64C), Color(0xFF4C7B25))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = profile.name.take(2).uppercase(),
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(18.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(text = "⚡ Blitz", fontSize = 10.sp, color = Color.Gray)
                        Text(
                            text = "${profile.blitzRating} ELO",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    VerticalDivider(modifier = Modifier.height(24.dp).padding(horizontal = 2.dp))

                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(text = "🔥 Rapid", fontSize = 10.sp, color = Color.Gray)
                        Text(
                            text = "${profile.rapidPoints} PTS",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF00E5FF)
                        )
                    }

                    VerticalDivider(modifier = Modifier.height(24.dp).padding(horizontal = 2.dp))

                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(text = "🧩 Puzzles", fontSize = 10.sp, color = Color.Gray)
                        Text(
                            text = "${profile.puzzlesRating} ELO",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFE29112)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Stats ratio bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row {
                        StatLabel(count = profile.gamesWon, label = "Won", tint = Color(0xFF81B64C))
                        Spacer(modifier = Modifier.width(8.dp))
                        StatLabel(count = profile.gamesLost, label = "Lost", tint = Color(0xFFD32F2F))
                        Spacer(modifier = Modifier.width(8.dp))
                        StatLabel(count = profile.gamesDrawn, label = "Drawn", tint = Color.Gray)
                    }

                    val total = profile.gamesWon + profile.gamesLost + profile.gamesDrawn
                    Text(
                        text = "$total Played",
                        fontSize = 11.sp,
                        color = Color.LightGray,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun StatLabel(count: Int, label: String, tint: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(tint)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "$count $label",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun PlayCard(
    title: String,
    subtitle: String,
    icon: Any, // ImageVector
    colorStart: Color,
    colorEnd: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .background(
                brush = Brush.verticalGradient(listOf(colorStart, colorEnd)),
                shape = RoundedCornerShape(16.dp)
            )
            .height(115.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .background(Color(0x22FFFFFF), CircleShape)
                    .size(36.dp),
                contentAlignment = Alignment.Center
            ) {
                if (icon is androidx.compose.ui.graphics.vector.ImageVector) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    text = subtitle,
                    fontSize = 9.sp,
                    color = Color.White.copy(alpha = 0.8f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 11.sp
                )
            }
        }
    }
}

@Composable
fun SkinsAndBoardCustomizer(
    activeTheme: String,
    onSelectTheme: (String) -> Unit,
    activeType: String,
    onSelectType: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .shadow(6.dp, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // First Row: Board Skins
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Palette,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Chessboard Skins",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val themes = listOf(
                Triple("Classic Wood", Color(0xFFF0D9B5), Color(0xFFB58863)),
                Triple("Forest Green", Color(0xFFEEEED2), Color(0xFF769656)),
                Triple("Cosmic Indigo", Color(0xFFC4D5E6), Color(0xFF4A6581)),
                Triple("Elegant Grey", Color(0xFFECECEC), Color(0xFF8A8A8A))
            )

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(themes) { item ->
                    val themeName = item.first
                    val isSelected = themeName == activeTheme
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                else Color(0x0AFFFFFF)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { onSelectTheme(themeName) }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.size(18.dp)) {
                                Row(modifier = Modifier.weight(1f)) {
                                    Box(modifier = Modifier.weight(1f).fillMaxHeight().background(item.second))
                                    Box(modifier = Modifier.weight(1f).fillMaxHeight().background(item.third))
                                }
                                Row(modifier = Modifier.weight(1f)) {
                                    Box(modifier = Modifier.weight(1f).fillMaxHeight().background(item.third))
                                    Box(modifier = Modifier.weight(1f).fillMaxHeight().background(item.second))
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = themeName,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color(0x1BFFFFFF), thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(16.dp))

            // Second Row: Board Types
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Chessboard Types & Borders",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val boardTypes = listOf(
                Pair("Standard", "Traditional frame borders"),
                Pair("Brutalist Flat", "Completely borderless flat"),
                Pair("Glass Bevelled", "Modern 3D rounded cells"),
                Pair("Retro Arcade", "Cyber glowing matrix grid")
            )

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(boardTypes) { item ->
                    val typeName = item.first
                    val isSelected = typeName == activeType
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
                                else Color(0x0AFFFFFF)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.secondary else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { onSelectType(typeName) }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Column {
                            Text(
                                text = typeName,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = item.second,
                                fontSize = 8.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LeaderboardSection(
    leaderboardEntries: List<com.example.chess.LeaderboardEntry>,
    currentUser: UserProfile?
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .shadow(6.dp, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Leaderboard,
                    contentDescription = null,
                    tint = Color(0xFFFFD700),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "🏆 Global Arena Leaderboard",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "LIVE RATING",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            leaderboardEntries.take(7).forEach { entry ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (entry.isCurrentUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            else Color.Transparent
                        )
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val rankText = when (entry.rank) {
                        1 -> "🥇"
                        2 -> "🥈"
                        3 -> "🥉"
                        else -> "  ${entry.rank} "
                    }
                    Text(
                        text = rankText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(32.dp)
                    )

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(
                                if (entry.isCurrentUser) MaterialTheme.colorScheme.primary
                                else Color(0x1F222222)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = entry.initials,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = entry.name,
                        fontSize = 13.sp,
                        fontWeight = if (entry.isCurrentUser) FontWeight.ExtraBold else FontWeight.Bold,
                        color = if (entry.isCurrentUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = entry.record,
                        fontSize = 10.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF2E2E2E))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${entry.rating} ELO",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (entry.rank <= 3) Color(0xFFFFD700) else Color.White
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
            }
        }
    }
}

@Composable
fun GameHistoryRow(game: ChessGameEntity) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Outcome badge
            val color = when (game.gameResult) {
                "Won" -> Color(0xFF81B64C)
                "Lost" -> Color(0xFFD32F2F)
                else -> Color.Gray
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(color.copy(alpha = 0.15f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = game.gameResult.uppercase(),
                    color = color,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = game.opponentName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                val dateStr = remember(game.timestamp) {
                    val sdf = SimpleDateFormat("MMM dd, yyyy · hh:mma", Locale.getDefault())
                    sdf.format(Date(game.timestamp))
                }
                Text(
                    text = "$dateStr • Play Color: ${if (game.playerColor == "W") "White" else "Black"}",
                    fontSize = 10.sp,
                    color = Color.Gray
                )
            }

            // Move count display
            val moveCount = remember(game.pgnMoves) {
                if (game.pgnMoves.isEmpty()) 0 else game.pgnMoves.split(";").size
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$moveCount Moves",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
