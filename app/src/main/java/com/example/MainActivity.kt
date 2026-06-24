package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.delay
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch
import kotlin.math.sin
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val viewModel: RadioViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val skin by viewModel.themeSkin.collectAsState()
            
            // Override the system background status colors dynamically with skin themes
            MyApplicationTheme(darkTheme = true, dynamicColor = false) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = skin.backgroundColor
                ) {
                    MainScreen(viewModel = viewModel, skin = skin)
                }
            }
        }
    }
}

@Composable
fun MainScreen(viewModel: RadioViewModel, skin: ThemeSkin) {
    val playerState by viewModel.playerState.collectAsState()
    val listeners by viewModel.listenerCount.collectAsState()
    val sleepTimeLeft by viewModel.sleepTimeLeft.collectAsState()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("main_scaffold"),
        containerColor = skin.backgroundColor,
        floatingActionButton = {
            val context = LocalContext.current
            ExtendedFloatingActionButton(
                onClick = {
                    try {
                        val whatsappUrl = "https://wa.me/5541984111121"
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(whatsappUrl))
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        // Safe fallback
                    }
                },
                containerColor = Color(0xFF25D366), // WhatsApp Green
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .padding(bottom = 8.dp, end = 8.dp)
                    .testTag("whatsapp_fab")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = "WhatsApp Chat",
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "FALE COM O DJ",
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Elegant High-Tech Header Section
            HeaderSection(
                listeners = listeners,
                playerState = playerState,
                sleepTimeLeft = sleepTimeLeft,
                skin = skin,
                onTimerClick = { /* No-op since we only have single player screen */ }
            )

            // Content Area displaying strictly the Web Radio Player
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                PlayerTab(viewModel = viewModel, skin = skin)
            }
        }
    }
}

