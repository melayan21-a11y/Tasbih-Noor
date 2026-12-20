package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AthkarRepository
import com.example.data.model.AthkarType
import com.example.data.model.DhikrItem
import com.example.data.model.DhikrPlaylistStep
import com.example.ui.components.AiPlaylistBuilderDialog
import com.example.ui.components.PhotoScanDhikrDialog
import com.example.ui.components.SacredGlassCard
import com.example.ui.components.SanctuaryAtmosphericBackdrop
import com.example.ui.components.SanctuaryScreenHeader
import com.example.ui.components.TafakkurReflectionDialog
import com.example.ui.components.sacredGlassStroke
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.ArabicCalligraphyFontFamily
import com.example.ui.theme.EditorialSerifFontFamily
import com.example.ui.theme.LocalTasbihPalette
import com.example.ui.viewmodel.TasbihViewModel

@Composable
fun DhikrLibraryScreen(
    viewModel: TasbihViewModel,
    onDhikrSelected: (DhikrItem) -> Unit,
    onOpenAthkarReader: (AthkarType) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val palette = LocalTasbihPalette.current
    val allDhikrs by viewModel.allDhikrs.collectAsState()
    val allPlaylists by viewModel.allPlaylists.collectAsState()
    val activePlaylist by viewModel.activePlaylist.collectAsState()
    val selectedDhikr by viewModel.selectedDhikr.collectAsState()
    val playlistGenState by viewModel.playlistGeneratorState.collectAsState()
    val scanDhikrState by viewModel.scanDhikrState.collectAsState()
    val reflectionState by viewModel.reflectionState.collectAsState()

    val isNightMode = palette.isDark
    val headingColor = if (isNightMode) palette.accentLight else palette.textPrimary

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var showAiPlaylistDialog by remember { mutableStateOf(false) }
    var showPhotoScanDialog by remember { mutableStateOf(false) }
    var reflectedItem by remember { mutableStateOf<DhikrItem?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            showPhotoScanDialog = true
            viewModel.scanDhikrFromUri(uri)
        }
    }

    val categories = listOf("All", "After Salah", "Daily", "Forgiveness", "Quranic", "Custom")

    val filteredList = allDhikrs.distinctBy { it.transliteration.trim().lowercase() }.filter { item ->
        val matchesCategory = if (selectedCategory == "All") {
            true
        } else if (selectedCategory == "Custom") {
            item.isCustom
        } else {
            item.category.equals(selectedCategory, ignoreCase = true)
        }

        val matchesSearch = if (searchQuery.isBlank()) {
            true
        } else {
            item.transliteration.contains(searchQuery, ignoreCase = true) ||
                item.englishTranslation.contains(searchQuery, ignoreCase = true) ||
                item.arabicText.contains(searchQuery)
        }

        matchesCategory && matchesSearch
    }

    Box(modifier = modifier.fillMaxSize()) {
        SanctuaryAtmosphericBackdrop(palette = palette)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Clean Dedicated Adhkar Header
            item {
                SanctuaryScreenHeader(
                    title = "Adhkar Sanctuary",
                    subtitle = "Sunnah protection booklets, guided bead chains & AI reflections",
                    palette = palette,
                    badgeText = "Gemini AI"
                )
            }

            // 2. Illuminated Sunnah Booklets Trio (Morning, Evening, Sleep)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdhkarBookletTile(
                            title = "Morning",
                            arabicTitle = "أَذْكَارُ الصَّبَاحِ",
                            duaCount = AthkarRepository.morningAthkar.size,
                            icon = Icons.Default.WbTwilight,
                            palette = palette,
                            emphasized = true,
                            onClick = { onOpenAthkarReader(AthkarType.MORNING) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("morning_adhkar_booklet_card")
                        )
                        AdhkarBookletTile(
                            title = "Evening",
                            arabicTitle = "أَذْكَارُ الْمَسَاءِ",
                            duaCount = AthkarRepository.eveningAthkar.size,
                            icon = Icons.Default.NightsStay,
                            palette = palette,
                            emphasized = false,
                            onClick = { onOpenAthkarReader(AthkarType.EVENING) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("evening_adhkar_booklet_card")
                        )
                    }

                    // Sleep Adhkar Wide Sanctuary Booklet
                    SacredGlassCard(
                        palette = palette,
                        cornerRadius = 20.dp,
                        onClick = { onOpenAthkarReader(AthkarType.SLEEP) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sleep_adhkar_booklet_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = palette.primaryContainer,
                                    border = sacredGlassStroke(palette, emphasized = true),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Bedtime,
                                            contentDescription = "Sleep Adhkar",
                                            tint = palette.accent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "Sleep Adhkar",
                                            fontFamily = EditorialSerifFontFamily,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = headingColor
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "أَذْكَارُ النَّوْمِ",
                                            fontFamily = ArabicCalligraphyFontFamily,
                                            fontSize = 16.sp,
                                            color = if (isNightMode) palette.textPrimary else palette.accent
                                        )
                                    }
                                    Text(
                                        text = "Ayat al-Kursi, Three Quls & Tasbih Fatimah",
                                        fontSize = 11.5.sp,
                                        color = palette.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = palette.primaryContainer
                            ) {
                                Text(
                                    text = "${AthkarRepository.sleepAthkar.size} Duas",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = headingColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 3. Gemini 4 Hydrogen AI Studio (Moment Builder + Photo-to-Dhikr)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SacredGlassCard(
                        palette = palette,
                        emphasized = true,
                        cornerRadius = 18.dp,
                        onClick = { showAiPlaylistDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_playlist_builder_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = palette.accent.copy(alpha = 0.16f),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Psychology,
                                        contentDescription = "Dhikr for This Moment",
                                        tint = palette.accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Moment Builder",
                                    fontFamily = EditorialSerifFontFamily,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = headingColor
                                )
                                Text(
                                    text = "AI Playlist by Mood",
                                    fontSize = 10.5.sp,
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    SacredGlassCard(
                        palette = palette,
                        cornerRadius = 18.dp,
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("photo_scan_dhikr_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = palette.accent.copy(alpha = 0.14f),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.CameraAlt,
                                        contentDescription = "Scan Dua Photo",
                                        tint = palette.accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Photo to Dhikr",
                                    fontFamily = EditorialSerifFontFamily,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = headingColor
                                )
                                Text(
                                    text = "Scan Book / Plaque",
                                    fontSize = 10.5.sp,
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // 4. After-Salah Prophetic Chain (33-33-33-1 Bead Timeline)
            item {
                val isSalahSetMode by viewModel.isSalahSetMode.collectAsState()
                val salahSetStage by viewModel.salahSetStage.collectAsState()

                SacredGlassCard(
                    palette = palette,
                    emphasized = isSalahSetMode,
                    cornerRadius = 22.dp,
                    onClick = {
                        viewModel.startSalahSetMode()
                        val subhanAllah = allDhikrs.find { it.id == 1L || it.transliteration.contains("SubhanAllah", ignoreCase = true) } ?: allDhikrs.firstOrNull()
                        if (subhanAllah != null) {
                            onDhikrSelected(subhanAllah)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("salah_set_library_card")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = palette.primaryContainer,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Layers,
                                            contentDescription = null,
                                            tint = palette.accent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "After-Salah Tasbih Set",
                                        fontFamily = EditorialSerifFontFamily,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = headingColor
                                    )
                                    Text(
                                        text = "Prophetic 100 Praises Chain • Sunnah",
                                        fontSize = 11.sp,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSalahSetMode) palette.accent else palette.surfaceVariant
                            ) {
                                Text(
                                    text = if (isSalahSetMode) "ACTIVE" else "100 TOTAL",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSalahSetMode) palette.onPrimaryColor else headingColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Connected Bead Chain Timeline
                        val chainLabels = listOf(
                            "33 SubhanAllah",
                            "33 Alhamdulillah",
                            "33 Allahu Akbar",
                            "1 Seal"
                        )
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .padding(horizontal = 24.dp)
                            ) {
                                val y = size.height / 2f
                                drawLine(
                                    brush = Brush.horizontalGradient(
                                        listOf(palette.accent.copy(alpha = 0.55f), palette.accentLight.copy(alpha = 0.7f))
                                    ),
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = 1.4.dp.toPx()
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                chainLabels.forEachIndexed { idx, label ->
                                    val activeStep = isSalahSetMode && salahSetStage.stepIndex == idx + 1
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Surface(
                                            shape = CircleShape,
                                            color = if (activeStep) palette.accent else palette.surface,
                                            border = sacredGlassStroke(palette, emphasized = activeStep),
                                            modifier = Modifier.size(10.dp)
                                        ) {}
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = label,
                                            fontSize = 10.sp,
                                            fontWeight = if (activeStep) FontWeight.Bold else FontWeight.Medium,
                                            color = if (activeStep) palette.accent else palette.textSecondary
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = {
                                viewModel.startSalahSetMode()
                                val subhanAllah = allDhikrs.find { it.id == 1L || it.transliteration.contains("SubhanAllah", ignoreCase = true) } ?: allDhikrs.firstOrNull()
                                if (subhanAllah != null) {
                                    onDhikrSelected(subhanAllah)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSalahSetMode) palette.accent else palette.primaryContainer,
                                contentColor = if (isSalahSetMode) palette.onPrimaryColor else headingColor
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                                .testTag("start_salah_set_library_button")
                        ) {
                            Text(
                                text = if (isSalahSetMode) "Continue Chained Recitation on Beads" else "Start Chained After-Salah Set (100)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 5. Guided Dhikr Playlists Shelf
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("playlists_section")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.QueueMusic,
                                contentDescription = "Guided Playlists",
                                tint = palette.accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Guided Dhikr Playlists",
                                fontFamily = EditorialSerifFontFamily,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = headingColor
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = palette.primaryContainer,
                            border = sacredGlassStroke(palette, emphasized = true),
                            modifier = Modifier
                                .clickable { showCreatePlaylistDialog = true }
                                .testTag("create_playlist_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "New Playlist",
                                    tint = headingColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "New Playlist",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = headingColor
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val otherPlaylists = allPlaylists.filter { it.id != 1L }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(otherPlaylists, key = { it.id }) { playlist ->
                            val isRunning = activePlaylist?.id == playlist.id
                            val steps = remember(playlist.stepsJson) { playlist.steps() }
                            SacredGlassCard(
                                palette = palette,
                                emphasized = isRunning,
                                cornerRadius = 18.dp,
                                onClick = {
                                    viewModel.startPlaylist(playlist)
                                    val first = allDhikrs.find { it.id == steps.firstOrNull()?.dhikrId } ?: allDhikrs.firstOrNull()
                                    if (first != null) onDhikrSelected(first)
                                },
                                modifier = Modifier
                                    .width(228.dp)
                                    .testTag("playlist_card_${playlist.id}")
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isRunning) palette.accent else palette.surfaceVariant
                                        ) {
                                            Text(
                                                text = if (isRunning) "ACTIVE" else "${playlist.totalCount()} Beads",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isRunning) palette.onPrimaryColor else headingColor,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                        if (!playlist.isBuiltIn) {
                                            IconButton(
                                                onClick = { viewModel.deletePlaylist(playlist) },
                                                modifier = Modifier.size(26.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Delete playlist",
                                                    tint = Color(0xFFE57373),
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = playlist.name,
                                        fontFamily = EditorialSerifFontFamily,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = headingColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = steps.joinToString(" • ") { "${it.targetCount}× ${it.transliteration.substringBefore(" ")}" },
                                        fontSize = 11.sp,
                                        color = palette.textSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = null,
                                            tint = palette.accent,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = if (isRunning) "Resume on Beads" else "Start Playlist (${steps.size} steps)",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.accent
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 6. Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search adhkar, virtues, translation...") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "Search")
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dhikr_search_field")
                )
            }

            // 7. Category Filter Chips
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(categories) { category ->
                        val isSelected = selectedCategory == category
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = category },
                            label = { Text(category) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.accent,
                                selectedLabelColor = palette.onPrimaryColor
                            ),
                            modifier = Modifier.testTag("category_chip_$category")
                        )
                    }
                }
            }

            // 8. Section Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedCategory == "All") "All Supplications" else "$selectedCategory Prayers",
                        fontFamily = EditorialSerifFontFamily,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = headingColor
                    )
                    Text(
                        text = "${filteredList.size} prayers",
                        fontSize = 12.sp,
                        color = palette.textSecondary
                    )
                }
            }

            // 9. Individual Dhikr Items
            items(filteredList, key = { it.id }) { item ->
                val isCurrentlyActive = (selectedDhikr?.id == item.id) || (selectedDhikr == null && item == allDhikrs.firstOrNull())
                DhikrCard(
                    item = item,
                    isActive = isCurrentlyActive,
                    palette = palette,
                    onSelect = {
                        viewModel.selectDhikr(item)
                        onDhikrSelected(item)
                    },
                    onReflect = {
                        reflectedItem = item
                        viewModel.reflectOnDhikr(
                            title = item.transliteration,
                            arabic = item.arabicText,
                            translation = item.englishTranslation,
                            reference = item.reference
                        )
                    },
                    onDelete = if (item.isCustom) {
                        { viewModel.deleteDhikr(item) }
                    } else null
                )
            }

            item {
                Spacer(modifier = Modifier.height(84.dp))
            }
        }

        // FAB to add Custom Dhikr
        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = palette.accent,
            contentColor = palette.onPrimaryColor,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 84.dp)
                .testTag("add_custom_dhikr_fab")
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Add Custom Dhikr")
        }

        if (showAddDialog) {
            AddCustomDhikrDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { arabic, transliteration, translation, target, category ->
                    viewModel.addCustomDhikr(arabic, transliteration, translation, target, category)
                    showAddDialog = false
                }
            )
        }

        if (showCreatePlaylistDialog) {
            CreatePlaylistDialog(
                availableDhikrs = allDhikrs.distinctBy { it.transliteration.trim().lowercase() },
                onDismiss = { showCreatePlaylistDialog = false },
                onSave = { name, steps ->
                    viewModel.createCustomPlaylist(name, "", steps)
                    showCreatePlaylistDialog = false
                }
            )
        }

        if (showAiPlaylistDialog) {
            AiPlaylistBuilderDialog(
                state = playlistGenState,
                palette = palette,
                onGenerate = { intention -> viewModel.generateGuidedPlaylist(intention) },
                onLaunch = { draft, save ->
                    viewModel.launchGeneratedPlaylist(draft, saveToLibrary = save)
                    viewModel.clearPlaylistGeneratorState()
                    showAiPlaylistDialog = false
                    allDhikrs.firstOrNull()?.let(onDhikrSelected)
                },
                onDismiss = {
                    viewModel.clearPlaylistGeneratorState()
                    showAiPlaylistDialog = false
                }
            )
        }

        if (showPhotoScanDialog) {
            PhotoScanDhikrDialog(
                state = scanDhikrState,
                palette = palette,
                onPickAnotherPhoto = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onSave = { draft, reciteNow ->
                    viewModel.saveScannedDhikr(draft, startReciting = reciteNow)
                    viewModel.clearScanDhikrState()
                    showPhotoScanDialog = false
                    if (reciteNow) {
                        allDhikrs.firstOrNull()?.let(onDhikrSelected)
                    }
                },
                onDismiss = {
                    viewModel.clearScanDhikrState()
                    showPhotoScanDialog = false
                }
            )
        }

        reflectedItem?.let { currentReflected ->
            TafakkurReflectionDialog(
                title = currentReflected.transliteration,
                arabic = currentReflected.arabicText,
                reflectionState = reflectionState,
                palette = palette,
                onRetry = {
                    viewModel.reflectOnDhikr(
                        title = currentReflected.transliteration,
                        arabic = currentReflected.arabicText,
                        translation = currentReflected.englishTranslation,
                        reference = currentReflected.reference
                    )
                },
                onDismiss = {
                    viewModel.clearReflection()
                    reflectedItem = null
                }
            )
        }
    }
}

@Composable
private fun AdhkarBookletTile(
    title: String,
    arabicTitle: String,
    duaCount: Int,
    icon: ImageVector,
    palette: AppThemeStyle,
    emphasized: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val headingColor = if (palette.isDark) palette.accentLight else palette.textPrimary
    SacredGlassCard(
        palette = palette,
        emphasized = emphasized,
        cornerRadius = 20.dp,
        onClick = onClick,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(13.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = palette.primaryContainer,
                    border = sacredGlassStroke(palette, emphasized = emphasized),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = "$title Adhkar",
                            tint = palette.accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = palette.surfaceVariant.copy(alpha = 0.85f)
                ) {
                    Text(
                        text = "$duaCount Duas",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = headingColor,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "$title Adhkar",
                fontFamily = EditorialSerifFontFamily,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = headingColor
            )
            Text(
                text = arabicTitle,
                fontFamily = ArabicCalligraphyFontFamily,
                fontSize = 16.sp,
                lineHeight = 23.sp,
                color = if (palette.isDark) palette.textPrimary else palette.accent
            )
        }
    }
}

@Composable
private fun DhikrCard(
    item: DhikrItem,
    isActive: Boolean,
    palette: AppThemeStyle,
    onSelect: () -> Unit,
    onReflect: () -> Unit,
    onDelete: (() -> Unit)?
) {
    val headingColor = if (palette.isDark) palette.accentLight else palette.textPrimary
    SacredGlassCard(
        palette = palette,
        emphasized = isActive,
        cornerRadius = 20.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dhikr_item_${item.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = palette.accent.copy(alpha = if (palette.isDark) 0.22f else 0.12f)
                    ) {
                        Text(
                            text = item.category,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (palette.isDark) palette.accentLight else palette.accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${item.defaultTarget}× Target",
                        fontSize = 11.sp,
                        color = palette.textSecondary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = palette.surfaceVariant.copy(alpha = 0.75f),
                        border = sacredGlassStroke(palette),
                        modifier = Modifier
                            .clickable(onClick = onReflect)
                            .testTag("reflect_dhikr_btn_${item.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Meaning & Tafakkur",
                                tint = palette.accent,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Reflect",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = headingColor
                            )
                        }
                    }

                    if (onDelete != null) {
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete custom dhikr",
                                tint = Color(0xFFE57373),
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = item.arabicText,
                fontFamily = ArabicCalligraphyFontFamily,
                fontSize = 24.sp,
                lineHeight = 36.sp,
                color = headingColor,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = item.transliteration,
                fontFamily = EditorialSerifFontFamily,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )

            Text(
                text = item.englishTranslation,
                fontSize = 12.sp,
                color = palette.textSecondary
            )

            if (item.virtues.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = palette.surfaceVariant.copy(alpha = 0.65f)
                ) {
                    Text(
                        text = item.virtues,
                        fontSize = 11.sp,
                        color = if (palette.isDark) palette.accentLight else palette.textPrimary,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onSelect,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isActive) palette.accent else palette.surfaceVariant,
                    contentColor = if (isActive) palette.onPrimaryColor else headingColor
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("select_dhikr_btn_${item.id}")
            ) {
                if (isActive) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Active",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Currently Reciting", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                } else {
                    Text("Select for Prayer Beads", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun AddCustomDhikrDialog(
    onDismiss: () -> Unit,
    onConfirm: (arabic: String, transliteration: String, translation: String, target: Int, category: String) -> Unit
) {
    var arabic by remember { mutableStateOf("") }
    var transliteration by remember { mutableStateOf("") }
    var translation by remember { mutableStateOf("") }
    var targetText by remember { mutableStateOf("33") }
    var category by remember { mutableStateOf("Custom") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Custom Dhikr / Dua", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = arabic,
                    onValueChange = { arabic = it },
                    label = { Text("Arabic Text (optional)") },
                    placeholder = { Text("e.g. رَبِّ زِدْنِي عِلْمًا") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = transliteration,
                    onValueChange = { transliteration = it },
                    label = { Text("Transliteration / Title *") },
                    placeholder = { Text("e.g. Rabbi zidni 'ilma") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = translation,
                    onValueChange = { translation = it },
                    label = { Text("English Translation") },
                    placeholder = { Text("e.g. My Lord, increase me in knowledge") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { targetText = it.filter { char -> char.isDigit() } },
                    label = { Text("Target Count (e.g. 33, 99, 100)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (transliteration.isNotBlank()) {
                        val target = targetText.toIntOrNull() ?: 33
                        onConfirm(arabic, transliteration, translation, target, category)
                    }
                },
                enabled = transliteration.isNotBlank()
            ) {
                Text("Save Dhikr")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun CreatePlaylistDialog(
    availableDhikrs: List<DhikrItem>,
    onDismiss: () -> Unit,
    onSave: (name: String, steps: List<DhikrPlaylistStep>) -> Unit
) {
    val palette = LocalTasbihPalette.current
    var playlistName by remember { mutableStateOf("") }
    val selectedSteps = remember { mutableStateListOf<DhikrPlaylistStep>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Dhikr Playlist", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 430.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = playlistName,
                    onValueChange = { playlistName = it },
                    label = { Text("Playlist Name *") },
                    placeholder = { Text("e.g. Friday Istighfar & Salawat") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("playlist_name_input")
                )

                Text(
                    text = "Sequence (${selectedSteps.size} steps • ${selectedSteps.sumOf { it.targetCount }} beads)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.accent
                )

                if (selectedSteps.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = palette.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Tap dhikrs below to build your chain.",
                            fontSize = 12.sp,
                            color = palette.textSecondary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                } else {
                    selectedSteps.forEachIndexed { idx, step ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = palette.primaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${idx + 1}. ${step.transliteration}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        listOf(11, 33, 99, 100).forEach { countOption ->
                                            val chosen = step.targetCount == countOption
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = if (chosen) palette.accent else palette.surface,
                                                modifier = Modifier.clickable {
                                                    selectedSteps[idx] = step.copy(targetCount = countOption)
                                                }
                                            ) {
                                                Text(
                                                    text = "${countOption}×",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (chosen) palette.onPrimaryColor else palette.textPrimary,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                if (idx > 0) {
                                    IconButton(
                                        onClick = {
                                            val item = selectedSteps.removeAt(idx)
                                            selectedSteps.add(idx - 1, item)
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.ArrowUpward, contentDescription = "Move Up", modifier = Modifier.size(15.dp))
                                    }
                                }
                                if (idx < selectedSteps.lastIndex) {
                                    IconButton(
                                        onClick = {
                                            val item = selectedSteps.removeAt(idx)
                                            selectedSteps.add(idx + 1, item)
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.ArrowDownward, contentDescription = "Move Down", modifier = Modifier.size(15.dp))
                                    }
                                }
                                IconButton(
                                    onClick = { selectedSteps.removeAt(idx) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove Step", tint = Color(0xFFE57373), modifier = Modifier.size(15.dp))
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()
                Text("Add Dhikr Step:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                availableDhikrs.forEach { dhikr ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = palette.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (selectedSteps.size < 8) {
                                    selectedSteps.add(
                                        DhikrPlaylistStep(
                                            dhikrId = dhikr.id,
                                            arabicText = dhikr.arabicText,
                                            transliteration = dhikr.transliteration,
                                            englishTranslation = dhikr.englishTranslation,
                                            targetCount = if (dhikr.defaultTarget > 0) dhikr.defaultTarget else 33
                                        )
                                    )
                                }
                            }
                            .testTag("playlist_add_dhikr_${dhikr.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = dhikr.transliteration,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "+ ${if (dhikr.defaultTarget > 0) dhikr.defaultTarget else 33}×",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.accent
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(playlistName, selectedSteps.toList()) },
                enabled = playlistName.isNotBlank() && selectedSteps.isNotEmpty(),
                modifier = Modifier.testTag("save_playlist_btn")
            ) {
                Text("Save Playlist")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
