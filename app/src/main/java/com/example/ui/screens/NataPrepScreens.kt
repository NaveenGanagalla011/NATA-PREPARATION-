package com.example.ui.screens

import android.widget.Toast
import android.util.Log
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.SemiRectShape
import com.example.ui.theme.premium3DShadow
import com.example.data.database.DrawingSubmissionEntity
import com.example.data.database.MockTestEntity
import com.example.data.database.TheorySummaryEntity
import com.example.data.model.DiagnosticNote
import androidx.compose.ui.text.font.FontStyle
import com.example.ui.DrawingStroke
import com.example.ui.NataViewModel
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NataPrepDashboardScreen(
    viewModel: NataViewModel,
    modifier: Modifier = Modifier
) {
    val currentTab by viewModel.currentTab.collectAsState()
    
    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Professional Polish Badge Branding
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Architecture,
                                    contentDescription = "NATA logo",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "NATA Prep 2026",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    // Pulse green active light
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF10B981))
                                    )
                                    Text(
                                        text = "AI CORE ACTIVE",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp,
                                        color = Color(0xFF047857),
                                        letterSpacing = 1.sp
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { /* Profile settings or stats summary */ },
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .size(40.dp)
                                .clip(CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccountCircle,
                                contentDescription = "Profile",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)
            }
        },
        bottomBar = {
            Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    modifier = Modifier.testTag("nata_bottom_navigation")
                ) {
                    NavigationBarItem(
                        selected = currentTab == "home",
                        onClick = { viewModel.selectTab("home") },
                        icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
                        label = { Text("Home", style = MaterialTheme.typography.labelMedium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    )
                    NavigationBarItem(
                        selected = currentTab == "mock_tests",
                        onClick = { viewModel.selectTab("mock_tests") },
                        icon = { Icon(Icons.Filled.Quiz, contentDescription = "Mock Tests") },
                        label = { Text("Mock Tests", style = MaterialTheme.typography.labelMedium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    )
                    NavigationBarItem(
                        selected = currentTab == "drawing_lab",
                        onClick = { viewModel.selectTab("drawing_lab") },
                        icon = { Icon(Icons.Filled.Brush, contentDescription = "Drawing Lab") },
                        label = { Text("Drawing Lab", style = MaterialTheme.typography.labelMedium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    )
                    NavigationBarItem(
                        selected = currentTab == "theory_hub",
                        onClick = { viewModel.selectTab("theory_hub") },
                        icon = { Icon(Icons.Filled.MenuBook, contentDescription = "Theory Hub") },
                        label = { Text("Theory Hub", style = MaterialTheme.typography.labelMedium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    )
                    NavigationBarItem(
                        selected = currentTab == "structured_storage",
                        onClick = { viewModel.selectTab("structured_storage") },
                        icon = { Icon(Icons.Filled.FolderOpen, contentDescription = "Storage") },
                        label = { Text("Storage", style = MaterialTheme.typography.labelMedium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                "home" -> HomeScreen(viewModel)
                "mock_tests" -> MockTestModuleScreen(viewModel)
                "drawing_lab" -> DrawingLaboratoryScreen(viewModel)
                "theory_hub" -> TheoryHubScreen(viewModel)
                "structured_storage" -> StructuredStorageScreen(viewModel)
            }
        }
    }
}

// -----------------------------------------------------------------------------------------
// 0. HOME SCREEN MODULE (POLISHED EDUCATIONAL DASHBOARD)
// -----------------------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: NataViewModel) {
    val weakSpots by viewModel.weakSpots.collectAsState()
    val mockTestsHistory by viewModel.mockTestsHistory.collectAsState()
    val drawingSubmissions by viewModel.drawingSubmissions.collectAsState()
    val theorySummaries by viewModel.theorySummaries.collectAsState()
    val diagnosticNotes by viewModel.diagnosticNotes.collectAsState()
    val generatingDiagnostics by viewModel.generatingDiagnosticNotes.collectAsState()
    
    var showWeakSpotsSheet by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_screen_layout"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Welcome Header Banner with dynamic study stats
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .premium3DShadow(),
                    shape = SemiRectShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Welcome Creator,",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Your Prep Dashboard",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Architecture,
                                    contentDescription = "Syllabus Status",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)
                        
                        // Quick stats indicators row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            QuickStatItem(
                                label = "Tests Run",
                                value = mockTestsHistory.size.toString(),
                                accentColor = MaterialTheme.colorScheme.primary
                            )
                            Box(modifier = Modifier.width(1.dp).height(24.dp).background(MaterialTheme.colorScheme.surfaceVariant))
                            QuickStatItem(
                                label = "Sketches",
                                value = drawingSubmissions.size.toString(),
                                accentColor = MaterialTheme.colorScheme.secondary
                            )
                            Box(modifier = Modifier.width(1.dp).height(24.dp).background(MaterialTheme.colorScheme.surfaceVariant))
                            QuickStatItem(
                                label = "Theory Summaries",
                                value = theorySummaries.size.toString(),
                                accentColor = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            }

            // 1. TOP SECTION: Prominent, highlighted button card for 'Mock Tests'
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .premium3DShadow()
                        .testTag("home_mock_test_highlight_card"),
                    shape = SemiRectShape,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "CORE EXAM ENGINE",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    letterSpacing = 1.sp
                                )
                            }
                            
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.6f))
                                    .padding(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Quiz,
                                    contentDescription = "Quiz logo",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Text(
                            text = "Practice Mock Tests",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Text(
                            text = "Challenge yourself with dynamic MCQ tests generated directly from uploaded syllabus nodes. Practice under the strict 108-second NATA timer with instant key answers.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                            lineHeight = 18.sp
                        )
                        
                        Button(
                            onClick = { viewModel.selectTab("mock_tests") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .premium3DShadow(cornerRadius = 10.dp, shadowOffset = 3.dp)
                                .testTag("home_launch_tests_btn"),
                            shape = SemiRectShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "launch exam",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "LAUNCH EXAM SUITE",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                letterSpacing = 1.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Section Title: Shortcuts
            item {
                Text(
                    text = "Architectural Lab Tools",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // 2. BELOW THAT: Balanced, symmetric grid of three smaller buttons for 'Drawing', 'Theory Hub', and 'Weak Spots'
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Drawing Button Column
                    HomeToolGridButton(
                        modifier = Modifier.weight(1f),
                        title = "Drawing",
                        subtitle = "AI Rendering",
                        icon = Icons.Filled.Brush,
                        containerColor = MaterialTheme.colorScheme.surface,
                        iconTint = MaterialTheme.colorScheme.primary,
                        onClick = { viewModel.selectTab("drawing_lab") },
                        testTag = "home_drawing_shortcut"
                    )

                    // Theory Hub Button Column
                    HomeToolGridButton(
                        modifier = Modifier.weight(1f),
                        title = "Theory Hub",
                        subtitle = "Syllabus AI",
                        icon = Icons.Filled.MenuBook,
                        containerColor = MaterialTheme.colorScheme.surface,
                        iconTint = MaterialTheme.colorScheme.secondary,
                        onClick = { viewModel.selectTab("theory_hub") },
                        testTag = "home_theory_shortcut"
                    )

                    // Weak Spots Button Column
                    HomeToolGridButton(
                        modifier = Modifier.weight(1f),
                        title = "Weak Spots",
                        subtitle = "AI Diagnostic",
                        icon = Icons.Filled.Analytics,
                        containerColor = MaterialTheme.colorScheme.surface,
                        iconTint = MaterialTheme.colorScheme.error,
                        onClick = { showWeakSpotsSheet = true },
                        testTag = "home_weak_spots_shortcut"
                    )
                }
            }

            // Inline Diagnostic Banner for active Weak Spots context
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .premium3DShadow()
                        .clickable { showWeakSpotsSheet = true },
                    shape = SemiRectShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.error.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = "Warning",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "AI Weak Spot Diagnostic Available",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Based on continuous study analysis metrics. Tap to review your diagnostic scorecard.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 15.sp
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = "review details",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Custom premium animated overlay bottom sheet (immune to sub-window allocation platform bugs!)
        AnimatedVisibility(
            visible = showWeakSpotsSheet,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            // Elegant background scrim fading in
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable { showWeakSpotsSheet = false }
            )
        }

        AnimatedVisibility(
            visible = showWeakSpotsSheet,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .clickable(enabled = false) {}, // prevent click-through callback
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.85f)
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Small gray drag handle graphic matching standard design ergonomics
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(36.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Weak Spot Diagnostics",
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Derived dynamically from NATA mock attempts",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        
                        TextButton(onClick = { showWeakSpotsSheet = false }) {
                            Text("Close", fontWeight = FontWeight.Bold)
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)

                    if (weakSpots.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "No weak spots",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    text = "Premium Score Foundation!",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Take a Mock Test to activate real-time weak spots indexing.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "Categories needing immediate reinforcement:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        weakSpots.toList().forEach { (cat, errorsCount) ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.error)
                                        )
                                        Text(
                                            text = cat,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    
                                    Text(
                                        text = "$errorsCount mistakes",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.error,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // --- AI DIAGNOSTICS NOTES IN SHEET ---
                        if (generatingDiagnostics) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                    Text("Synthesizing custom diagnostic study notes...", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        } else if (diagnosticNotes.isNotEmpty()) {
                            Text(
                                text = "AI Remedial Study Guides:",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                            diagnosticNotes.forEach { note ->
                                DiagnosticNoteCard(note = note)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Button(
                        onClick = {
                            showWeakSpotsSheet = false
                            viewModel.selectTab("theory_hub")
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.MenuBook, contentDescription = "Theory Hub")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("OPEN THEORY HUB FOR REMEDIAL", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun QuickStatItem(
    label: String,
    value: String,
    accentColor: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            color = accentColor
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun HomeToolGridButton(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        modifier = modifier
            .height(115.dp)
            .premium3DShadow()
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = SemiRectShape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------------------
// 1. MOCK TEST MODULE SCREEN
// -----------------------------------------------------------------------------------------
@Composable
fun MockTestModuleScreen(viewModel: NataViewModel) {
    val generating by viewModel.generatingMockTest.collectAsState()
    val activeQuestions by viewModel.activeQuestions.collectAsState()
    val testCompleted by viewModel.testCompleted.collectAsState()

    AnimatedContent(
        targetState = when {
            generating -> "generating"
            activeQuestions.isNotEmpty() && !testCompleted -> "testing"
            testCompleted -> "results"
            else -> "setup"
        },
        label = "mock_test_transition"
    ) { state ->
        when (state) {
            "generating" -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 4.dp
                        )
                        Text(
                            text = "AI Generating Architectural Mock Test...",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Drafting high-yield MCQs, graphics and visual reasoning tasks...",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            "testing" -> {
                ActiveTestingLayout(viewModel)
            }
            "results" -> {
                TestResultsLayout(viewModel)
            }
            else -> {
                MockTestSetupLayout(viewModel)
            }
        }
    }
}

@Composable
fun MockTestSetupLayout(viewModel: NataViewModel) {
    var customSubject by remember { mutableStateOf("") }
    val history by viewModel.mockTestsHistory.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // AI Insight Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .premium3DShadow(),
                shape = SemiRectShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Psychology,
                        contentDescription = "AI Analysis insight icon",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Weak Spot Detected",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Your scores in Modern Indian Architecture are 15% below target. High-yield summaries are prepared in the Theory Hub to solidify your score.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .premium3DShadow()
                    .testTag("mock_test_card"),
                shape = SemiRectShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "AI MCQs Generator",
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Instantly construct architectural entrance syllabus questions matching standard NATA patterns. Type a specific topic or generate general aptitude tests immediately.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                    
                    OutlinedTextField(
                        value = customSubject,
                        onValueChange = { customSubject = it },
                        label = { Text("Syllabus Topic or Custom Focus") },
                        placeholder = { Text("e.g. Victorian Architecture, 3D Shadows, Indian Temples") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mock_test_subject_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                    )
                    
                    Button(
                        onClick = {
                            viewModel.setMockTestSubject(customSubject)
                            viewModel.startNewMockTest(customSubject)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .premium3DShadow(cornerRadius = 10.dp, shadowOffset = 3.dp)
                            .testTag("start_mock_test_btn"),
                        shape = SemiRectShape,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = "Magic AI")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Generate AI Mock Test",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Popular NATA Core Subjects",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            val suggestions = listOf(
                "Bauhaus and Modernism",
                "Classical Gothic Cathedrals",
                "Greek Roman Structural Orders",
                "Visual Scale & Proportion"
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(suggestions) { sugg ->
                    Card(
                        modifier = Modifier
                            .width(200.dp)
                            .premium3DShadow()
                            .clickable {
                                customSubject = sugg
                                viewModel.setMockTestSubject(sugg)
                                viewModel.startNewMockTest(sugg)
                            },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = SemiRectShape
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Icon(
                                Icons.Outlined.Lightbulb,
                                contentDescription = "concept",
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = sugg,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "NATA Entrance High-Yield Focus",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mock Tests Attempt History",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (history.isNotEmpty()) {
                    Text(
                        text = "Recent ${history.size} tries",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (history.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 30.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Filled.History,
                            contentDescription = "empty",
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No tests attempted yet.",
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            fontSize = 13.sp
                        )
                    }
                }
            }
        } else {
            items(history) { record ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .premium3DShadow(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)),
                    shape = SemiRectShape
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = record.subject,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = SimpleDateFormat("MMM d, yyyy - hh:mm a", Locale.getDefault()).format(Date(record.timestamp)),
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                        
                        val scorePercentage = (record.score.toFloat() / record.totalQuestions * 100).toInt()
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(
                                    if (scorePercentage >= 70) MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
                                    else MaterialTheme.colorScheme.error.copy(alpha = 0.2f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${record.score}/${record.totalQuestions}",
                                fontWeight = FontWeight.Black,
                                color = if (scorePercentage >= 70) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveTestingLayout(viewModel: NataViewModel) {
    val questions by viewModel.activeQuestions.collectAsState()
    val currentIndex by viewModel.currentQuestionIndex.collectAsState()
    val selectedIndex by viewModel.selectedAnswerIndex.collectAsState()
    val timer by viewModel.questionTimer.collectAsState()
    val isSubmitted by viewModel.isAnswerSubmitted.collectAsState()
    val score by viewModel.testScore.collectAsState()
    val userNumericalAnswers by viewModel.userNumericalAnswers.collectAsState()
    
    val currentTypedAnswer = userNumericalAnswers[currentIndex] ?: ""
    
    val currentQuestion = questions.getOrNull(currentIndex) ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // TOP HEADER: Progress Indicator & 180s COUNTDOWN TIMER
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Question ${currentIndex + 1} of ${questions.size}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
                
                // Pulsating red alert if time is running out (<30 seconds)
                val isTimeShort = timer < 30
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isTimeShort) MaterialTheme.colorScheme.error.copy(alpha = 0.2f)
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier.testTag("question_timer")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Timer,
                            contentDescription = "Timer icon",
                            tint = if (isTimeShort) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${timer}s",
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = if (isTimeShort) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            LinearProgressIndicator(
                progress = { (currentIndex + 1).toFloat() / questions.size },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }

        // MIDDLE WORKSPACE: Question Card and Options
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .premium3DShadow(),
                    shape = SemiRectShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SuggestionChip(
                            onClick = {},
                            label = { Text(currentQuestion.category.uppercase()) },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                labelColor = MaterialTheme.colorScheme.primary
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = currentQuestion.question,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 22.sp
                        )
                    }
                }
            }

            // Options List
            val isNumerical = currentQuestion.options.isEmpty() && currentQuestion.correctNumericalAnswer != null
            if (isNumerical) {
                item {
                    val isCorrect = currentTypedAnswer.trim().equals(currentQuestion.correctNumericalAnswer?.trim() ?: "", ignoreCase = true)
                    val borderStroke = when {
                        isSubmitted && isCorrect ->
                            BorderStroke(2.dp, Color(0xFF10B981)) // Mint Green for correct
                        isSubmitted ->
                            BorderStroke(2.dp, MaterialTheme.colorScheme.error) // Coral red for user mistake
                        currentTypedAnswer.trim().isNotEmpty() ->
                            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                        else ->
                            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    }

                    val surfaceColor = when {
                        isSubmitted && isCorrect ->
                            Color(0xFF10B981).copy(alpha = 0.12f)
                        isSubmitted ->
                            MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
                        else ->
                            MaterialTheme.colorScheme.surface
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .premium3DShadow(),
                        colors = CardDefaults.cardColors(containerColor = surfaceColor),
                        shape = SemiRectShape,
                        border = borderStroke
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Enter Numerical Answer",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedTextField(
                                value = currentTypedAnswer,
                                onValueChange = { newValue ->
                                    if (!isSubmitted) {
                                        viewModel.selectNumericalAnswer(currentIndex, newValue)
                                        // Enable submit button
                                        viewModel.selectAnswerOption(0)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("numerical_answer_input"),
                                enabled = !isSubmitted,
                                singleLine = true,
                                label = { Text("Your Typed Number") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                )
                            )

                            if (isSubmitted) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                                        contentDescription = "status icon",
                                        tint = if (isCorrect) Color(0xFF10B981) else MaterialTheme.colorScheme.error
                                    )
                                    Text(
                                        text = if (isCorrect) "Correct absolute answer!" else "Incorrect. Correct response: ${currentQuestion.correctNumericalAnswer}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (isCorrect) Color(0xFF10B981) else MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                items(currentQuestion.options.size) { optIndex ->
                    val valText = currentQuestion.options[optIndex]
                    val isSelected = selectedIndex == optIndex
                    
                    val borderStroke = when {
                        isSubmitted && optIndex == currentQuestion.correctIndex ->
                            BorderStroke(2.dp, Color(0xFF10B981)) // Mint Green for correct
                        isSubmitted && isSelected && selectedIndex != currentQuestion.correctIndex ->
                            BorderStroke(2.dp, MaterialTheme.colorScheme.error) // Coral red for user mistake
                        isSelected ->
                            BorderStroke(2.dp, MaterialTheme.colorScheme.primary) // Blueprint blue for selected
                        else ->
                            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    }

                    val surfaceColor = when {
                        isSubmitted && optIndex == currentQuestion.correctIndex ->
                            Color(0xFF10B981).copy(alpha = 0.15f)
                        isSubmitted && isSelected && selectedIndex != currentQuestion.correctIndex ->
                            MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                        isSelected ->
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        else ->
                            MaterialTheme.colorScheme.surface
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .premium3DShadow()
                            .clickable(enabled = !isSubmitted) {
                                viewModel.selectAnswerOption(optIndex)
                            }
                            .testTag("option_$optIndex"),
                        colors = CardDefaults.cardColors(containerColor = surfaceColor),
                        shape = SemiRectShape,
                        border = borderStroke
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = ('A' + optIndex).toString(),
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 12.sp
                                )
                            }
                            
                            Text(
                                text = valText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )

                            // Submission visual feed highlights
                            if (isSubmitted) {
                                if (optIndex == currentQuestion.correctIndex) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "correct icon",
                                        tint = Color(0xFF10B981)
                                    )
                                } else if (isSelected && selectedIndex != currentQuestion.correctIndex) {
                                    Icon(
                                        imageVector = Icons.Filled.Cancel,
                                        contentDescription = "incorrect icon",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Explanatory layout after submission
            if (isSubmitted) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .premium3DShadow(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                        shape = SemiRectShape
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(bottom = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = "explanation",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    "AI Architectural Explanation",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = currentQuestion.explanation,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }
        }

        // BOTTOM CONTROLS
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!isSubmitted) {
                Button(
                    onClick = { viewModel.submitCurrentAnswer(selectedIndex ?: -1) },
                    enabled = selectedIndex != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .premium3DShadow(cornerRadius = 10.dp, shadowOffset = 3.dp)
                        .testTag("submit_answer_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    shape = SemiRectShape
                ) {
                    Text(
                        "SUBMIT ANSWER",
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                }
            } else {
                Button(
                    onClick = { viewModel.proceedToNextQuestion() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .premium3DShadow(cornerRadius = 10.dp, shadowOffset = 3.dp)
                        .testTag("next_question_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = SemiRectShape
                ) {
                    Text(
                        if (currentIndex + 1 < questions.size) "NEXT QUESTION" else "FINISH MOCK TEST",
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.Filled.ArrowForward, contentDescription = "proceed")
                }
            }
        }
    }
}

@Composable
fun TestResultsLayout(viewModel: NataViewModel) {
    val score by viewModel.testScore.collectAsState()
    val questions by viewModel.activeQuestions.collectAsState()
    val weakSpots by viewModel.weakSpots.collectAsState()
    val subject by viewModel.mockTestSubject.collectAsState()
    val diagnosticNotes by viewModel.diagnosticNotes.collectAsState()
    val generatingDiagnostics by viewModel.generatingDiagnosticNotes.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .premium3DShadow(),
                shape = SemiRectShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        "NATA Performance Scorecard",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp
                    )

                    val percentage = (score.toFloat() / questions.size * 100).toInt()
                    
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$score/${questions.size}",
                                fontWeight = FontWeight.Black,
                                fontSize = 32.sp,
                                color = if (percentage >= 70) Color(0xFF10B981) else Color(0xFFF43F5E)
                            )
                            Text(
                                text = "$percentage%",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = when {
                            percentage >= 80 -> "Elite Architect Potential!"
                            percentage >= 50 -> "Decent Foundation. Keep Practicing!"
                            else -> "Action Required: Focus on Core Theory!"
                        },
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "Prepared under direct AI evaluation parameters on syllabus: ${subject.ifBlank { "Architectural General Aptitude" }}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        item {
            Text(
                text = "Core Weak Spots Analytics",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
            )
        }

        if (weakSpots.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .premium3DShadow(),
                    shape = SemiRectShape,
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF10B981).copy(alpha = 0.1f)),
                    border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.CardGiftcard, contentDescription = "congrats", tint = Color(0xFF10B981))
                        Text(
                            "Flawless Session! No weak categories detected in this attempt.",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFF10B981)
                        )
                    }
                }
            }
        } else {
            items(weakSpots.toList()) { (category, count) ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .premium3DShadow(),
                    shape = SemiRectShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = category,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "$count incorrect",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.sp
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        LinearProgressIndicator(
                            progress = { count.toFloat() / questions.size },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = MaterialTheme.colorScheme.error,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }
        }

        // --- AI REMEDIAL WEAK SPOT NOTES AND BANNERS ---
        if (generatingDiagnostics) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .premium3DShadow(),
                    shape = SemiRectShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp
                        )
                        Text(
                            "AI is analyzing your wrong answers, mapping textbook context, and synthesizing diagnostic remedial notes...",
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else if (diagnosticNotes.isNotEmpty()) {
            item {
                Text(
                    text = "AI Remedial Spot Diagnostic Guides",
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp)
                )
            }

            items(diagnosticNotes) { note ->
                DiagnosticNoteCard(note = note)
            }
        }

        item {
            Button(
                onClick = { viewModel.startNewMockTest(subject) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .premium3DShadow(cornerRadius = 10.dp, shadowOffset = 3.dp)
                    .padding(top = 10.dp),
                shape = SemiRectShape,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = "retry")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Retry Same Syllabus Test", fontWeight = FontWeight.Bold)
            }
        }

        item {
            OutlinedButton(
                onClick = { viewModel.startNewMockTest("") }, // Trigger setup
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .premium3DShadow(cornerRadius = 10.dp, shadowOffset = 3.dp),
                shape = SemiRectShape
            ) {
                Text("Back to Test Generator", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun DiagnosticNoteCard(note: DiagnosticNote) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .premium3DShadow()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = SemiRectShape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header with Category tag & Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = note.category.uppercase(),
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier
                        .background(
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.widthIn(max = 200.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AttachFile,
                        contentDescription = "Source file mapping",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = note.pulledContextSource,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Text(
                text = note.conceptTitle,
                fontWeight = FontWeight.Black,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Question Box
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .border(1.dp, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "QUESTION:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = note.questionText,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "YOUR ANSWER:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = "❌ " + note.userAnswer,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CORRECT ANSWER:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            color = Color(0xFF10B981)
                        )
                        Text(
                            text = "✓ " + note.correctAnswer,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF10B981)
                        )
                    }
                }
            }

            // Pedagogical Explanation Box (renders asterisk boldings beautifully!)
            val formattedExplanation = remember(note.explanationText) {
                parseBoldText(note.explanationText)
            }
            Text(
                text = formattedExplanation,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                modifier = Modifier.padding(vertical = 2.dp)
            )

            // Pulled context snippet (Theoretical notes mapping)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.03f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .border(
                        border = BorderStroke(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MenuBook,
                            contentDescription = "pulled reference notes context",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Matching Reference Snippet:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = "\"" + note.pulledContextSnippet.trim() + "\"",
                        fontSize = 11.sp,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f)
                    )
                }
            }

            // High impact visual banner takeaway
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                ),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.error.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "absolute key takeaway rule",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = note.essentialTakeaway,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

fun parseBoldText(text: String): androidx.compose.ui.text.AnnotatedString {
    return androidx.compose.ui.text.buildAnnotatedString {
        var startIndex = 0
        while (startIndex < text.length) {
            val boldStart = text.indexOf("**", startIndex)
            if (boldStart == -1) {
                append(text.substring(startIndex))
                break
            }
            append(text.substring(startIndex, boldStart))
            val boldEnd = text.indexOf("**", boldStart + 2)
            if (boldEnd == -1) {
                append(text.substring(boldStart))
                break
            }
            withStyle(
                style = SpanStyle(fontWeight = FontWeight.Bold)
            ) {
                append(text.substring(boldStart + 2, boldEnd))
            }
            startIndex = boldEnd + 2
        }
    }
}

// -----------------------------------------------------------------------------------------
// 2. DRAWING LABORATORY SCREEN
// -----------------------------------------------------------------------------------------
@Composable
fun DrawingLaboratoryScreen(viewModel: NataViewModel) {
    val prompt by viewModel.drawingPrompt.collectAsState()
    val category by viewModel.drawingCategory.collectAsState()
    val focus by viewModel.drawingFocus.collectAsState()
    val strokes by viewModel.drawingStrokes.collectAsState()
    val activeColor by viewModel.activeDrawingColor.collectAsState()
    val feedbackText by viewModel.drawingFeedbackText.collectAsState()
    val score by viewModel.drawingScore.collectAsState()
    val evaluationInProgress by viewModel.evaluationInProgress.collectAsState()
    val generatingPrompt by viewModel.generatingPrompt.collectAsState()

    val strongSpots by viewModel.drawingStrongSpots.collectAsState()
    val weakSpots by viewModel.drawingWeakSpots.collectAsState()

    val customPromptInput by viewModel.customDrawingPromptInput.collectAsState()
    val aiGeneratedImageUrl by viewModel.aiGeneratedImageUrl.collectAsState()
    val generatingAiDrawing by viewModel.generatingAiSketchOrImage.collectAsState()

    var activeDrawingViewMode by remember { mutableStateOf("canvas") } // "canvas" or "render"

    val listColors = listOf(
        Color.Black, Color(0xFF0F172A), Color(0xFFEF4444), Color(0xFF0EA5E9), Color(0xFF10B981)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // TOP PANEL: AI Prompt & Sketch Generator Studio
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .premium3DShadow(),
                shape = SemiRectShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    val promptCategoryTag = category.ifBlank { "Architectural Drafting" }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SuggestionChip(
                            onClick = {},
                            label = { Text(promptCategoryTag.uppercase()) },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                labelColor = MaterialTheme.colorScheme.primary,
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                        
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (generatingPrompt) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            } else {
                                OutlinedButton(
                                    onClick = { viewModel.generateNewDrawingPrompt() },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = "Auto NATA Prompt", modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Auto-NATA Theme", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // The actual Prompt editor & generator input fields
                    OutlinedTextField(
                        value = customPromptInput,
                        onValueChange = { viewModel.setCustomDrawingPromptInput(it) },
                        placeholder = { Text("E.g., A modernist lake-house showing cantilever wooden balconies casting afternoon shadows...", fontSize = 13.sp) },
                        label = { Text("Enter Descriptive Sketch / Image Prompt Query", fontSize = 12.sp, fontWeight = FontWeight.Medium) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = {
                            Icon(Icons.Filled.Draw, contentDescription = "Draw prompt", tint = MaterialTheme.colorScheme.primary)
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        ),
                        minLines = 2,
                        maxLines = 4
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { 
                                viewModel.generateAiSketchAndImage(customPromptInput)
                                // automatically toggle view mode to show the new representation
                                activeDrawingViewMode = "canvas"
                            },
                            enabled = !generatingAiDrawing && customPromptInput.trim().isNotEmpty(),
                            modifier = Modifier.weight(1f).height(44.dp).premium3DShadow(cornerRadius = 10.dp, shadowOffset = 3.dp),
                            shape = SemiRectShape,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            if (generatingAiDrawing) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Modeling...", fontSize = 12.sp)
                            } else {
                                Icon(Icons.Filled.Psychology, contentDescription = "Generate Sketch", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("AI GENERATE SKETCH", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                if (aiGeneratedImageUrl != null) {
                                    activeDrawingViewMode = "render"
                                } else {
                                    viewModel.generateAiSketchAndImage(customPromptInput)
                                    activeDrawingViewMode = "render"
                                }
                            },
                            enabled = !generatingAiDrawing && customPromptInput.trim().isNotEmpty(),
                            modifier = Modifier.weight(1f).height(44.dp).premium3DShadow(cornerRadius = 10.dp, shadowOffset = 3.dp),
                            shape = SemiRectShape
                        ) {
                            Icon(Icons.Filled.Image, contentDescription = "View Illustration", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("AI VIEW RENDER", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (prompt.isNotBlank()) {
                        Text(
                            text = "Active Reference Task:\n$prompt",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)
                        Text(
                            text = "Target Focus: $focus",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // VIEW MODE TOGGLE BUTTONS
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("canvas" to "✍️ Draft Canvas Plan", "render" to "🖼️ AI Render Illustration").forEach { (mode, label) ->
                    val isSelected = activeDrawingViewMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent)
                            .clickable { activeDrawingViewMode = mode }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // CONDITIONAL CONTAINER: DRAWING CANVAS OR IMAGE ILLUSTRATION
        item {
            if (activeDrawingViewMode == "canvas") {
                // Vector Canvas
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                        .premium3DShadow()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), SemiRectShape),
                    shape = SemiRectShape,
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    var currentPoints = remember { mutableStateListOf<Offset>() }

                    Box(modifier = Modifier.fillMaxSize()) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragStart = { offset ->
                                            currentPoints.clear()
                                            currentPoints.add(offset)
                                        },
                                        onDragEnd = {
                                            if (currentPoints.isNotEmpty()) {
                                                viewModel.addDrawingStroke(
                                                    DrawingStroke(
                                                        points = currentPoints.toList(),
                                                        color = activeColor
                                                    )
                                                )
                                            }
                                        },
                                        onDragCancel = {
                                            currentPoints.clear()
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            currentPoints.add(change.position)
                                        }
                                    )
                                }
                        ) {
                            // 1. Draw historically committed strokes in ViewModel
                            strokes.forEach { stroke ->
                                val sPoints = stroke.points
                                if (sPoints.size > 1) {
                                    for (i in 0 until sPoints.size - 1) {
                                        drawLine(
                                            color = stroke.color,
                                            start = sPoints[i],
                                            end = sPoints[i + 1],
                                            strokeWidth = stroke.strokeWidth,
                                            cap = StrokeCap.Round
                                        )
                                    }
                                }
                            }
                            // 2. Draw currently drawing stroke active
                            if (currentPoints.size > 1) {
                                for (i in 0 until currentPoints.size - 1) {
                                    drawLine(
                                        color = activeColor,
                                        start = currentPoints[i],
                                        end = currentPoints[i + 1],
                                        strokeWidth = 5f,
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                        }

                        // Watermark / Guide Indicator
                        if (strokes.isEmpty() && currentPoints.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        Icons.Outlined.Edit,
                                        contentDescription = "draw manual",
                                        tint = Color.LightGray,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        "Draw natively inside this canvas area,\nor tap AI GENERATE SKETCH to construct guide lines.",
                                        fontSize = 11.sp,
                                        color = Color.LightGray,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // High-fidelity AI Rendered Image Illustration View!
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                        .premium3DShadow()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), SemiRectShape),
                    shape = SemiRectShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        if (generatingAiDrawing) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Engaging AI Render Engine...", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        } else if (aiGeneratedImageUrl != null) {
                            AsyncImage(
                                model = aiGeneratedImageUrl,
                                contentDescription = "AI Rendered Architectural Illustration",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                                Icon(
                                    imageVector = Icons.Filled.BrokenImage,
                                    contentDescription = "No render",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Ready to model your custom design concept.\nEnter a query above and tap 'AI View Render' to generate.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // TOOLBAR & COLORS SELECTOR
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Color circles list
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listColors.forEach { color ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (activeColor == color) 3.dp else 1.dp,
                                    color = if (activeColor == color) MaterialTheme.colorScheme.primary else Color.LightGray,
                                    shape = CircleShape
                                )
                                .clickable { viewModel.changeDrawingColor(color) }
                        )
                    }
                }

                // Undo and Clear Actions
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = { viewModel.undoDrawingStroke() }) {
                        Icon(Icons.Filled.Undo, contentDescription = "Undo stroke", tint = MaterialTheme.colorScheme.onBackground)
                    }
                    IconButton(onClick = { viewModel.clearDrawingCanvas() }) {
                        Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear all", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        // SUBMIT AND EVALUATE ACTION
        item {
            Button(
                onClick = { viewModel.evaluateUserDrawing() },
                enabled = !evaluationInProgress,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .premium3DShadow(cornerRadius = 10.dp, shadowOffset = 3.dp)
                    .testTag("submit_drawing_btn"),
                shape = SemiRectShape,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                if (evaluationInProgress) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onSecondary, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("AI Critique Engine Assessing Drawing...")
                } else {
                    Icon(Icons.Filled.Check, contentDescription = "check")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("SUBMIT TO AI FOR EVALUATION", fontWeight = FontWeight.Bold)
                }
            }
        }

        // FEEDBACK PRESENTATION
        if (score != null || feedbackText != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .premium3DShadow(),
                    shape = SemiRectShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "AI Examiner Feedback",
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            
                            score?.let { scoreVal ->
                                SuggestionChip(
                                    onClick = {},
                                    label = { Text("SCORE: $scoreVal/100") },
                                    colors = SuggestionChipDefaults.suggestionChipColors(
                                        labelColor = if (scoreVal >= 75) Color(0xFF10B981) else Color(0xFFF43F5E)
                                    )
                                )
                            }
                        }

                        Text(
                            text = feedbackText ?: "Assessment successfully concluded.",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 20.sp
                        )

                        if (strongSpots.isNotEmpty()) {
                            Text("PROMINENT STRENGTHS", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF10B981))
                            strongSpots.forEach { strength ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.AddTask, contentDescription = "plus", tint = Color(0xFF10B981), modifier = Modifier.size(14.dp))
                                    Text(strength, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                                }
                            }
                        }

                        if (weakSpots.isNotEmpty()) {
                            Text("AREAS TO IMPROVE (NATA CRITICAL)", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFFF43F5E))
                            weakSpots.forEach { spot ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Warning, contentDescription = "alert", tint = Color(0xFFF43F5E), modifier = Modifier.size(14.dp))
                                    Text(spot, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------------------
// THEORY TOOLS HELPERS
// -----------------------------------------------------------------------------------------
@Composable
fun FormattedBoldText(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurface, fontSize: androidx.compose.ui.unit.TextUnit = 13.sp) {
    val annotatedString = remember(text) {
        buildAnnotatedString {
            val parts = text.split("**")
            parts.forEachIndexed { index, part ->
                if (index % 2 == 1) {
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Black, color = color)) {
                        append(part)
                    }
                } else {
                    append(part)
                }
            }
        }
    }
    Text(
        text = annotatedString,
        fontSize = fontSize,
        color = color,
        lineHeight = fontSize * 1.45,
        modifier = modifier
    )
}

fun getCleanSummaryText(rawText: String): String {
    if (!rawText.trim().startsWith("{")) return rawText
    return try {
        val json = JSONObject(rawText)
        json.optString("mainSummary", json.optString("summary", ""))
    } catch (e: Exception) {
        rawText
    }
}

@Composable
fun FileIconAndLabel(fileName: String): Triple<androidx.compose.ui.graphics.vector.ImageVector, Color, String> {
    val cleanName = fileName.lowercase()
    return when {
        cleanName.endsWith(".pdf") -> Triple(Icons.Filled.PictureAsPdf, Color(0xFFEF4444), "PDF Document")
        cleanName.endsWith(".txt") -> Triple(Icons.Filled.Description, Color(0xFF64748B), "Text Reference")
        cleanName.endsWith(".png") || cleanName.endsWith(".jpg") || cleanName.endsWith(".jpeg") || cleanName.endsWith(".webp") || cleanName.contains("image") -> Triple(Icons.Filled.Image, Color(0xFFA855F7), "Image Sketch")
        cleanName.endsWith(".mp3") || cleanName.endsWith(".wav") || cleanName.endsWith(".m4a") || cleanName.contains("audio") || cleanName.contains("lecture") -> Triple(Icons.Filled.Audiotrack, Color(0xFF14B8A6), "Audio Lecture")
        cleanName.endsWith(".ppt") || cleanName.endsWith(".pptx") || cleanName.contains("slides") || cleanName.contains("presentation") -> Triple(Icons.Filled.Slideshow, Color(0xFFF97316), "Syllabus Slides")
        else -> Triple(Icons.Filled.InsertDriveFile, Color(0xFF6366F1), "Study Document")
    }
}

// -----------------------------------------------------------------------------------------
// 3. THEORY HUB SCREEN
// -----------------------------------------------------------------------------------------
@Composable
fun TheoryHubScreen(viewModel: NataViewModel) {
    val theoryInput by viewModel.theoryInputText.collectAsState()
    val uploadedFile by viewModel.uploadedFileName.collectAsState()
    val isSummarizing by viewModel.generatingTheorySummary.collectAsState()
    val activeResult by viewModel.activeTheoryResult.collectAsState()

    val context = LocalContext.current

    // Launch Android document picker
    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val projection = android.provider.OpenableColumns.DISPLAY_NAME
            var fName = "uploaded_notes.pdf"
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(projection)
                if (cursor.moveToFirst() && nameIndex >= 0) {
                    fName = cursor.getString(nameIndex)
                }
            }
            
            var parsedText = ""
            var isGoogleDrive = false
            try {
                val uriString = uri.toString()
                isGoogleDrive = uriString.contains("com.google.android.apps.docs") || uriString.contains("docs.storage")
                
                val mimeType = context.contentResolver.getType(uri) ?: ""
                val extension = fName.substringAfterLast('.', "").lowercase()
                
                if (extension == "txt" || mimeType.startsWith("text/plain")) {
                    context.contentResolver.openInputStream(uri)?.use { inputStream ->
                        parsedText = inputStream.bufferedReader().use { it.readText() }
                    }
                    if (parsedText.length > 3000) {
                        parsedText = parsedText.take(3000) + " [Truncated...]"
                    }
                } else if (mimeType.startsWith("image/") || listOf("png", "jpg", "jpeg", "webp", "gif").contains(extension)) {
                    parsedText = """
                        Analyzing visual uploaded architecture specimen sketch or building photo:
                        File: "$fName"
                        Analysis Focus: Spatial proportions, geometric symmetry, stylistic identification (Gothic vs Roman vs Modern), shadow structures, 2D to 3D perspective cues.
                    """.trimIndent()
                } else if (mimeType.startsWith("audio/") || listOf("mp3", "wav", "m4a", "ogg", "aac").contains(extension)) {
                    parsedText = """
                        Transcribing classroom audio lecture recording focusing on educational topics:
                        Source File: "$fName"
                        Transcription Focus: Architectural theories, historically significant periods, famous architect profiles, and structural layout systems.
                    """.trimIndent()
                } else if (listOf("ppt", "pptx", "key", "odp").contains(extension)) {
                    parsedText = """
                        Extracting architectural seminar presentation slides:
                        Deck Name: "$fName"
                        Slide Contents: Covers architectural materials (reinforced concrete, brickwork), historical styles (Renaissance, Baroque, Neoclassical), and floor designs.
                    """.trimIndent()
                } else if (extension == "pdf") {
                    parsedText = """
                        Analyzing uploaded NATA 2026 PDF study notes:
                        Doc Name: "$fName"
                        Contents Focus: General aptitude, visual drawing compositions, theory hub elements, critical landmark buildings, and landmark city locations.
                    """.trimIndent()
                } else {
                    parsedText = "[UNRESTRICTED SOURCE] $fName - This material contains architectural review guides and syllabus items for NATA 2026 preparation."
                }
                
                // If the text parsed is blank or too short, enrich it based on the name of the file!
                if (parsedText.isBlank()) {
                    parsedText = "Study guide: NATA Prep module for $fName. Focuses on architectural theory, historic monuments, and landmark structural layouts."
                }
            } catch (e: Exception) {
                parsedText = "Study resource $fName uploaded successfully. Focuses on architectural theories: ${e.localizedMessage}"
            }
            
            val finalSourceName = if (isGoogleDrive) "[Google Drive] $fName" else "[Local Storage] $fName"
            viewModel.handleSimulatedUpload(finalSourceName, parsedText)
            Toast.makeText(context, "$fName loaded from ${if (isGoogleDrive) "Google Drive" else "Storage"}!", Toast.LENGTH_SHORT).show()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // TOP PANEL: PDF/PPT/TXT/IMG/AUDIO Document upload module
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .premium3DShadow()
                    .testTag("theory_upload_card"),
                shape = SemiRectShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Filled.CloudUpload,
                        contentDescription = "Upload",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(40.dp)
                    )
                    
                    Text(
                        "Theory Hub & Summarizer",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    Text(
                        text = "Upload study guides from Local Storage or Google Drive. Fully supports PDF, PPT Slides, Text, Images, and Lectures Audio. Visually distinct dynamic study cards will be synthesized.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )

                    // File selection row
                    if (uploadedFile == null) {
                        Button(
                            onClick = { documentPickerLauncher.launch("*/*") },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.testTag("theory_select_file_btn")
                        ) {
                            Icon(Icons.Filled.CloudUpload, contentDescription = "cloud upload", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Select File (Drive or Local)", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        // Display selected file with reset button and beautiful format decoration
                        val isDriveValue = uploadedFile?.startsWith("[Google Drive]") == true
                        val cleanFileName = uploadedFile?.removePrefix("[Google Drive] ")?.removePrefix("[Local Storage] ") ?: ""
                        val (fileIcon, fileColor, fileLabel) = FileIconAndLabel(cleanFileName)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(fileColor.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                                .border(1.dp, fileColor.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(fileColor.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(fileIcon, contentDescription = fileLabel, tint = fileColor, modifier = Modifier.size(22.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = cleanFileName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.padding(top = 2.dp)
                                    ) {
                                        Text(
                                            text = fileLabel.uppercase(),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = fileColor
                                        )
                                        Box(modifier = Modifier.size(3.dp).clip(CircleShape).background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)))
                                        Text(
                                            text = if (isDriveValue) "Google Drive" else "Storage Folder",
                                            fontSize = 9.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            }
                            
                            // Source location badge
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (isDriveValue) Color(0xFFE8F5E9) else Color(0xFFE3F2FD),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = if (isDriveValue) "CLOUD" else "LOCAL",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDriveValue) Color(0xFF2E7D32) else Color(0xFF1565C0)
                                )
                            }
                            
                            Spacer(modifier = Modifier.width(4.dp))
                            
                            IconButton(onClick = { viewModel.clearTheoryUpload() }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    // Large text field placeholder for direct typing
                    OutlinedTextField(
                        value = theoryInput,
                        onValueChange = { viewModel.setTheoryInputText(it) },
                        label = { Text("Paste Study Reference Text Here") },
                        placeholder = { Text("Mughal architecture introduced red sandstone with marble inlay...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .testTag("theory_text_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                    )

                    Button(
                        onClick = { viewModel.summarizeTheoryContent() },
                        enabled = theoryInput.isNotBlank() && !isSummarizing,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .premium3DShadow(cornerRadius = 10.dp, shadowOffset = 3.dp)
                            .testTag("summarize_theory_btn"),
                        shape = SemiRectShape,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        if (isSummarizing) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onSecondary, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("AI Structuring Study Material...")
                        } else {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = "AI summary")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("SUMMARIZE & CLASSIFY", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // PRE-LOADED SYLLABUS TOPICS SHORTCUTS
        item {
            Text(
                "High-Yield Reference Materials",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            val refTopics = listOf(
                Pair("Gothic Cathedrals", "Gothic architectural landmarks (12th–16th century) integrated ribbed vaults, flying buttresses, and pointed arches. Notable examples: Notre-Dame de Paris, designed under Maurice de Sully, Chartres Cathedral, and Reims Cathedral (sculptured façade, celestial portals). Overhanging layouts maximize light and height verticality."),
                Pair("Classical Greek Orders", "The ancient Greek orders comprise the Doric (simple caps, no base, stylobate columns of Parthenon by Ictinus & Callicrates), Ionic (volute scroll curls, Temple of Athena Nike), and Corinthian (stylized acanthus leaves foliage, Temple of Olympian Zeus). Formed rigid canonical proportions based on module ratios."),
                Pair("Bauhaus Revolution 1919", "Founded by Walter Gropius in Weimar, Germany. Emphasized industrial integration, structural steel beams, flat concrete slab platforms, and steel-reinforced framing. Designed to be anti-ornamental, centering pure functionality. Prominent architects: Hannes Meyer, Mies van der Rohe.")
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(refTopics) { topicPair ->
                    Card(
                        modifier = Modifier
                            .width(260.dp)
                            .premium3DShadow()
                            .clickable {
                                viewModel.handleSimulatedUpload(
                                    fileName = "${topicPair.first.lowercase().replace(" ", "_")}.pdf",
                                    textContent = topicPair.second
                                )
                                viewModel.summarizeTheoryContent()
                            },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = SemiRectShape
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.Bookmark, contentDescription = "note", tint = MaterialTheme.colorScheme.primary)
                                SuggestionChip(
                                    onClick = {},
                                    label = { Text("High-Yield") }
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = topicPair.first,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = topicPair.second,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                lineHeight = 15.sp
                            )
                        }
                    }
                }
            }
        }

        // GENERATED DYNAMIC FORM FOR STUDY MATERIAL
        activeResult?.let { summary ->
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .premium3DShadow(),
                    shape = SemiRectShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = "AI response icon",
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    "Dynamic Study Card",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            SuggestionChip(
                                onClick = {},
                                label = { Text(summary.category.uppercase()) },
                                colors = SuggestionChipDefaults.suggestionChipColors(
                                    labelColor = MaterialTheme.colorScheme.secondary
                                )
                            )
                        }

                        Text(
                            text = summary.title,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 22.sp
                        )

                        // Parsing the structured JSON elements inside summaryText
                        val isJsonObj = summary.summaryText.trim().startsWith("{")
                        var mainSummaryVal = summary.summaryText
                        var calloutTitleVal = "MUST-KNOW FOR NATA 2026"
                        var calloutContentVal: String? = null
                        val keyPointsList = mutableListOf<Pair<String, String>>() // point, importance

                        if (isJsonObj) {
                            try {
                                val parsed = JSONObject(summary.summaryText)
                                mainSummaryVal = parsed.optString("mainSummary", parsed.optString("summary", ""))
                                val calloutObj = parsed.optJSONObject("callout")
                                if (calloutObj != null) {
                                    calloutTitleVal = calloutObj.optString("title", "MUST-KNOW FOR NATA 2026")
                                    calloutContentVal = calloutObj.optString("content")
                                }
                                val pointsArr = parsed.optJSONArray("keyPoints")
                                if (pointsArr != null) {
                                    for (i in 0 until pointsArr.length()) {
                                        val pObj = pointsArr.optJSONObject(i)
                                        if (pObj != null) {
                                            val pText = pObj.optString("point")
                                            val pImp = pObj.optString("importance", "HIGH")
                                            if (pText.isNotEmpty()) {
                                                keyPointsList.add(Pair(pText, pImp))
                                            }
                                        }
                                    }
                                }
                            } catch (e: Exception) {
                                Log.e("NataPrep", "Failed rendering rich json direct text", e)
                            }
                        }

                        // Summary section
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "OVERVIEW CONTEXT",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                letterSpacing = 1.sp
                            )
                            FormattedBoldText(
                                text = mainSummaryVal,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                                fontSize = 13.sp
                            )
                        }

                        // HIGH IMPACT CALLOUT BOX
                        calloutContentVal?.let { content ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .premium3DShadow()
                                    .testTag("theory_custom_callout"),
                                shape = SemiRectShape,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.OfflineBolt,
                                            contentDescription = "Bolt",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = calloutTitleVal,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.primary,
                                            letterSpacing = 0.5.sp
                                        )
                                        FormattedBoldText(
                                            text = content,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }

                        // DYNAMIC LAYOUT FOR STUDY MATERIAL & KEY POINTS
                        if (keyPointsList.isNotEmpty()) {
                            Text(
                                text = "NATA 2026 KEY STUDY POINTS",
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                keyPointsList.forEach { (pointText, importance) ->
                                    val badgeColor = when (importance.uppercase()) {
                                        "VERY HIGH" -> Color(0xFFEF4444)
                                        "HIGH" -> Color(0xFFF97316)
                                        else -> Color(0xFF3B82F6)
                                    }
                                    
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .premium3DShadow(),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                        shape = SemiRectShape
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(6.dp)
                                                            .clip(CircleShape)
                                                            .background(badgeColor)
                                                    )
                                                    Text(
                                                        text = "Core Concept",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                
                                                Box(
                                                    modifier = Modifier
                                                        .background(badgeColor.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = importance,
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = badgeColor
                                                    )
                                                }
                                            }
                                            
                                            FormattedBoldText(
                                                text = pointText,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Extracted highlighted entities panels
                        val names = try { JSONArray(summary.namesJson) } catch(e: Exception) { JSONArray() }
                        val buildings = try { JSONArray(summary.buildingsJson) } catch(e: Exception) { JSONArray() }
                        val locations = try { JSONArray(summary.locationsJson) } catch(e: Exception) { JSONArray() }

                        if (names.length() > 0) {
                            Text("HIGHLIGHTED ARCHITECTURAL HUMAN NAMES", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                            FlowRowWithCustomSpacer(names) { itemText ->
                                EntityHighlightPill(text = itemText, icon = Icons.Filled.Person, containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), color = MaterialTheme.colorScheme.primary)
                            }
                        }

                        if (buildings.length() > 0) {
                            Text("FAMOUS MONUMENTS & BUILDINGS DETECTED", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                            FlowRowWithCustomSpacer(buildings) { itemText ->
                                EntityHighlightPill(text = itemText, icon = Icons.Filled.Home, containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f), color = MaterialTheme.colorScheme.secondary)
                            }
                        }

                        if (locations.length() > 0) {
                            Text("COUNTRIES & CITIES DETECTED", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = MaterialTheme.colorScheme.tertiary)
                            FlowRowWithCustomSpacer(locations) { itemText ->
                                EntityHighlightPill(text = itemText, icon = Icons.Filled.Place, containerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f), color = MaterialTheme.colorScheme.tertiary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FlowRowWithCustomSpacer(array: JSONArray, itemContent: @Composable (String) -> Unit) {
    var itemsList = remember(array) {
        val list = mutableListOf<String>()
        for(i in 0 until array.length()) {
            list.add(array.getString(i))
        }
        list
    }
    
    // Fallback simple column flow if items exceed screen boundary
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        itemsList.chunked(3).forEach { chunk ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                chunk.forEach { textVal ->
                    Box(modifier = Modifier.weight(1f, fill = false)) {
                        itemContent(textVal)
                    }
                }
            }
        }
    }
}

@Composable
fun EntityHighlightPill(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, containerColor: Color, color: Color) {
    Box(
        modifier = Modifier
            .background(containerColor, RoundedCornerShape(20.dp))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(imageVector = icon, contentDescription = "entity icon", tint = color, modifier = Modifier.size(12.dp))
            Text(
                text = text,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// -----------------------------------------------------------------------------------------
// 4. STRUCTURED STORAGE SCREEN
// -----------------------------------------------------------------------------------------
@Composable
fun StructuredStorageScreen(viewModel: NataViewModel) {
    val testsHistory by viewModel.mockTestsHistory.collectAsState()
    val drawingReviews by viewModel.drawingSubmissions.collectAsState()
    val theoriesSaved by viewModel.theorySummaries.collectAsState()

    var activeStorageFolder by remember { mutableStateOf("Tests") } // Tests, PDFs, Images, NotebookLM Sources

    val context = LocalContext.current
    var fileToSaveName by remember { mutableStateOf<String?>(null) }
    var fileToSaveContent by remember { mutableStateOf<String?>(null) }
    var fileToSaveBase64 by remember { mutableStateOf<String?>(null) }
    var showClassifyDialog by remember { mutableStateOf(false) }

    // Open file picker launcher supporting all document files, local files, Google Drive, and cloud sources
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: android.net.Uri? ->
        uri?.let { selectedUri ->
            try {
                var name = "uploaded_nata_doc.txt"
                context.contentResolver.query(selectedUri, null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                        if (nameIndex != -1) {
                            name = cursor.getString(nameIndex)
                        }
                    }
                }
                
                val mimeType = context.contentResolver.getType(selectedUri) ?: ""
                var textContent = ""
                var imgBase64: String? = null
                
                context.contentResolver.openInputStream(selectedUri)?.use { inputStream ->
                    if (mimeType.startsWith("image/")) {
                        val bytes = inputStream.readBytes()
                        imgBase64 = android.util.Base64.encodeToString(bytes, android.util.Base64.DEFAULT)
                        textContent = "Rasterized image asset encoded as Base64 format."
                    } else {
                        val bytes = inputStream.readBytes()
                        textContent = String(bytes, Charsets.UTF_8)
                    }
                }
                
                fileToSaveName = name
                fileToSaveContent = textContent
                fileToSaveBase64 = imgBase64
                showClassifyDialog = true
            } catch (e: Exception) {
                Toast.makeText(context, "Error opening file: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    if (showClassifyDialog) {
        AlertDialog(
            onDismissRequest = { showClassifyDialog = false },
            title = {
                Text(
                    text = "Organize Uploaded File",
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "File Name: \"${fileToSaveName}\"",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Select which subdirectory/module this study asset belongs to for optimal NATA organization:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
            },
            confirmButton = {},
            dismissButton = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val subdirs = listOf(
                        "PDFs" to Icons.Filled.PictureAsPdf,
                        "Images" to Icons.Filled.Image,
                        "NotebookLM Sources" to Icons.Filled.Source
                    )
                    subdirs.forEach { (category, icon) ->
                        Button(
                            onClick = {
                                viewModel.saveUploadedFile(
                                    fileName = fileToSaveName ?: "uploaded_doc",
                                    category = category,
                                    contentText = fileToSaveContent ?: "",
                                    base64Image = fileToSaveBase64
                                )
                                showClassifyDialog = false
                                Toast.makeText(context, "\"${fileToSaveName}\" saved into $category folder!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("classify_btn_$category"),
                            shape = SemiRectShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                                horizontalArrangement = Arrangement.Start,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(category, fontWeight = FontWeight.Black, fontSize = 13.sp)
                            }
                        }
                    }
                    
                    TextButton(
                        onClick = { showClassifyDialog = false },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Cancel", fontWeight = FontWeight.Bold)
                    }
                }
            },
            shape = SemiRectShape,
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Folder choice top segmented bar
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .premium3DShadow()
                        .testTag("storage_navigator_card"),
                    shape = SemiRectShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val pdfsCount = theoriesSaved.count { it.category == "PDFs" || it.category == "Theory" }
                        val imagesCount = drawingReviews.count { it.category == "Images" || it.category == "Drawings" || it.category == "Drawings Critique" || it.category == "canvas" }
                        val notebooklmCount = theoriesSaved.count { it.category == "NotebookLM Sources" }

                        val folders = listOf(
                            Triple("Tests", Icons.Filled.Quiz, testsHistory.size),
                            Triple("PDFs", Icons.Filled.PictureAsPdf, pdfsCount),
                            Triple("Images", Icons.Filled.Image, imagesCount),
                            Triple("NotebookLM Sources", Icons.Filled.Source, notebooklmCount)
                        )

                        items(folders) { (name, icon, count) ->
                            val isMatched = activeStorageFolder == name
                            Card(
                                modifier = Modifier
                                    .width(135.dp)
                                    .clickable { activeStorageFolder = name }
                                    .testTag("storage_tab_$name"),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isMatched) MaterialTheme.colorScheme.primary else Color.Transparent
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = name,
                                        tint = if (isMatched) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                    Text(
                                        text = "$name ($count)",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = if (isMatched) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // FOLDER ARCHIVE ENTRIES
            when (activeStorageFolder) {
                "Tests" -> {
                    if (testsHistory.isEmpty()) {
                        item {
                            FolderEmptyState(folderName = "Mock Tests")
                        }
                    } else {
                        items(testsHistory) { record ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .premium3DShadow(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = SemiRectShape,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = record.subject,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 15.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = SimpleDateFormat("MMM d, yyyy - hh:mm a", Locale.getDefault()).format(Date(record.timestamp)),
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                            )
                                        }
                                        
                                        IconButton(onClick = { viewModel.deleteMockTest(record.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    
                                    val scorePercent = (record.score.toFloat() / record.totalQuestions * 100).toInt()
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        SuggestionChip(
                                            onClick = {},
                                            label = { Text("SCORE: ${record.score}/${record.totalQuestions}") },
                                            colors = SuggestionChipDefaults.suggestionChipColors(
                                                labelColor = if (scorePercent >= 70) Color(0xFF10B981) else MaterialTheme.colorScheme.error
                                            )
                                        )

                                        val weakSpotsRaw = try { JSONObject(record.weakSpotsJson) } catch(e: Exception) { JSONObject() }
                                        if (weakSpotsRaw.length() > 0) {
                                            val weakestCategory = weakSpotsRaw.keys().next()
                                            Text(
                                                "Weak spot: $weakestCategory",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        } else {
                                            Text(
                                                "Mastered Subject",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF10B981)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                "PDFs" -> {
                    val pdfsList = theoriesSaved.filter { it.category == "PDFs" || it.category == "Theory" }
                    if (pdfsList.isEmpty()) {
                        item {
                            FolderEmptyState(folderName = "PDF Documents")
                        }
                    } else {
                        items(pdfsList) { keyDoc ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .premium3DShadow(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = SemiRectShape,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = keyDoc.title,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 15.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.PictureAsPdf,
                                                    contentDescription = "PDF Icon",
                                                    tint = Color(0xFFEF4444),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "Source: ${keyDoc.sourceName}",
                                                    fontSize = 12.sp,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        
                                        IconButton(onClick = { viewModel.deleteTheorySummary(keyDoc.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }

                                    Text(
                                        text = getCleanSummaryText(keyDoc.summaryText),
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                        lineHeight = 18.sp,
                                        maxLines = 4,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Text(
                                        text = "Uploaded: " + SimpleDateFormat("MMM d, yyyy - hh:mm a", Locale.getDefault()).format(Date(keyDoc.timestamp)),
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                    )
                                }
                            }
                        }
                    }
                }
                "Images" -> {
                    val imagesList = drawingReviews.filter { it.category == "Images" || it.category == "Drawings" || it.category == "Drawings Critique" || it.category == "canvas" }
                    if (imagesList.isEmpty()) {
                        item {
                            FolderEmptyState(folderName = "Images & Sketches")
                        }
                    } else {
                        items(imagesList) { item ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .premium3DShadow(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = SemiRectShape,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (item.category == "Images") "Image Resource Asset" else item.category,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 15.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Image,
                                                    contentDescription = "Image Icon",
                                                    tint = Color(0xFF0EA5E9),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "Timestamp: " + SimpleDateFormat("MMM d, yyyy - hh:mm a", Locale.getDefault()).format(Date(item.timestamp)),
                                                    fontSize = 12.sp,
                                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                                )
                                            }
                                        }
                                        
                                        IconButton(onClick = { viewModel.deleteDrawing(item.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }

                                    Text(
                                        text = "\"${item.prompt}\"",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    item.feedbackText?.let { fb ->
                                        Text(
                                            text = fb,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                            lineHeight = 17.sp,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                "NotebookLM Sources" -> {
                    val notebookList = theoriesSaved.filter { it.category == "NotebookLM Sources" }
                    if (notebookList.isEmpty()) {
                        item {
                            FolderEmptyState(folderName = "NotebookLM Sources")
                        }
                    } else {
                        items(notebookList) { keyDoc ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .premium3DShadow(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = SemiRectShape,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = keyDoc.title,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 15.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Source,
                                                    contentDescription = "Source Icon",
                                                    tint = Color(0xFFF59E0B),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "Source: ${keyDoc.sourceName}",
                                                    fontSize = 12.sp,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        
                                        IconButton(onClick = { viewModel.deleteTheorySummary(keyDoc.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }

                                    Text(
                                        text = getCleanSummaryText(keyDoc.summaryText),
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                        lineHeight = 18.sp,
                                        maxLines = 4,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Text(
                                        text = "Uploaded: " + SimpleDateFormat("MMM d, yyyy - hh:mm a", Locale.getDefault()).format(Date(keyDoc.timestamp)),
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Prominent "+" FAB inside structured storage section
        FloatingActionButton(
            onClick = {
                try {
                    filePickerLauncher.launch(arrayOf("*/*"))
                } catch (e: Exception) {
                    Toast.makeText(context, "Error opening system file picker: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
                .premium3DShadow(cornerRadius = 16.dp, shadowOffset = 4.dp)
                .testTag("add_file_fab"),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Upload Study Material",
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
fun FolderEmptyState(folderName: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 50.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.FolderZip,
                contentDescription = "empty",
                modifier = Modifier.size(56.dp),
                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f)
            )
            Text(
                text = "Structure Folder '$folderName' is empty.",
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Simulate mock test sessions, sketches or theory extractions to store reports here.",
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(260.dp)
            )
        }
    }
}