@Composable
fun HeaderSection(
    listeners: Int,
    playerState: PlayerState,
    sleepTimeLeft: Int?,
    skin: ThemeSkin,
    onTimerClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = skin.cardColor),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, skin.primaryColor.copy(alpha = 0.15f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // App Title & Glowing Live Dot
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(
                                if (playerState is PlayerState.Playing) skin.primaryColor else Color.Gray
                            )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "DEFFINE RADIO",
                        color = skin.textColor,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.SansSerif
                    )
                }
                Text(
                    text = "A sintonia que te acompanha",
                    color = skin.textColor.copy(alpha = 0.6f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // Sleep Timer Countdown & Live Listeners Badge
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (sleepTimeLeft != null) {
                    val minutes = sleepTimeLeft / 60
                    val seconds = sleepTimeLeft % 60
                    val timeStr = String.format("%02d:%02d", minutes, seconds)
                    
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(skin.accentColor.copy(alpha = 0.2f))
                            .clickable { onTimerClick() }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = "Sleeper countdown",
                                tint = skin.accentColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = timeStr,
                                color = skin.accentColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }

                // Listeners count badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(skin.primaryColor.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Headset,
                            contentDescription = "Listeners",
                            tint = skin.primaryColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$listeners live",
                            color = skin.textColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DigitalClock(skin: ThemeSkin) {
    var timeText by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        while (true) {
            val cal = Calendar.getInstance()
            val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            timeText = sdf.format(cal.time)
            delay(1000)
        }
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .testTag("digital_clock_card"),
        colors = CardDefaults.cardColors(containerColor = Color.Black),
        border = BorderStroke(2.dp, skin.primaryColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "NO AR • TRANSMISSÃO",
                    color = skin.primaryColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "HORA LOCAL",
                    color = skin.textColor.copy(alpha = 0.6f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                // Pulsating LED Dot
                val infiniteTransition = rememberInfiniteTransition(label = "LedPulse")
                val alpha by infiniteTransition.animateFloat(
                    initialValue = 0.2f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(800, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "LedPulse"
                )
                
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .scale(1.2f)
                        .clip(CircleShape)
                        .background(skin.accentColor.copy(alpha = alpha))
                )
                Spacer(modifier = Modifier.width(10.dp))
                
                Text(
                    text = timeText,
                    color = skin.accentColor,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
fun PlayerTab(viewModel: RadioViewModel, skin: ThemeSkin) {
    val playerState by viewModel.playerState.collectAsState()
    val volume by viewModel.volume.collectAsState()
    val isMuted by viewModel.isMuted.collectAsState()
    val sleepTimeLeftState = viewModel.sleepTimeLeft.collectAsState()
    val sleepTimeLeft = sleepTimeLeftState.value

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Highlighted Clock display
        item {
            DigitalClock(skin = skin)
        }

        // High Quality DJ Alien Portrait Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f) // 1:1 perfect square aspect ratio for our generated DJ artwork
                    .clip(RoundedCornerShape(24.dp))
                    .border(BorderStroke(2.dp, skin.primaryColor), RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = skin.cardColor)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Load our custom DJ Alien image
                    Image(
                        painter = painterResource(id = R.drawable.img_alien_dj),
                        contentDescription = "DJ Alien - Deffine Web Radio",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    
                    // Dark glowing gradient vignette overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.5f),
                                        Color.Black.copy(alpha = 0.95f)
                                    )
                                )
                            )
                    )

                    // Floating Live Badge
                    Box(
                        modifier = Modifier
                            .padding(16.dp)
                            .align(Alignment.TopEnd)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF22C55E)) // Bright solid emerald green
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ESTÚDIO DJ",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                        }
                    }

                    // Display DJ Info
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(20.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(skin.primaryColor.copy(alpha = 0.2f))
                                .border(0.5.dp, skin.primaryColor, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "DJ ALIEN NO COMANDO 🛸",
                                color = skin.primaryColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.5.sp
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        Text(
                            text = "Deffine Web Radio",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = "Stream quality info",
                                tint = skin.accentColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "A4Studio Publicidade • 128 kbps Stereo",
                                color = skin.textColor.copy(alpha = 0.7f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Live Equalizer / Graphic waveform Section
        item {
            Spacer(modifier = Modifier.height(24.dp))
            EqualizerWaveform(playerState = playerState, skin = skin)
        }

        // Custom Turntable Deck
        item {
            Spacer(modifier = Modifier.height(24.dp))
            InteractiveTurntableDeck(viewModel = viewModel, skin = skin)
        }

        // Play/Pause/Stop Playback Controls Card
        item {
            Spacer(modifier = Modifier.height(24.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = skin.cardColor),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, skin.primaryColor.copy(alpha = 0.15f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Status subtitle description
                    Text(
                        text = when (playerState) {
                            is PlayerState.Stopped -> "Sintonizador Desconectado"
                            is PlayerState.Buffering -> "Conectando ao sinal..."
                            is PlayerState.Playing -> "Tocando transmissão ao vivo"
                            is PlayerState.Paused -> "Sintonizador Pausado"
                            is PlayerState.Error -> (playerState as PlayerState.Error).message
                        },
                        color = if (playerState is PlayerState.Error) Color.Red else skin.textColor.copy(alpha = 0.7f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Media Player Main Buttons Controls row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Stop button
                        IconButton(
                            onClick = { viewModel.stopRadio() },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(skin.textColor.copy(alpha = 0.1f)),
                            colors = IconButtonDefaults.iconButtonColors(contentColor = skin.textColor)
                        ) {
                            Icon(imageVector = Icons.Default.Stop, contentDescription = "Stop stream")
                        }

                        Spacer(modifier = Modifier.width(24.dp))

                        // Large Play/Pause Circular button with custom state-dependent pulse rings
                        val infiniteTransition = rememberInfiniteTransition(label = "Pulse")
                        val scaleFactor by infiniteTransition.animateFloat(
                            initialValue = 1f,
                            targetValue = 1.15f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1000, easing = LinearEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "Pulse"
                        )

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .scale(if (playerState is PlayerState.Playing) scaleFactor else 1f)
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(skin.primaryColor, skin.primaryColor.copy(alpha = 0.7f))
                                    )
                                )
                                .clickable {
                                    when (playerState) {
                                        is PlayerState.Playing -> viewModel.pauseRadio()
                                        is PlayerState.Paused -> viewModel.resumeRadio()
                                        is PlayerState.Stopped -> viewModel.playRadio()
                                        is PlayerState.Error -> viewModel.playRadio()
                                        is PlayerState.Buffering -> {} // ignore click when loading
                                    }
                                }
                                .testTag("play_pause_button")
                        ) {
                            if (playerState is PlayerState.Buffering) {
                                CircularProgressIndicator(
                                    color = skin.cardColor,
                                    modifier = Modifier.size(28.dp),
                                    strokeWidth = 3.dp
                                )
                            } else {
                                Icon(
                                    imageVector = if (playerState is PlayerState.Playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Play/Pause controller",
                                    tint = skin.cardColor,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(24.dp))

                        // Quick restart / Reconnect to Live Broadcast stream
                        IconButton(
                            onClick = { viewModel.playRadio() },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(skin.textColor.copy(alpha = 0.1f)),
                            colors = IconButtonDefaults.iconButtonColors(contentColor = skin.textColor)
                        ) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = "Sync Live stream")
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Custom neon-lime master volume fader control
                    LimeVolumeFader(
                        volume = volume,
                        isMuted = isMuted,
                        onVolumeChange = { viewModel.setVolume(it) },
                        onToggleMute = { viewModel.toggleMute() },
                        skin = skin
                    )
                }
            }
        }

        // Sleep timer interactive selector section
        item {
            Spacer(modifier = Modifier.height(20.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = skin.cardColor),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, skin.primaryColor.copy(alpha = 0.1f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Sleep Timer (Desligar Automático)",
                        color = skin.textColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val timerOptions = listOf(
                            null to "Off",
                            15 to "15m",
                            30 to "30m",
                            45 to "45m",
                            60 to "60m"
                        )

                        timerOptions.forEach { (minutes, label) ->
                            val isSelected = if (minutes == null) {
                                sleepTimeLeft == null
                            } else {
                                sleepTimeLeft != null && sleepTimeLeft / 60 in (minutes - 1)..minutes
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 4.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) skin.primaryColor else skin.textColor.copy(alpha = 0.05f)
                                    )
                                    .clickable { viewModel.setSleepTimer(minutes) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSelected) skin.cardColor else skin.textColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Theme skins skin switcher
        item {
            Spacer(modifier = Modifier.height(20.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = skin.cardColor),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, skin.primaryColor.copy(alpha = 0.1f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Personalizar Skin da Rádio",
                        color = skin.textColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ThemeSkin.values().forEach { selectSkin ->
                            val isSelected = selectSkin == skin

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 4.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) selectSkin.primaryColor.copy(alpha = 0.15f) else Color.Transparent
                                    )
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) selectSkin.primaryColor else selectSkin.textColor.copy(alpha = 0.1f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { viewModel.setThemeSkin(selectSkin) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    // Visual color dots preview
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(selectSkin.primaryColor))
                                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(selectSkin.accentColor))
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = selectSkin.themeName.split(" ").first(),
                                        color = skin.textColor,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun InteractiveTurntableDeck(viewModel: RadioViewModel, skin: ThemeSkin) {
    val playerState by viewModel.playerState.collectAsState()
    val isPlaying = playerState is PlayerState.Playing
    
    // Pitch speed adjustment (fine control multiplier)
    var pitchFactor by remember { mutableStateOf(1.0f) }
    
    // Rotation angle based on time and play state
    var manualAngle by remember { mutableStateOf(0f) }
    
    LaunchedEffect(isPlaying, pitchFactor) {
        if (isPlaying) {
            while (true) {
                delay(16) // ~60fps
                manualAngle = (manualAngle + 3f * pitchFactor) % 360f
            }
        }
    }

    // Vibration/scratch feedback offset
    var scratchOffsetX by remember { mutableStateOf(0f) }
    var scratchOffsetY by remember { mutableStateOf(0f) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = skin.cardColor),
        border = BorderStroke(1.5.dp, skin.primaryColor.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Deck Title / Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "DEFFINE PRO TURNTABLE",
                        color = skin.primaryColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = if (isPlaying) "VINIL EM ROTAÇÃO" else "STANDBY / PARADO",
                        color = skin.textColor.copy(alpha = 0.6f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                // Neon LED Indicator
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(
                            if (isPlaying) skin.accentColor else Color(0xFF334155)
                        )
                        .border(
                            width = 1.dp,
                            color = if (isPlaying) skin.primaryColor else Color.Transparent,
                            shape = CircleShape
                        )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Turntable Platter and Tonearm
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .offset(x = scratchOffsetX.dp, y = scratchOffsetY.dp),
                contentAlignment = Alignment.Center
            ) {
                // Platter background (the metal turntable body)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radius = size.minDimension / 2f
                    // Draw outer platter ring with dark metallic gradient
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF2D3748), Color(0xFF1A202C), Color(0xFF0F172A))
                        ),
                        radius = radius
                    )
                    // Platter dots/ridges (representing strobe speed indicators)
                    for (angle in 0 until 360 step 6) {
                        val rad = Math.toRadians(angle.toDouble())
                        val x = center.x + (radius - 4.dp.toPx()) * Math.cos(rad).toFloat()
                        val y = center.y + (radius - 4.dp.toPx()) * Math.sin(rad).toFloat()
                        drawCircle(
                            color = if (isPlaying && angle % 12 == 0) skin.primaryColor.copy(alpha = 0.8f) else Color(0xFF4A5568),
                            radius = 1.5.dp.toPx(),
                            center = Offset(x, y)
                        )
                    }
                }

                // Spinning Vinyl Disc
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .rotate(manualAngle)
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = {
                                    viewModel.triggerScratch()
                                    scratchOffsetX = (kotlin.random.Random.nextFloat() * 8f) - 4f
                                    scratchOffsetY = (kotlin.random.Random.nextFloat() * 8f) - 4f
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    // Scratch sound and physical movement
                                    if (Math.abs(dragAmount.x) + Math.abs(dragAmount.y) > 8f) {
                                        viewModel.triggerScratch()
                                        manualAngle = (manualAngle + dragAmount.x / 2f) % 360f
                                        scratchOffsetX = (kotlin.random.Random.nextFloat() * 10f) - 5f
                                        scratchOffsetY = (kotlin.random.Random.nextFloat() * 10f) - 5f
                                    }
                                },
                                onDragEnd = {
                                    scratchOffsetX = 0f
                                    scratchOffsetY = 0f
                                }
                            )
                        }
                        .testTag("vinyl_record"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val vRadius = size.minDimension / 2f
                        
                        // Main vinyl black body
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF111111), Color(0xFF050505), Color(0xFF181818))
                            ),
                            radius = vRadius
                        )
                        
                        // Circular groove ridges on Vinyl
                        for (groove in 12..90 step 8) {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.04f),
                                radius = groove.dp.toPx(),
                                style = Stroke(width = 0.5.dp.toPx())
                            )
                        }

                        // Shiny highlights reflecting neon lime colors
                        drawCircle(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    skin.primaryColor.copy(alpha = 0.12f),
                                    Color.Transparent,
                                    skin.accentColor.copy(alpha = 0.12f),
                                    Color.Transparent
                                )
                            ),
                            radius = vRadius
                        )

                        // Center paper label
                        drawCircle(
                            color = skin.backgroundColor,
                            radius = 32.dp.toPx()
                        )
                        drawCircle(
                            color = skin.primaryColor.copy(alpha = 0.15f),
                            radius = 32.dp.toPx(),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }

                    // Vinyl center text label (static orientation so it doesn't get dizzy, or rotated inside)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.rotate(-manualAngle) // keep label right side up for readability! So cool!
                    ) {
                        Text(
                            text = "DEFFINE",
                            color = skin.primaryColor,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "33 RPM",
                            color = skin.textColor.copy(alpha = 0.5f),
                            fontSize = 6.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Vinyl Spindle Pin
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color.White, Color.Gray)
                            )
                        )
                )

                // Tonearm stylus needle that drops onto record when playing
                // Pivot point is top-right of the turntable box
                val tonearmAngle by animateFloatAsState(
                    targetValue = if (isPlaying) 28f else 10f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
                    label = "Tonearm"
                )

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("tonearm")
                ) {
                    val pivotX = size.width - 24.dp.toPx()
                    val pivotY = 24.dp.toPx()
                    
                    // Draw Pivot Base
                    drawCircle(
                        color = Color(0xFF4A5568),
                        radius = 12.dp.toPx(),
                        center = Offset(pivotX, pivotY)
                    )
                    drawCircle(
                        color = Color(0xFF1A202C),
                        radius = 6.dp.toPx(),
                        center = Offset(pivotX, pivotY)
                    )

                    // Draw metallic arm rotating from pivot
                    val angleRad = Math.toRadians((90f + tonearmAngle).toDouble())
                    val armLength = 130.dp.toPx()
                    val endX = pivotX + armLength * Math.cos(angleRad).toFloat()
                    val endY = pivotY + armLength * Math.sin(angleRad).toFloat()

                    // Main arm line
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFFE2E8F0), Color(0xFF718096))
                        ),
                        start = Offset(pivotX, pivotY),
                        end = Offset(endX, endY),
                        strokeWidth = 3.dp.toPx()
                    )

                    // Draw cartridge/needle head shell at the end
                    val headLength = 14.dp.toPx()
                    val headAngleRad = angleRad + Math.toRadians(25.0)
                    val headEndX = endX + headLength * Math.cos(headAngleRad).toFloat()
                    val headEndY = endY + headLength * Math.sin(headAngleRad).toFloat()

                    drawLine(
                        color = Color(0xFF2D3748),
                        start = Offset(endX, endY),
                        end = Offset(headEndX, headEndY),
                        strokeWidth = 6.dp.toPx()
                    )

                    // Tiny stylus LED indicator on tip!
                    drawCircle(
                        color = if (isPlaying) skin.accentColor else Color(0xFF4A5568),
                        radius = 2.dp.toPx(),
                        center = Offset(headEndX, headEndY)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            
            // Scratch prompt text
            Text(
                text = "ARRASTE NO VINIL PARA FAZER SCRATCH! 🎚️",
                color = skin.primaryColor.copy(alpha = 0.8f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 4.dp)
            )

            // DJ Hardware Physical Control Buttons Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Classic DJ Square/Circle Button (START / STOP)
                Button(
                    onClick = {
                        if (isPlaying) {
                            viewModel.pauseRadio()
                        } else {
                            viewModel.playRadio()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPlaying) skin.primaryColor else Color(0xFF1E293B)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.5.dp, skin.primaryColor),
                    modifier = Modifier
                        .weight(1.1f)
                        .height(44.dp)
                        .testTag("turntable_start_stop")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Start Stop Turntable",
                            tint = if (isPlaying) skin.cardColor else skin.primaryColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isPlaying) "PARAR DECK" else "LIGAR DECK",
                            color = if (isPlaying) skin.cardColor else skin.primaryColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                // Instant manual FX Scratch Trigger Button
                Button(
                    onClick = { viewModel.triggerScratch() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF141712)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, skin.accentColor),
                    modifier = Modifier
                        .weight(1.1f)
                        .height(44.dp)
                        .testTag("turntable_instant_scratch")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FlashOn,
                            contentDescription = "Instant Scratch Effect",
                            tint = skin.accentColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "SCRATCH FX",
                            color = skin.accentColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                // PITCH RESET BUTTON
                Button(
                    onClick = { pitchFactor = 1.0f },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1C1F1A)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, skin.textColor.copy(alpha = 0.2f)),
                    modifier = Modifier
                        .weight(0.8f)
                        .height(44.dp)
                        .testTag("turntable_reset_pitch")
                ) {
                    Text(
                        text = "RESET %",
                        color = skin.textColor.copy(alpha = 0.8f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Pitch and VU meters controls card row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Pitch Factor controller
                Column(modifier = Modifier.weight(1.2f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Pitch (Velocidade)",
                            color = skin.textColor.copy(alpha = 0.7f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${String.format("%.1f", (pitchFactor - 1.0f) * 100)}%",
                            color = skin.primaryColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Slider(
                        value = pitchFactor,
                        onValueChange = { pitchFactor = it },
                        valueRange = 0.8f..1.2f,
                        colors = SliderDefaults.colors(
                            activeTrackColor = skin.primaryColor,
                            inactiveTrackColor = skin.textColor.copy(alpha = 0.1f),
                            thumbColor = skin.accentColor
                        )
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Interactive LED VU levels indicator
                Column(
                    modifier = Modifier.weight(0.8f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "VU DE ÁUDIO",
                        color = skin.textColor.copy(alpha = 0.7f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.height(32.dp)
                    ) {
                        val ledCount = 10
                        val animProgress = rememberInfiniteTransition(label = "VU")
                        
                        for (i in 0 until ledCount) {
                            val targetHeight = if (isPlaying) {
                                // Randomly animate led heights
                                val key by animProgress.animateFloat(
                                    initialValue = 0.1f,
                                    targetValue = 1.0f,
                                    animationSpec = infiniteRepeatable(
                                        animation = tween(200 + i * 50, easing = LinearEasing),
                                        repeatMode = RepeatMode.Reverse
                                    ),
                                    label = "VUBar_$i"
                                )
                                key * (1f - (Math.abs(i - 5) * 0.1f)) // curve peak in middle
                            } else {
                                0.05f
                            }

                            val active = (i.toFloat() / ledCount) < targetHeight
                            
                            Box(
                                modifier = Modifier
                                    .width(6.dp)
                                    .fillMaxHeight(fraction = i.toFloat() / ledCount + 0.1f)
                                    .clip(RoundedCornerShape(1.dp))
                                    .background(
                                        if (active) {
                                            if (i > 7) Color.Red else skin.primaryColor
                                        } else {
                                            Color(0xFF2D3748)
                                        }
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LimeVolumeFader(
    volume: Float,
    isMuted: Boolean,
    onVolumeChange: (Float) -> Unit,
    onToggleMute: () -> Unit,
    skin: ThemeSkin
) {
    val displayedVolume = if (isMuted) 0f else volume
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .background(Color(0xFF000000))
            .border(1.dp, skin.primaryColor.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        // Top row with status
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = when {
                        isMuted || volume == 0f -> Icons.Default.VolumeMute
                        volume < 0.4f -> Icons.Default.VolumeDown
                        else -> Icons.Default.VolumeUp
                    },
                    contentDescription = "Mute status",
                    tint = skin.primaryColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "FADER DE VOLUME MASTER",
                    color = skin.primaryColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
            }
            
            // Neon glowing Decibel or Percentage indicator
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFF141712))
                    .border(0.5.dp, skin.accentColor.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (isMuted) "MUTED" else "${(volume * 100).toInt()}% [${String.format("%.1f", (volume * 12f) - 12f)} dB]",
                    color = skin.accentColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tactile interactive fader track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("lime_volume_track"),
            contentAlignment = Alignment.CenterStart
        ) {
            // Background track design - glowing and tick marks
            Canvas(modifier = Modifier.fillMaxSize()) {
                val trackHeight = 8.dp.toPx()
                val y = size.height / 2f
                
                // Draw master empty slot / rail
                drawRoundRect(
                    color = Color(0xFF1E293B),
                    topLeft = Offset(0f, y - trackHeight / 2f),
                    size = Size(size.width, trackHeight),
                    cornerRadius = CornerRadius(trackHeight / 2f)
                )

                // Draw filled glow track part
                val fillWidth = size.width * displayedVolume
                if (fillWidth > 0) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(skin.primaryColor, skin.accentColor)
                        ),
                        topLeft = Offset(0f, y - trackHeight / 2f),
                        size = Size(fillWidth, trackHeight),
                        cornerRadius = CornerRadius(trackHeight / 2f)
                    )
                }

                // Draw hardware scale/tick marks (e.g., 11 tick marks from 0 to 10)
                val totalTicks = 11
                for (i in 0 until totalTicks) {
                    val tickX = (size.width / (totalTicks - 1)) * i
                    val isHighlighted = (i.toFloat() / (totalTicks - 1)) <= displayedVolume && !isMuted
                    
                    // Draw a tick line on top and bottom of the rail
                    drawLine(
                        color = if (isHighlighted) skin.accentColor.copy(alpha = 0.8f) else Color(0xFF475569),
                        start = Offset(tickX, y - 18.dp.toPx()),
                        end = Offset(tickX, y - 10.dp.toPx()),
                        strokeWidth = (if (i % 5 == 0) 2.dp else 1.dp).toPx()
                    )
                    
                    drawLine(
                        color = if (isHighlighted) skin.accentColor.copy(alpha = 0.8f) else Color(0xFF475569),
                        start = Offset(tickX, y + 10.dp.toPx()),
                        end = Offset(tickX, y + 18.dp.toPx()),
                        strokeWidth = (if (i % 5 == 0) 2.dp else 1.dp).toPx()
                    )
                }
            }

            // Real slider container for easy interaction
            Slider(
                value = displayedVolume,
                onValueChange = { onVolumeChange(it) },
                valueRange = 0f..1f,
                modifier = Modifier.fillMaxWidth(),
                colors = SliderDefaults.colors(
                    activeTrackColor = Color.Transparent, // hidden because custom canvas draws it
                    inactiveTrackColor = Color.Transparent,
                    thumbColor = Color.Transparent // We draw custom thumb/knob on top
                )
            )

            // Let's overlay an beautiful custom high-fidelity physical Knob at correct position
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val maxPx = constraints.maxWidth.toFloat()
                val thumbPositionX = maxPx * displayedVolume
                val density = LocalDensity.current
                val offsetDp = with(density) { (thumbPositionX).toDp() }

                Box(
                    modifier = Modifier
                        .offset(x = offsetDp - 14.dp)
                        .align(Alignment.CenterStart)
                        .size(28.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFFE2E8F0), Color(0xFF475569), Color(0xFF1E293B))
                            )
                        )
                        .border(1.5.dp, if (isMuted) Color.Gray else skin.primaryColor, RoundedCornerShape(6.dp))
                        .testTag("lime_volume_thumb")
                ) {
                    // Center fluorescent indicator line
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(3.dp)
                            .align(Alignment.Center)
                            .background(if (isMuted) Color.DarkGray else skin.accentColor)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Bottom utility action controls for volume: Mute switcher, Boost level (+3dB), half volume (50%)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // MUTE/UNMUTE GLOW SWITCH
            Button(
                onClick = { onToggleMute() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isMuted) Color(0xFF7F1D1D) else Color(0xFF141712)
                ),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(
                    1.dp,
                    if (isMuted) Color.Red else skin.primaryColor.copy(alpha = 0.5f)
                ),
                modifier = Modifier
                    .height(36.dp)
                    .testTag("mute_button_tactile")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (isMuted) Color.Red else skin.accentColor)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isMuted) "MUTED" else "ÁUDIO ATIVO",
                        color = if (isMuted) Color.White else skin.textColor.copy(alpha = 0.9f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            // Quick preset selectors
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                // 50% Preset
                Button(
                    onClick = { onVolumeChange(0.5f) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1C1F1A)),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(0.5.dp, skin.textColor.copy(alpha = 0.15f)),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text(
                        text = "50%",
                        color = skin.textColor.copy(alpha = 0.8f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Max/100% Preset
                Button(
                    onClick = { onVolumeChange(1.0f) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF141712)),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, skin.primaryColor.copy(alpha = 0.4f)),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text(
                        text = "MAX",
                        color = skin.primaryColor,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@Composable
fun EqualizerWaveform(playerState: PlayerState, skin: ThemeSkin) {
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    val animationProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(skin.cardColor)
            .border(BorderStroke(0.5.dp, skin.primaryColor.copy(alpha = 0.1f)), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val midY = height / 2f
            
            val isPlaying = playerState is PlayerState.Playing
            val barCount = 36
            val barWidth = 6.dp.toPx()
            val spacing = (width - (barCount * barWidth)) / (barCount + 1)

            // Draw animated equalizer vertical frequency bars
            for (i in 0 until barCount) {
                val x = spacing + i * (barWidth + spacing)
                
                // Frequency bar amplitude calculates using dynamic composite sine waves
                val amplitudeFactor = if (isPlaying) {
                    val phase = animationProgress + (i * 0.4f)
                    val value = sin(phase) * 0.4f + sin(phase * 2f) * 0.3f + 0.5f
                    value.coerceIn(0.1f, 1f)
                } else if (playerState is PlayerState.Buffering) {
                    val phase = animationProgress * 2f + (i * 0.15f)
                    (sin(phase) * 0.15f + 0.2f).coerceIn(0.05f, 0.4f)
                } else {
                    0.08f // resting flat state
                }

                val barHeight = (height * 0.8f) * amplitudeFactor
                val top = midY - (barHeight / 2f)
                
                drawRoundRect(
                    color = if (isPlaying) skin.primaryColor else skin.textColor.copy(alpha = 0.25f),
                    topLeft = Offset(x, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
            }
        }
    }
}

@Composable
fun ChatTab(viewModel: RadioViewModel, skin: ThemeSkin) {
    val messages by viewModel.chatMessages.collectAsState()
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    // Auto-scroll to the bottom of the feed when new messages arrive
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            coroutineScope.launch {
                listState.animateScrollToItem(messages.size - 1)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Mural de Recados & Bate-papo",
            color = skin.textColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        // Setup Nickname/Username configuration Row
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            colors = CardDefaults.cardColors(containerColor = skin.cardColor),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, skin.primaryColor.copy(alpha = 0.15f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Username field icon",
                    tint = skin.primaryColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                TextField(
                    value = viewModel.userNameInput,
                    onValueChange = { viewModel.userNameInput = it },
                    placeholder = { Text("Seu Nome (ex: Beto Operador)", color = skin.textColor.copy(alpha = 0.4f), fontSize = 13.sp) },
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = skin.textColor,
                        unfocusedTextColor = skin.textColor
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    textStyle = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold)
                )
            }
        }

        // Live Shoutouts Messages Feed Lazy List
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(skin.cardColor)
                .border(BorderStroke(0.5.dp, skin.primaryColor.copy(alpha = 0.1f)), RoundedCornerShape(12.dp))
        ) {
            if (messages.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Nenhuma mensagem enviada ainda.",
                        color = skin.textColor.copy(alpha = 0.5f),
                        fontSize = 13.sp
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages) { message ->
                        ChatBubble(message = message, skin = skin)
                    }
                }
            }
        }

        // Input message box field with trigger submission
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = viewModel.messageTextInput,
                onValueChange = { viewModel.messageTextInput = it },
                placeholder = { Text("Digite um recado ou peça uma música...", color = skin.textColor.copy(alpha = 0.4f), fontSize = 13.sp) },
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .border(BorderStroke(1.dp, skin.textColor.copy(alpha = 0.15f)), RoundedCornerShape(24.dp)),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = skin.cardColor,
                    unfocusedContainerColor = skin.cardColor,
                    focusedTextColor = skin.textColor,
                    unfocusedTextColor = skin.textColor,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                maxLines = 3,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    viewModel.sendMessage()
                    focusManager.clearFocus()
                    keyboardController?.hide()
                }),
                textStyle = TextStyle(fontSize = 14.sp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            FloatingActionButton(
                onClick = {
                    viewModel.sendMessage()
                    focusManager.clearFocus()
                    keyboardController?.hide()
                },
                containerColor = skin.primaryColor,
                contentColor = skin.cardColor,
                shape = CircleShape,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("send_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Enviar",
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage, skin: ThemeSkin) {
    val isUser = message.isUser
    val isDJ = message.isDJ

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        // Sender Name and custom badges
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            if (isDJ) {
                Box(
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(skin.accentColor)
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "DJ",
                        color = skin.backgroundColor,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Text(
                text = message.senderName,
                color = if (isDJ) skin.accentColor else skin.textColor.copy(alpha = 0.6f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = message.timestamp,
                color = skin.textColor.copy(alpha = 0.4f),
                fontSize = 9.sp
            )
        }

        // Message text bubble content
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 12.dp,
                        topEnd = 12.dp,
                        bottomStart = if (isUser) 12.dp else 0.dp,
                        bottomEnd = if (isUser) 0.dp else 12.dp
                    )
                )
                .background(
                    when {
                        isUser -> skin.primaryColor
                        isDJ -> skin.accentColor.copy(alpha = 0.15f)
                        else -> skin.textColor.copy(alpha = 0.05f)
                    }
                )
                .border(
                    width = if (isDJ) 1.dp else 0.dp,
                    color = if (isDJ) skin.accentColor.copy(alpha = 0.3f) else Color.Transparent,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(12.dp)
        ) {
            Text(
                text = message.text,
                color = if (isUser) skin.backgroundColor else skin.textColor,
                fontSize = 13.sp,
                fontWeight = if (isDJ) FontWeight.Medium else FontWeight.Normal
            )
        }
    }
}

@Composable
fun SoundboardTab(viewModel: RadioViewModel, skin: ThemeSkin) {
    val lastPlayedFX by viewModel.lastPlayedFX.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = "Efeitos de Som (DJ Sound FX Board)",
            color = skin.textColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        Text(
            text = "Toque nos botões para reproduzir efeitos de áudio sintetizados na hora!",
            color = skin.textColor.copy(alpha = 0.6f),
            fontSize = 12.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // soundboard interactive triggers grid
        val effects: List<Pair<SoundFXType, ImageVector>> = listOf(
            SoundFXType.Laser to Icons.Default.FlashOn,
            SoundFXType.Coin to Icons.Default.WorkspacePremium,
            SoundFXType.Airhorn to Icons.Default.Campaign,
            SoundFXType.Alarm to Icons.Default.NotificationsActive
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Rows grid of effects
            for (row in 0 until 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    for (col in 0 until 2) {
                        val index = row * 2 + col
                        if (index < effects.size) {
                            val (fx, icon) = effects[index]
                            val isActive = lastPlayedFX == fx

                            val animatedBgColor by animateColorAsState(
                                targetValue = if (isActive) skin.accentColor else skin.cardColor,
                                label = "bg"
                            )

                            val scale by animateFloatAsState(
                                targetValue = if (isActive) 1.08f else 1f,
                                label = "scale"
                            )

                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.2f)
                                    .scale(scale)
                                    .clickable { viewModel.triggerSoundFX(fx) },
                                colors = CardDefaults.cardColors(containerColor = animatedBgColor),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(
                                    width = if (isActive) 2.dp else 1.dp,
                                    color = if (isActive) skin.primaryColor else skin.primaryColor.copy(alpha = 0.15f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = fx.displayName,
                                        tint = if (isActive) skin.backgroundColor else skin.primaryColor,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = fx.displayName,
                                        color = if (isActive) skin.backgroundColor else skin.textColor,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Simulated Sound Visualizer / Wave details
        AnimatedVisibility(
            visible = lastPlayedFX != null,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(skin.accentColor.copy(alpha = 0.15f))
                    .border(BorderStroke(1.dp, skin.accentColor), RoundedCornerShape(12.dp))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = "Active FX",
                        tint = skin.accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Efeito Sintetizado: ${lastPlayedFX?.displayName} disparado!",
                        color = skin.textColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun ScheduleTab(viewModel: RadioViewModel, skin: ThemeSkin) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Grade de Programação Semanal",
            color = skin.textColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(viewModel.schedule) { program ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (program.isCurrent) 1.5.dp else 0.5.dp,
                            color = if (program.isCurrent) skin.accentColor else skin.textColor.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(12.dp)
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (program.isCurrent) skin.accentColor.copy(alpha = 0.05f) else skin.cardColor
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Hour indicator
                        Column(
                            modifier = Modifier
                                .width(90.dp)
                                .padding(end = 8.dp)
                        ) {
                            Text(
                                text = program.time,
                                color = if (program.isCurrent) skin.accentColor else skin.textColor.copy(alpha = 0.6f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Program Titles info
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = program.title,
                                    color = skin.textColor,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (program.isCurrent) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(skin.accentColor)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "NO AR",
                                            color = skin.backgroundColor,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = program.description,
                                color = skin.textColor.copy(alpha = 0.6f),
                                fontSize = 12.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun RadioBottomNavigation(
    currentTab: Int,
    onTabSelected: (Int) -> Unit,
    skin: ThemeSkin
) {
    NavigationBar(
        containerColor = skin.cardColor,
        tonalElevation = 8.dp,
        modifier = Modifier.testTag("bottom_navigation")
    ) {
        val navItems: List<Triple<Int, String, ImageVector>> = listOf(
            Triple(0, "Rádio Live", Icons.Default.Radio),
            Triple(1, "Bate-papo", Icons.Default.Chat),
            Triple(2, "Mesa de Som", Icons.Default.VolumeUp),
            Triple(3, "Programação", Icons.Default.ListAlt)
        )

        navItems.forEach { (index, label, icon) ->
            val isSelected = currentTab == index
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(index) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (isSelected) skin.cardColor else skin.textColor.copy(alpha = 0.6f)
                    )
                },
                label = {
                    Text(
                        text = label,
                        color = if (isSelected) skin.primaryColor else skin.textColor.copy(alpha = 0.6f),
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = skin.primaryColor,
                    selectedIconColor = skin.cardColor,
                    unselectedIconColor = skin.textColor.copy(alpha = 0.6f)
                )
            )
        }
    }
}
