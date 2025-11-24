package com.example.slidingpuzzle

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.slidingpuzzle.ui.theme.tileBg
import com.example.slidingpuzzle.ui.theme.tileText
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlidingNumbersScreen(viewModel: NumbersViewModel) {
    val tiles by remember { derivedStateOf { viewModel.tiles } }
    val moves by remember { derivedStateOf { viewModel.moves } }
    val isSolved by remember { derivedStateOf { viewModel.isSolved } }

    val topGradient = MaterialTheme.colorScheme.surface
    val bottomGradient = MaterialTheme.colorScheme.surfaceVariant

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Sliding Number Puzzle",
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(topGradient, bottomGradient)))
                .padding(innerPadding)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Win banner
                if (isSolved) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                "Puzzle Solved!",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "You solved it in $moves moves!",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }

                // Stats row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    StatCard(label = "Moves", value = moves.toString())
                    Spacer(modifier = Modifier.width(16.dp))
                    StatCard(label = "Status", value = if (isSolved) "Solved!" else "Playing")
                }

                Spacer(modifier = Modifier.height(16.dp))

                // New puzzle button (60% width)
                Button(
                    onClick = { viewModel.newPuzzle() },
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Text(
                        "New Puzzle",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Puzzle grid
                Box(
                    modifier = Modifier
                        .size(320.dp)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        content = {
                            itemsIndexed(tiles) { index, value ->
                                NumberTile(
                                    value = value,
                                    index = index,
                                    onMove = { direction ->
                                        viewModel.moveTile(index, direction)
                                    }
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.width(120.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            Spacer(Modifier.height(6.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun NumberTile(
    value: Int,
    index: Int,
    onMove: (MoveDirection) -> Unit
) {
    val isEmpty = value == 0

    // PERFECT INVISIBLE EMPTY TILE
    if (isEmpty) {
        Box(
            modifier = Modifier
                .size(90.dp)
                .background(Color.Transparent)
                .graphicsLayer {
                    shadowElevation = 0f
                    clip = false
                }
        )
        return
    }

    // Real numbered tile
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(targetValue = if (pressed) 0.9f else 1f, label = "scale")
    val elevation = if (pressed) 2.dp else 6.dp
    var dragOffset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .size(90.dp)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { pressed = true },
                    onDragEnd = {
                        pressed = false
                        val (dx, dy) = dragOffset

                        if (abs(dx) > 30 || abs(dy) > 30) {
                            val direction = when {
                                abs(dx) > abs(dy) -> if (dx > 0) MoveDirection.RIGHT else MoveDirection.LEFT
                                else -> if (dy > 0) MoveDirection.DOWN else MoveDirection.UP
                            }
                            onMove(direction)
                        }
                        dragOffset = Offset.Zero
                    },
                    onDragCancel = {
                        pressed = false
                        dragOffset = Offset.Zero
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        dragOffset += dragAmount
                    }
                )
            }
            .graphicsLayer {
                shadowElevation = elevation.toPx()
                shape = RoundedCornerShape(12.dp)
                clip = true
                scaleX = scale
                scaleY = scale
            }
            .background(color = tileBg),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = value.toString(),
            color = tileText,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
