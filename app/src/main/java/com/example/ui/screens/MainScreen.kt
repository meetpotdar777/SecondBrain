package com.example.ui.screens

import android.util.Base64
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.BrainEntry
import com.example.data.model.Flashcard
import com.example.ui.viewmodel.BrainViewModel
import com.example.ui.viewmodel.ChatMessage
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Navigation Tabs
enum class HomeTab(val route: String, val title: String) {
    DASHBOARD("dashboard", "Notes Hub"),
    CHATBOT("chatbot", "Ask notes"),
    SRS_REVISE("srs_revise", "Revise")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: BrainViewModel) {
    var currentTab by remember { mutableStateOf(HomeTab.DASHBOARD) }
    var showImportDialog by remember { mutableStateOf(false) }
    var importType by remember { mutableStateOf("TEXT") }
    var selectedEntryDetail by remember { mutableStateOf<BrainEntry?>(null) }

    val isAnalyzing by viewModel.isAnalyzing.collectAsState()
    val analysisError by viewModel.analysisError.collectAsState()
    val dueEntries by viewModel.dueEntries.collectAsState()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("second_brain_scaffold"),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // App Logo - Using the generated icon
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                androidx.compose.foundation.Image(
                                    painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.app_icon_foreground_1781110724573),
                                    contentDescription = "App Logo",
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "SecondBrain",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontFamily = FontFamily.SansSerif
                                )
                                Text(
                                    text = "AI Knowledge Assistant",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        // Reset button
                        IconButton(
                            onClick = {
                                viewModel.updateSearchQuery("")
                                viewModel.clearChat()
                            },
                            modifier = Modifier.testTag("refresh_action_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh App State",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background
                ),
                modifier = Modifier.shadow(1.dp)
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.background,
                tonalElevation = 8.dp,
                modifier = Modifier.testTag("bottom_nav_bar")
            ) {
                // Notes HUB Tab
                NavigationBarItem(
                    selected = (currentTab == HomeTab.DASHBOARD),
                    onClick = { currentTab = HomeTab.DASHBOARD },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Notes Hub Item"
                        )
                    },
                    label = { Text("Brain Shelf", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_item_dashboard")
                )

                // AI Ask Notes Chat Tab
                NavigationBarItem(
                    selected = (currentTab == HomeTab.CHATBOT),
                    onClick = { currentTab = HomeTab.CHATBOT },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Face,
                            contentDescription = "Ask Notes Chatbot"
                        )
                    },
                    label = { Text("Ask Brain", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_item_chat")
                )

                // SRS revision Tab
                NavigationBarItem(
                    selected = (currentTab == HomeTab.SRS_REVISE),
                    onClick = { currentTab = HomeTab.SRS_REVISE },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (dueEntries.isNotEmpty()) {
                                    Badge { Text("${dueEntries.size}") }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Revision cards"
                            )
                        }
                    },
                    label = { Text("Study Rep", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_item_revise")
                )
            }
        },
        floatingActionButton = {
            if (currentTab == HomeTab.DASHBOARD) {
                FloatingActionButton(
                    onClick = { showImportDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = CircleShape,
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .shadow(8.dp, CircleShape)
                        .testTag("fab_add_entry")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add study item",
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            // Processing status banner
            if (isAnalyzing) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().height(3.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "🧠 Synaptical loading...",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "SecondBrain AI is analyzing materials, compiling notes & auto-generating flashcards.",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 1
                        )
                    }
                }
            }

            // Error notice banner
            if (analysisError != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.15f))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .animateContentSize()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Error Logo",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = analysisError ?: "",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        IconButton(
                            onClick = { viewModel.clearAnalysisError() },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close error",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            // Render Content based on current navigation item
            Box(modifier = Modifier.fillMaxSize()) {
                when (currentTab) {
                    HomeTab.DASHBOARD -> DashboardTab(
                        viewModel = viewModel,
                        onShowImportDialog = { type ->
                            importType = type
                            showImportDialog = true
                        },
                        onEntryClick = { selectedEntryDetail = it }
                    )
                    HomeTab.CHATBOT -> AskNotesTab(viewModel = viewModel)
                    HomeTab.SRS_REVISE -> ReviseTab(viewModel = viewModel)
                }
            }
        }
    }

    // Capture & Import Dialog overlays
    if (showImportDialog) {
        ImportDialog(
            viewModel = viewModel,
            onDismiss = { showImportDialog = false },
            initialType = importType
        )
    }

    // Inspect detailed summary dialog
    selectedEntryDetail?.let { entry ->
        EntryDetailDialog(
            entry = entry,
            onDismiss = { selectedEntryDetail = null },
            onUpdateSRS = { wasSuccess ->
                viewModel.reviewEntry(entry, wasSuccess)
            },
            onDelete = {
                viewModel.deleteEntry(entry)
                selectedEntryDetail = null
            },
            onToggleFavorite = {
                viewModel.toggleFavorite(entry)
            }
        )
    }
}

