package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class RadioViewModel : ViewModel() {

    // Radio stream URL
    val streamUrl = "https://azuracast.deffine.com.br/listen/deffine_web_radio/radio.mp3"

    // Theme skin state
    private val _themeSkin = MutableStateFlow(ThemeSkin.NeonWave)
    val themeSkin: StateFlow<ThemeSkin> = _themeSkin.asStateFlow()

    // Player State
    private val _playerState = MutableStateFlow<PlayerState>(PlayerState.Stopped)
    val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    // Volume level
    private val _volume = MutableStateFlow(0.8f)
    val volume: StateFlow<Float> = _volume.asStateFlow()

    // Mute state
    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    // Active tab (0 = Radio, 1 = Chat/Shoutouts, 2 = DJ FX Soundboard, 3 = Programação)
    private val _currentTab = MutableStateFlow(0)
    val currentTab: StateFlow<Int> = _currentTab.asStateFlow()

    // Sleep Timer states
    private val _sleepTimeLeft = MutableStateFlow<Int?>(null) // in seconds, null if off
    val sleepTimeLeft: StateFlow<Int?> = _sleepTimeLeft.asStateFlow()
    private var sleepTimerJob: Job? = null

    // Chat / Shoutout messages feed
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    // Listener count (fluctuating live)
    private val _listenerCount = MutableStateFlow(185)
    val listenerCount: StateFlow<Int> = _listenerCount.asStateFlow()

    // Sound FX playing state for visual indicators
    private val _lastPlayedFX = MutableStateFlow<SoundFXType?>(null)
    val lastPlayedFX: StateFlow<SoundFXType?> = _lastPlayedFX.asStateFlow()

    // Input fields state (held in ViewModel to prevent recomposition loss)
    var userNameInput by mutableStateOf("")
    var messageTextInput by mutableStateOf("")

    // Radio player manager instance
    private val playerManager = RadioPlayerManager { newState ->
        _playerState.value = newState
    }

    // Schedule programs
    val schedule = listOf(
        ScheduledProgram("08:00 - 12:00", "Matinal Deffine", "Músicas animadas para começar o dia com energia."),
        ScheduledProgram("12:00 - 14:00", "Almoço com Sucessos", "Clássicos memoráveis para acompanhar sua tarde."),
        ScheduledProgram("14:00 - 18:00", "Conexão Deffine", "A melhor trilha sonora para o seu ritmo de trabalho.", isCurrent = true),
        ScheduledProgram("18:00 - 22:00", "Deffine Sunset", "As melhores faixas de Pop, Rock e Eletrônica."),
        ScheduledProgram("22:00 - 02:00", "Lounge Night", "Som relaxante, chill e acústicos para acalmar a mente.")
    )

    init {
        loadPredefinedMessages()
        startListenerCounterUpdater()
    }

    private fun loadPredefinedMessages() {
        val now = System.currentTimeMillis()
        val format = SimpleDateFormat("HH:mm", Locale.getDefault())
        _chatMessages.value = listOf(
            ChatMessage("1", "Carlos Andrade", "Rádio nota 10! Som limpo e de qualidade! 🚀", format.format(Date(now - 1200000))),
            ChatMessage("2", "Beatriz Lima", "Mandem um abraço para a galera de Curitiba!", format.format(Date(now - 900000))),
            ChatMessage("3", "DJ Deffine", "Salve @Beatriz! Aquele abraço forte para Curitiba! Ligados na Deffine!", format.format(Date(now - 850000)), isDJ = true),
            ChatMessage("4", "Marcelo Santos", "Rádio Deffine é parceira de todo dia na operação!", format.format(Date(now - 500000))),
            ChatMessage("5", "Aline Silva", "Essa playlist está sensacional hoje! 👏🎶", format.format(Date(now - 200000)))
        )
    }

    private fun startListenerCounterUpdater() {
        viewModelScope.launch {
            while (true) {
                // Fluctuates slightly every 5 seconds
                delay(5000)
                val current = _listenerCount.value
                val diff = Random.nextInt(-3, 4) // change by -3 to +3
                _listenerCount.value = (current + diff).coerceIn(150, 250)
            }
        }
    }

    fun playRadio() {
        playerManager.play(streamUrl)
    }

    fun pauseRadio() {
        playerManager.pause()
    }

    fun resumeRadio() {
        playerManager.resume()
    }

    fun stopRadio() {
        playerManager.stop()
    }

    fun setVolume(vol: Float) {
        _volume.value = vol
        playerManager.setVolume(vol)
    }

    fun toggleMute() {
        val nextMute = !_isMuted.value
        _isMuted.value = nextMute
        playerManager.setMute(nextMute)
    }

    fun selectTab(index: Int) {
        _currentTab.value = index
    }

    fun setThemeSkin(skin: ThemeSkin) {
        _themeSkin.value = skin
    }

    // Set Sleep Timer duration (in minutes)
    fun setSleepTimer(minutes: Int?) {
        sleepTimerJob?.cancel()
        if (minutes == null) {
            _sleepTimeLeft.value = null
            return
        }
        
        val seconds = minutes * 60
        _sleepTimeLeft.value = seconds
        
        sleepTimerJob = viewModelScope.launch {
            var remaining = seconds
            while (remaining > 0) {
                delay(1000)
                remaining--
                _sleepTimeLeft.value = remaining
            }
            // Trigger auto shut-down when timer expires
            _sleepTimeLeft.value = null
            stopRadio()
        }
    }

    // Interactive Chat submission
    fun sendMessage() {
        val name = userNameInput.trim().ifEmpty { "Ouvinte Anônimo" }
        val text = messageTextInput.trim()
        if (text.isEmpty()) return

        val timestamp = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val userMsg = ChatMessage(
            id = System.currentTimeMillis().toString(),
            senderName = name,
            text = text,
            timestamp = timestamp,
            isUser = true
        )

        // Add user message
        _chatMessages.value = _chatMessages.value + userMsg
        
        // Clear input field
        messageTextInput = ""

        // Generate dynamic interactive replies with a short delay
        viewModelScope.launch {
            delay(1500 + Random.nextLong(1000, 2000)) // delay 1.5 - 3.5s
            
            val responseTimestamp = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            val lowerText = text.lowercase()
            
            val djReplies = listOf(
                "Massa demais, @$name! Valeu pela mensagem e por curtir com a gente! 📻💥",
                "Grande abraço, @$name! Playlist atualizada, já entra na sequência!",
                "Show de bola, @$name! Deffine Radio na sintonia da sua rotina!",
                "Alô @$name! Recado recebido! Quem move a Deffine são vocês! 🚀"
            )

            val listenerReplies = listOf(
                "E aí @$name, seja bem-vindo ao chat da Deffine!",
                "Verdade, rádio de respeito! Abraço pra todo mundo!",
                "Tô ligado por aqui também! Sonzeira pura!",
                "Qualidade máxima de áudio! Top!"
            )

            val autoMessage = when {
                lowerText.contains("olá") || lowerText.contains("oi") || lowerText.contains("salve") || lowerText.contains("bom dia") || lowerText.contains("boa tarde") -> {
                    ChatMessage(
                        id = System.currentTimeMillis().toString(),
                        senderName = "DJ Deffine",
                        text = "Salve, salve @$name! Muito bom ter você por aqui! Fica à vontade para curtir! ⚡🎧",
                        timestamp = responseTimestamp,
                        isDJ = true
                    )
                }
                lowerText.contains("música") || lowerText.contains("toca") || lowerText.contains("playlist") || lowerText.contains("pedir") -> {
                    ChatMessage(
                        id = System.currentTimeMillis().toString(),
                        senderName = "DJ Deffine",
                        text = "Anotado, @$name! Pedido registrado com sucesso. Já coloco na fila de reprodução! 🎸",
                        timestamp = responseTimestamp,
                        isDJ = true
                    )
                }
                else -> {
                    // Random response from either DJ or a listener
                    if (Random.nextBoolean()) {
                        ChatMessage(
                            id = System.currentTimeMillis().toString(),
                            senderName = "DJ Deffine",
                            text = djReplies.random(),
                            timestamp = responseTimestamp,
                            isDJ = true
                        )
                    } else {
                        val fellowListeners = listOf("Renato M.", "Sílvia Costa", "Lucas Metal", "Thiago Cabine")
                        ChatMessage(
                            id = System.currentTimeMillis().toString(),
                            senderName = fellowListeners.random(),
                            text = listenerReplies.random(),
                            timestamp = responseTimestamp
                        )
                    }
                }
            }
            
            _chatMessages.value = _chatMessages.value + autoMessage
        }
    }

    // Play synthesized Sound FX
    fun triggerSoundFX(type: SoundFXType) {
        viewModelScope.launch {
            _lastPlayedFX.value = type
            when (type) {
                SoundFXType.Laser -> SoundSynthesizer.playLaser()
                SoundFXType.Coin -> SoundSynthesizer.playCoin()
                SoundFXType.Airhorn -> SoundSynthesizer.playAirhorn()
                SoundFXType.Alarm -> SoundSynthesizer.playAlarm()
            }
            // Reset state highlight after a short animation time
            delay(1000)
            if (_lastPlayedFX.value == type) {
                _lastPlayedFX.value = null
            }
        }
    }

    fun triggerScratch() {
        viewModelScope.launch {
            SoundSynthesizer.playScratch()
        }
    }

    override fun onCleared() {
        super.onCleared()
        sleepTimerJob?.cancel()
        playerManager.stop()
    }
}