/**
 * Tab 1: Dashboard with Search & Tags list
 */
@Composable
fun DashboardTab(
    viewModel: BrainViewModel,
    onShowImportDialog: (String) -> Unit,
    onEntryClick: (BrainEntry) -> Unit
) {
    val entries by viewModel.allEntries.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    var selectedFilterTag by remember { mutableStateOf("All") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Personalized Greeting
        val greeting = remember {
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            when (hour) {
                in 0..11 -> "Good Morning"
                in 12..16 -> "Good Afternoon"
                else -> "Good Evening"
            }
        }
        val displayDate = remember {
            SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date())
        }

        Text(
            text = displayDate,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "$greeting!",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Ready to boost your memory today?",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )

        Spacer(Modifier.height(20.dp))

        // Quick Access Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val quickTypes = listOf("TEXT" to "Note", "PDF" to "PDF", "YOUTUBE" to "Video", "VOICE" to "Audio")
            quickTypes.forEach { (type, label) ->
                Button(
                    onClick = { onShowImportDialog(type) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Text(label, fontSize = 10.sp)
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Statistics Row
        val totalNotes = entries.size
        val totalCards = entries.sumOf { it.flashcards.size }
        val streakValue = remember(entries) {
            // Simple streak logic: check if there are entries in consecutive days
            // For now, let's just count days with at least one entry
            entries.groupBy {
                val sdf = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
                sdf.format(Date(it.createdAt))
            }.size
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatsCard(title = "Notes", value = "$totalNotes", modifier = Modifier.weight(1f))
            StatsCard(title = "Cards", value = "$totalCards", modifier = Modifier.weight(1f))
            KnowledgeStreak(streak = streakValue, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(14.dp))

        // Natural language study search
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            placeholder = {
                Text(
                    text = "Find formula, YouTube or PDF notes...",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search notes query",
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear search query",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.3f),
                focusedLabelColor = MaterialTheme.colorScheme.primary
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dashboard_search_input"),
            singleLine = true
        )

        Spacer(Modifier.height(14.dp))

        // Horizontal tag row categories
        val tagsSet = remember(entries) {
            val list = mutableListOf("All", "⭐ Favorites")
            entries.forEach { entry ->
                if (entry.tags.isNotBlank()) {
                    entry.tags.split(",").forEach {
                        val cleaned = it.trim()
                        if (cleaned.isNotBlank() && !list.contains(cleaned)) {
                            list.add(cleaned)
                        }
                    }
                }
            }
            list
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tagsSet.take(8).forEach { tag ->
                val isSelected = tag == selectedFilterTag
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surface
                        )
                        .border(
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) Color.Transparent else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { selectedFilterTag = tag }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tag,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Notes List representation
        val filteredEntries = remember(entries, selectedFilterTag) {
            when (selectedFilterTag) {
                "All" -> entries
                "⭐ Favorites" -> entries.filter { it.isFavorite }
                else -> entries.filter { it.tags.contains(selectedFilterTag, ignoreCase = true) }
            }
        }

        if (filteredEntries.isEmpty()) {
            // Empty state helper as required under layout guidelines
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(32.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🧠", fontSize = 28.sp)
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Your Second Brain is ready!",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Import raw text, YouTube links, mock voice notes, or textbooks. The AI assistant will organize and format your knowledge base instantly.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("entries_lazy_column"),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(filteredEntries, key = { it.id }) { entry ->
                    AnimatedVisibility(
                        visible = true,
                        enter = androidx.compose.animation.fadeIn() + androidx.compose.animation.expandVertically()
                    ) {
                        EntryShelfCard(
                            entry = entry,
                            onClick = { onEntryClick(entry) },
                            onFavoriteToggle = { viewModel.toggleFavorite(entry) }
                        )
                    }
                }
            }
        }
    }
}
@Composable
fun StatsCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(text = title, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun KnowledgeStreak(streak: Int, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "$streak",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(2.dp))
                Text(text = "🔥", fontSize = 14.sp)
            }
            Text(
                text = "Streak",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun EntryShelfCard(
    entry: BrainEntry,
    onClick: () -> Unit,
    onFavoriteToggle: () -> Unit
) {
    val dateString = remember(entry.createdAt) {
        val sdf = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
        sdf.format(Date(entry.createdAt))
    }

    val typeTagSymbol = when (entry.type) {
        "PDF" -> "📄 Document"
        "YOUTUBE" -> "🎥 YouTube Video"
        "IMAGE" -> "🖼️ Screenshot"
        "VOICE" -> "🎙️ Voice transcription"
        else -> "📝 Notes"
    }

    val typeColor = when (entry.type) {
        "PDF" -> Color(0xFFEF4444)
        "YOUTUBE" -> Color(0xFFFF0000)
        "IMAGE" -> Color(0xFF3B82F6)
        "VOICE" -> Color(0xFF8B5CF6)
        else -> Color(0xFF10B981)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .shadow(4.dp, RoundedCornerShape(24.dp))
            .testTag("entry_card_${entry.id}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header: Type tag + datetime stamp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(typeColor.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = typeTagSymbol,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = typeColor
                        )
                    }
                    if (entry.intervalDays > 1) {
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "🔁 SRS Step ${entry.repetitionCount}",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = dateString,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = { onFavoriteToggle() },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Toggle Favorite",
                            tint = if (entry.isFavorite) Color(0xFFFFB300) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Title
            Text(
                text = entry.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                fontFamily = FontFamily.SansSerif,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(4.dp))

            // Fragment excerpt / executive summary snippet
            Text(
                text = if (entry.summary.isNotBlank()) entry.summary else entry.rawContent,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 15.sp
            )

            Spacer(Modifier.height(8.dp))

            // Sub-footer tag pills list
            if (entry.tags.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    entry.tags.split(",").take(3).forEach { tag ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "#${tag.trim()}",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Tab 2: Ask Notes Chatroom - RAG AI bot
 */
@Composable
fun AskNotesTab(viewModel: BrainViewModel) {
    val messages by viewModel.chatMessages.collectAsState()
    val isChatLoading by viewModel.isChatLoading.collectAsState()
    var userMessageText by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(modifier = Modifier.fillMaxSize()) {
        // Chat history list scroll views
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp)
                .testTag("chat_messages_column"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.Face, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "Ask anything about your notes",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Your SecondBrain index is active",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                        
                        Spacer(Modifier.height(32.dp))
                        
                        Text(
                            text = "Try these:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(8.dp))
                        
                        val examples = listOf(
                            "What are my key formulas?",
                            "Summarize my recent physics notes",
                            "Quiz me on organic chemistry",
                            "Explain the concept of entropy"
                        )
                        examples.forEach { example ->
                            Card(
                                onClick = { 
                                    userMessageText = example
                                    viewModel.askNotes(example)
                                    userMessageText = ""
                                },
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                            ) {
                                Text(
                                    text = example,
                                    modifier = Modifier.padding(12.dp),
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { message ->
                ChatBubble(message = message)
            }

            if (isChatLoading) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("💡 Asking SecondBrain Database Index...", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        // Input control console
        Surface(
            tonalElevation = 6.dp,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = userMessageText,
                    onValueChange = { userMessageText = it },
                    placeholder = {
                        Text(
                            text = "Analyze my notes for formulas, formulas sheet...",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_text_field"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                    ),
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (userMessageText.isNotBlank()) {
                                viewModel.askNotes(userMessageText)
                                userMessageText = ""
                                keyboardController?.hide()
                            }
                        }
                    )
                )

                Spacer(Modifier.width(8.dp))

                IconButton(
                    onClick = {
                        if (userMessageText.isNotBlank()) {
                            viewModel.askNotes(userMessageText)
                            userMessageText = ""
                            keyboardController?.hide()
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .background(MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(12.dp))
                        .testTag("chat_send_button"),
                    colors = androidx.compose.material3.IconButtonDefaults.iconButtonColors(
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Send Message to robot"
                    )
                }
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    val alignRight = message.isUser
    val bubbleColor = if (alignRight) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surface
    }

    val bubbleTextColor = if (alignRight) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    val bubbleShape = if (alignRight) {
        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 2.dp)
    } else {
        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 2.dp, bottomEnd = 16.dp)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (alignRight) Arrangement.End else Arrangement.Start
    ) {
        Card(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .shadow(1.dp, bubbleShape),
            shape = bubbleShape,
            colors = CardDefaults.cardColors(containerColor = bubbleColor)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = if (alignRight) "You" else "SecondBrain Bot",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = bubbleTextColor.copy(alpha = 0.6f)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = message.content,
                    fontSize = 12.sp,
                    color = bubbleTextColor,
                    lineHeight = 17.sp
                )
            }
        }
    }
}

/**
 * Tab 3: Spaced Repetition Revision / Flashcards Practise console
 */
@Composable
fun ReviseTab(viewModel: BrainViewModel) {
    val dueEntries by viewModel.dueEntries.collectAsState()
    var currentEntryIndex by remember { mutableIntStateOf(0) }
    var currentFCIndex by remember { mutableIntStateOf(0) }
    var showAnswer by remember { mutableStateOf(false) }

    // Reset counters when elements lists size changes in DB
    LaunchedEffect(dueEntries.size) {
        currentEntryIndex = 0
        currentFCIndex = 0
        showAnswer = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        // Revision overview stats
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Review Cards Shelf",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Revision intervals calculated using Spaced Repetition (SM2)",
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "${dueEntries.size} Due Today",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        if (dueEntries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🎉", fontSize = 48.sp)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Your Brain is Up-to-Date!",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Excellent student routine! No lecture materials are currently due for spaced repetition review.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.widthIn(max = 240.dp),
                        lineHeight = 16.sp
                    )
                }
            }
        } else {
            val entry = dueEntries.getOrNull(currentEntryIndex)
            if (entry == null || entry.flashcards.isEmpty()) {
                // This note has no flashcards or index boundary exceeded. Complete revision step!
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📝", fontSize = 36.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Revise entry: \"${entry?.title ?: "Complete"}\"",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "This content requires a conceptual refresh. Read through raw materials or check detail summary.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.widthIn(max = 240.dp)
                        )
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(
                                onClick = {
                                    entry?.let { viewModel.reviewEntry(it, false) }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("srs_fail_button")
                            ) {
                                Text("I Forgot It", fontSize = 11.sp)
                            }
                            Button(
                                onClick = {
                                    entry?.let { viewModel.reviewEntry(it, true) }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("srs_success_button")
                            ) {
                                Text("I Mastered It!", fontSize = 11.sp)
                            }
                        }
                    }
                }
            } else {
                val card = entry.flashcards.getOrNull(currentFCIndex)
                if (card != null) {
                    // Flashcards practicing module in full force!
                    Text(
                        text = "Studying: ${entry.title}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = "Flashcard ${currentFCIndex + 1} of ${entry.flashcards.size}",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                    )

                    Spacer(Modifier.height(10.dp))

                    // Card Swiper visual with 3D Flip simulation
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clickable { showAnswer = !showAnswer }
                            .shadow(4.dp, RoundedCornerShape(20.dp))
                            .animateContentSize()
                            .testTag("flashcard_render_card"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (showAnswer) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                        ),
                        border = BorderStroke(
                            2.dp,
                            if (showAnswer) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                        )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = if (showAnswer) "✨ ANSWER" else "💡 QUESTION",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (showAnswer) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                    letterSpacing = 1.sp
                                )
                                Spacer(Modifier.height(16.dp))
                                Text(
                                    text = if (showAnswer) card.answer else card.question,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 22.sp
                                )
                                Spacer(Modifier.height(24.dp))
                                Text(
                                    text = if (showAnswer) "(Tap to see question)" else "(Tap to flip card and reveal answer)",
                                    fontSize = 9.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    // Buttons console for SRS
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (showAnswer) {
                            Button(
                                onClick = {
                                    if (currentFCIndex + 1 < entry.flashcards.size) {
                                        currentFCIndex++
                                        showAnswer = false
                                    } else {
                                        // Completed all flashcards for this note! Treat as correct
                                        viewModel.reviewEntry(entry, true)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("fc_answer_correct_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Text("Check / Correct", fontSize = 12.sp)
                            }

                            OutlinedButton(
                                onClick = {
                                    if (currentFCIndex + 1 < entry.flashcards.size) {
                                        currentFCIndex++
                                        showAnswer = false
                                    } else {
                                        // Completed but struggled: treat as incorrect review step
                                        viewModel.reviewEntry(entry, false)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("fc_answer_failed_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.tertiary)
                            ) {
                                Text("Struggled / Reset", fontSize = 12.sp)
                            }
                        } else {
                            Button(
                                onClick = { showAnswer = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("fc_reveal_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Reveal Answer", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Capture / Ingestion dialog helping upload notes, YouTube videos, OCR screenshots, voice transcripts, or raw textbook texts
 */
@Composable
fun ImportDialog(
    viewModel: BrainViewModel,
    onDismiss: () -> Unit,
    initialType: String = "TEXT"
) {
    var title by remember { mutableStateOf("") }
    var rawContent by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(initialType) } // TEXT, PDF, YOUTUBE, IMAGE, VOICE
    var sourceUrl by remember { mutableStateOf("") }
    
    // Voice Recorder simulator states
    var isRecordingSimulated by remember { mutableStateOf(false) }
    var simulatedRecordSeconds by remember { mutableStateOf(0) }
    
    // Base64 simulation state for OCR screenshots
    var simulatedBase64Image by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(isRecordingSimulated) {
        if (isRecordingSimulated) {
            simulatedRecordSeconds = 0
            while (isRecordingSimulated) {
                kotlinx.coroutines.delay(1000)
                simulatedRecordSeconds++
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.85f)
                .shadow(16.dp, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Top
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ingest Material Hub",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_import_dialog")) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close Dialog")
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Selector tabs for types (Asymmetric buttons)
                Text(
                    text = "SELECT INGESTION ENGINE:",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val types = listOf("TEXT" to "📝 Note", "PDF" to "📄 PDF", "YOUTUBE" to "🎥 YouTube", "IMAGE" to "🖼️ Screenshot", "VOICE" to "🎙️ Audio")
                    types.forEach { (typeKey, label) ->
                        val isSelected = selectedType == typeKey
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                    else MaterialTheme.colorScheme.surface
                                )
                                .border(
                                    border = BorderStroke(
                                        width = 1.5.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    selectedType = typeKey
                                    // Reset simulations
                                    isRecordingSimulated = false
                                    simulatedBase64Image = null
                                    if (typeKey == "IMAGE") {
                                        rawContent = "Double Slit Experiment results. Formulas: \u03bb = x * d / L and bright bands spacing."
                                        title = "Double Slit Wave Equation Screen"
                                    } else if (typeKey == "YOUTUBE") {
                                        title = "Advanced Mechanical Engineering lectures"
                                        rawContent = "YouTube Video note on Fluid Dynamics stream vectors. Calculating Bernoulli's static pressure loss."
                                    } else if (typeKey == "VOICE") {
                                        title = "Audio Note: Mechanical thermodynamics"
                                        rawContent = "Audio dictation summary on entropy formulas. Delta S equals Delta Q revised under isolated boundaries."
                                    } else {
                                        title = ""
                                        rawContent = ""
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                // Title input field
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Material Topic / Title", fontSize = 12.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("import_topic_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary
                    )
                )

                Spacer(Modifier.height(14.dp))

                // Type-specific simulation components
                when (selectedType) {
                    "YOUTUBE" -> {
                        OutlinedTextField(
                            value = sourceUrl,
                            onValueChange = { sourceUrl = it },
                            label = { Text("https://www.youtube.com/watch?v=...", fontSize = 12.sp) },
                            placeholder = { Text("Paste YouTube reference link here") },
                            modifier = Modifier.fillMaxWidth().testTag("yt_link_input"),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                    "IMAGE" -> {
                        // Multimodal Screenshot upload simulator
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("📸 [Screenshot OCR Selected]", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Simulating formula screenshot: \"Double slit optics math sheet\"",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Button(
                                        onClick = {
                                            // Simulated JPEG base64 for testing API parameters
                                            simulatedBase64Image = "R0lGODlhAQABAIAAAAAAAP///yH5BAEAAAAALAAAAAABAAEAAAIBRAA7"
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), contentColor = MaterialTheme.colorScheme.primary)
                                    ) {
                                        Text(
                                            text = if (simulatedBase64Image != null) "✓ Base64 Frame Bound Successfully" else "Bind Test Screenshot Frame",
                                            fontSize = 9.sp
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                    "VOICE" -> {
                        // Dictation mic simulation
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    if (isRecordingSimulated) {
                                        Text(
                                            text = "🎙️ RECORDING ACTIVE: $simulatedRecordSeconds seconds elapsed",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Red
                                        )
                                        Spacer(Modifier.height(12.dp))
                                        Button(
                                            onClick = { isRecordingSimulated = false },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                                        ) {
                                            Text("Finish Dictation and Transcribe", fontSize = 10.sp)
                                        }
                                    } else {
                                        Text("🎙️ Voice Dictator Engine", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.height(12.dp))
                                        Button(
                                            onClick = { isRecordingSimulated = true },
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Start Study Voice Note Dictation", fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                }

                // Ingress description / text content input
                OutlinedTextField(
                    value = rawContent,
                    onValueChange = { rawContent = it },
                    label = { Text("Body notes/Transcribed content or textbook excerpt", fontSize = 12.sp) },
                    placeholder = { Text("Describe details or drop formulas and concepts...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .testTag("import_raw_content_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary
                    )
                )

                Spacer(Modifier.height(24.dp))

                // Submit panel
                Button(
                    onClick = {
                        if (title.isNotBlank() && rawContent.isNotBlank()) {
                            viewModel.addBrainEntry(
                                title = title,
                                rawContent = rawContent,
                                type = selectedType,
                                base64Image = simulatedBase64Image,
                                sourceUrl = if (sourceUrl.isNotBlank()) sourceUrl else null,
                                onSuccess = {
                                    onDismiss()
                                }
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("submit_import_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text("Initiate SecondBrain API Synapse ✓", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/**
 * Full detail view overlay dialog showing Raw text, summaries, formulas bulletins and PRACTICE flashcards
 */
@Composable
fun FocusTimer() {
    var timeElapsed by remember { mutableIntStateOf(0) }
    var isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning) {
        if (isRunning) {
            while (true) {
                kotlinx.coroutines.delay(1000)
                timeElapsed++
            }
        }
    }

    val minutes = timeElapsed / 60
    val seconds = timeElapsed % 60
    val formattedTime = String.format("%02d:%02d", minutes, seconds)

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Focus Study Session", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(16.dp))
        Text(
            text = formattedTime,
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(onClick = { isRunning = !isRunning }) {
                Text(if (isRunning) "Pause" else "Start Study")
            }
            OutlinedButton(onClick = { timeElapsed = 0; isRunning = false }) {
                Text("Reset")
            }
        }
    }
}

@Composable
fun EntryDetailDialog(
    entry: BrainEntry,
    onDismiss: () -> Unit,
    onUpdateSRS: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    var detailTabId by remember { mutableIntStateOf(0) } // 0: summary, 1: extracted points, 2: cards, 3: raw text
    var simulatedCardCorrect by remember { mutableStateOf<Boolean?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.85f)
                .shadow(16.dp, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Category: ${entry.type}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val context = LocalContext.current
                        IconButton(onClick = {
                            val shareIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, entry.title)
                                putExtra(Intent.EXTRA_TEXT, "${entry.title}\n\n${entry.rawContent}")
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share note"))
                        }) {
                            Icon(imageVector = Icons.Default.Share, contentDescription = "Share", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Favorite",
                                tint = if (entry.isFavorite) Color(0xFFFFB300) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f)
                            )
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_detail_dialog")) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close detailed panel")
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Detail tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val tabsList = listOf("AI Summary", "Key Points", "Flashcards", "Raw Note", "Focus")
                    tabsList.forEachIndexed { idx, title ->
                        val isSelected = (detailTabId == idx)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surface
                                )
                                .clickable { detailTabId = idx }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = title,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Detailed modules content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    when (detailTabId) {
                        0 -> {
                            // AI summary
                            Text(
                                text = "EXECUTIVE SUMMARY",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = entry.summary.ifBlank { "No summary generated. Edit entry or trigger AI evaluation." },
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        1 -> {
                            // Extracted points
                            Text(
                                text = "CORE KEY CONCEPTS & FORMULAS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp
                            )
                            Spacer(Modifier.height(10.dp))
                            
                            val points = entry.extractedPoints.split("\n").filter { it.isNotBlank() }
                            if (points.isEmpty()) {
                                Text("No key formulas extracted.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            } else {
                                points.forEach { point ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text("⚡", fontSize = 12.sp, modifier = Modifier.padding(top = 1.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = point,
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                        2 -> {
                            // Flashcards practice loop
                            Text(
                                text = "AUTO-GENERATED PRACTICE QUESTIONS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp
                            )
                            Spacer(Modifier.height(12.dp))

                            if (entry.flashcards.isEmpty()) {
                                Text(
                                    text = "No questions generated yet.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            } else {
                                entry.flashcards.forEachIndexed { i, fc ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = "Q${i + 1}: ${fc.question}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .border(BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)), RoundedCornerShape(8.dp))
                                                    .background(MaterialTheme.colorScheme.background)
                                                    .padding(10.dp)
                                            ) {
                                                Text(
                                                    text = "Ans: ${fc.answer}",
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        3 -> {
                            // Raw text representation
                            Text(
                                text = "RAW NOTES COLLECTED",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp
                            )
                            Spacer(Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = entry.rawContent,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                        4 -> { FocusTimer() }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Bottom actions console (delete + mark studied)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(44.dp)
                            .background(MaterialTheme.colorScheme.error.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                            .testTag("delete_detail_entry")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete entry from DB",
                            tint = Color.Red
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                onUpdateSRS(false)
                                simulatedCardCorrect = false
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("detail_srs_struggled_button")
                        ) {
                            Text(
                                text = if (simulatedCardCorrect == false) "Struggled (Saved)" else "Struggled Revisit",
                                fontSize = 10.sp
                            )
                        }

                        Button(
                            onClick = {
                                onUpdateSRS(true)
                                simulatedCardCorrect = true
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("detail_srs_known_button")
                        ) {
                            Text(
                                text = if (simulatedCardCorrect == true) "Mastered! (Saved)" else "Understand Card ✓",
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
