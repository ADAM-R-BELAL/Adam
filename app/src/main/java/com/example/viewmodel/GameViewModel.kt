package com.example.viewmodel

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.GameAudioManager
import com.example.data.local.BoosterKind
import com.example.data.local.DailyRewardDef
import com.example.data.local.EconomyConfig
import com.example.data.local.GameRepository
import com.example.data.local.LevelProgressEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.SugarBloomDatabase
import com.example.game.BOARD_SIZE
import com.example.game.BlastBeam
import com.example.game.BoosterTool
import com.example.game.CandyColor
import com.example.game.Cell
import com.example.game.ClearStepResult
import com.example.game.GridPos
import com.example.game.LevelConfig
import com.example.game.LevelGenerator
import com.example.game.MatchEngine
import com.example.game.ObjectiveType
import com.example.game.ObstacleType
import com.example.ui.components.ActiveShockwave
import com.example.ui.components.FloatingTextItem
import com.example.ui.components.ParticleItem
import com.example.ui.components.candyPalette
import com.example.ui.components.spawnBurstParticles
import com.example.ui.theme.HoneyGold
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong

sealed interface AppScreen {
    data object Splash : AppScreen
    data object Home : AppScreen
    data object LevelMap : AppScreen
    data object Game : AppScreen
    data object Shop : AppScreen
    data object DailyRewards : AppScreen
    data object Profile : AppScreen
    data object Settings : AppScreen
}

enum class GameOutcome {
    PLAYING,
    WON,
    LOST,
}

data class SwapAnimState(
    val from: GridPos,
    val to: GridPos,
    val progress: Float, // 0..1
)

data class ActiveGameState(
    val levelConfig: LevelConfig,
    val board: List<List<Cell>>,
    val movesLeft: Int,
    val score: Int = 0,
    val frostRemaining: Int = 0,
    val chocolateRemaining: Int = 0,
    val colorCollected: Map<CandyColor, Int> = emptyMap(),
    val selectedCell: GridPos? = null,
    val hintPair: Pair<GridPos, GridPos>? = null,
    val activeTool: BoosterTool = BoosterTool.NONE,
    val comboCount: Int = 0,
    val isBusy: Boolean = false,
    val isPaused: Boolean = false,
    val outcome: GameOutcome = GameOutcome.PLAYING,
    val earnedStars: Int = 0,
    val earnedCoins: Int = 0,
    val isNewBest: Boolean = false,
    val swapAnim: SwapAnimState? = null,
    val fallingOffset: Float = 0f,
    val clearingCells: Set<GridPos> = emptySet(),
    val clearScale: Float = 1f,
    val shakeIntensity: Float = 0f,
    val shakeTrigger: Long = 0L,
    val particles: List<ParticleItem> = emptyList(),
    val beams: List<BlastBeam> = emptyList(),
    val beamProgress: Float = 0f,
    val shockwaves: List<ActiveShockwave> = emptyList(),
    val floatingTexts: List<FloatingTextItem> = emptyList(),
) {
    fun currentStarsEarned(): Int = when {
        score >= levelConfig.star3 -> 3
        score >= levelConfig.star2 -> 2
        score >= levelConfig.star1 -> 1
        else -> 0
    }

    fun objectivesProgressText(index: Int): Int {
        val obj = levelConfig.objectives.getOrNull(index) ?: return 0
        return when (obj.type) {
            ObjectiveType.SCORE -> (obj.targetCount - score).coerceAtLeast(0)
            ObjectiveType.CLEAR_FROST -> frostRemaining.coerceAtLeast(0)
            ObjectiveType.CLEAR_CHOCOLATE -> chocolateRemaining.coerceAtLeast(0)
            ObjectiveType.COLLECT_COLOR -> {
                val got = obj.targetColor?.let { colorCollected[it] ?: 0 } ?: 0
                (obj.targetCount - got).coerceAtLeast(0)
            }
        }
    }

    fun areAllObjectivesMet(): Boolean = levelConfig.objectives.all { obj ->
        when (obj.type) {
            ObjectiveType.SCORE -> score >= obj.targetCount
            ObjectiveType.CLEAR_FROST -> frostRemaining <= 0
            ObjectiveType.CLEAR_CHOCOLATE -> chocolateRemaining <= 0
            ObjectiveType.COLLECT_COLOR -> {
                val got = obj.targetColor?.let { colorCollected[it] ?: 0 } ?: 0
                got >= obj.targetCount
            }
        }
    }
}

data class WheelPrizeInfo(
    val sliceIndex: Int,
    val titleAr: String,
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val db = SugarBloomDatabase.getInstance(application)
    private val repository = GameRepository(db.gameDao())
    private val engine = MatchEngine()
    val audio = GameAudioManager(application)

    private val _screen = MutableStateFlow<AppScreen>(AppScreen.Splash)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _profile = MutableStateFlow(PlayerProfileEntity())
    val profile: StateFlow<PlayerProfileEntity> = _profile.asStateFlow()

    private val _levels = MutableStateFlow<List<LevelProgressEntity>>(emptyList())
    val levels: StateFlow<List<LevelProgressEntity>> = _levels.asStateFlow()

    private val _nextLifeText = MutableStateFlow<String?>(null)
    val nextLifeText: StateFlow<String?> = _nextLifeText.asStateFlow()

    private val _gameState = MutableStateFlow<ActiveGameState?>(null)
    val gameState: StateFlow<ActiveGameState?> = _gameState.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _showNoLivesDialog = MutableStateFlow(false)
    val showNoLivesDialog: StateFlow<Boolean> = _showNoLivesDialog.asStateFlow()

    private val _previewLevelConfig = MutableStateFlow<LevelConfig?>(null)
    val previewLevelConfig: StateFlow<LevelConfig?> = _previewLevelConfig.asStateFlow()

    private val _claimedDailyReward = MutableStateFlow<DailyRewardDef?>(null)
    val claimedDailyReward: StateFlow<DailyRewardDef?> = _claimedDailyReward.asStateFlow()

    private val _wheelPrize = MutableStateFlow<WheelPrizeInfo?>(null)
    val wheelPrize: StateFlow<WheelPrizeInfo?> = _wheelPrize.asStateFlow()

    private var fxJob: Job? = null
    private var hintJob: Job? = null
    private val floatIdGen = AtomicLong(1L)

    val wheelSlices = listOf(
        "80 عملة",
        "مطرقة حلوى",
        "150 عملة",
        "شحن أرواح",
        "قنبلة ألوان",
        "خلط ×2",
    )

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
        viewModelScope.launch {
            repository.profileFlow.collect { p ->
                _profile.value = p
                audio.updateSettings(p.soundEnabled, p.musicEnabled, p.vibrationEnabled)
            }
        }
        viewModelScope.launch {
            repository.levelsFlow.collect { list ->
                _levels.value = list
            }
        }
        viewModelScope.launch {
            while (isActive) {
                val p = _profile.value
                if (p.lives < p.maxLives) {
                    val refreshed = repository.refreshLivesIfNeeded()
                    val remainingMs = repository.millisUntilNextLife(refreshed)
                    val totalSec = (remainingMs / 1000L).coerceAtLeast(0L)
                    val mm = totalSec / 60L
                    val ss = totalSec % 60L
                    _nextLifeText.value = "%d:%02d".format(mm, ss)
                } else {
                    _nextLifeText.value = null
                }
                delay(1000L)
            }
        }
    }

    fun finishSplash() {
        if (_screen.value == AppScreen.Splash) {
            _screen.value = AppScreen.Home
            if (_profile.value.musicEnabled) {
                audio.startMusic()
            }
        }
    }

    fun navigateTo(target: AppScreen) {
        audio.playButtonClick()
        _previewLevelConfig.value = null
        _screen.value = target
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    private fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun highestUnlockedLevel(): Int {
        return _levels.value.filter { it.unlocked }.maxOfOrNull { it.levelId } ?: 1
    }

    fun totalStars(): Int = _levels.value.sumOf { it.stars }

    fun completedLevelsCount(): Int = _levels.value.count { it.stars > 0 }

    fun openLevelPreview(levelId: Int) {
        audio.playButtonClick()
        val entry = _levels.value.firstOrNull { it.levelId == levelId }
        if (entry != null && !entry.unlocked) {
            showToast("أكمل المرحلة السابقة لفتح هذه المرحلة")
            return
        }
        _previewLevelConfig.value = LevelGenerator.getLevelConfig(levelId)
    }

    fun dismissLevelPreview() {
        _previewLevelConfig.value = null
    }

    fun dismissNoLivesDialog() {
        _showNoLivesDialog.value = false
    }

    fun playHighestUnlockedLevel() {
        startLevel(highestUnlockedLevel())
    }

    fun startLevel(levelId: Int) {
        audio.playButtonClick()
        _previewLevelConfig.value = null
        viewModelScope.launch {
            val current = repository.refreshLivesIfNeeded()
            if (current.lives <= 0) {
                _showNoLivesDialog.value = true
                return@launch
            }
            val config = LevelGenerator.getLevelConfig(levelId)
            val board = engine.createPlayableBoard(config)
            val frost = countFrostLayers(board)
            val choco = countChocolate(board)
            _gameState.value = ActiveGameState(
                levelConfig = config,
                board = board,
                movesLeft = config.moves,
                frostRemaining = frost,
                chocolateRemaining = choco,
            )
            _screen.value = AppScreen.Game
            scheduleHint()
        }
    }

    fun restartCurrentLevel() {
        val currentId = _gameState.value?.levelConfig?.id ?: return
        startLevel(currentId)
    }

    fun startNextLevel() {
        val nextId = ((_gameState.value?.levelConfig?.id ?: 1) + 1).coerceAtMost(EconomyConfig.TOTAL_LEVELS)
        startLevel(nextId)
    }

    fun togglePause(pause: Boolean) {
        audio.playButtonClick()
        _gameState.update { it?.copy(isPaused = pause) }
    }

    fun exitGameToMap() {
        audio.playButtonClick()
        hintJob?.cancel()
        fxJob?.cancel()
        _gameState.value = null
        _screen.value = AppScreen.LevelMap
    }

    fun exitGameToHome() {
        audio.playButtonClick()
        hintJob?.cancel()
        fxJob?.cancel()
        _gameState.value = null
        _screen.value = AppScreen.Home
    }

    fun onCellTap(pos: GridPos) {
        val gs = _gameState.value ?: return
        if (gs.isBusy || gs.isPaused || gs.outcome != GameOutcome.PLAYING) return
        val cell = gs.board.getOrNull(pos.row)?.getOrNull(pos.col) ?: return
        if (!cell.active) return

        // Handle active booster tool targeting
        when (gs.activeTool) {
            BoosterTool.HAMMER -> {
                useHammerAt(pos)
                return
            }
            BoosterTool.COLOR_BOMB -> {
                useColorBombAt(pos)
                return
            }
            BoosterTool.NONE -> Unit
        }

        if (cell.obstacle == ObstacleType.CHOCOLATE || cell.obstacle == ObstacleType.LOCKED || cell.candy == null) {
            audio.playInvalidSwap()
            return
        }

        val sel = gs.selectedCell
        if (sel == null) {
            audio.playButtonClick()
            _gameState.update { it?.copy(selectedCell = pos, hintPair = null) }
            scheduleHint()
        } else if (sel == pos) {
            _gameState.update { it?.copy(selectedCell = null) }
        } else if (kotlin.math.abs(sel.row - pos.row) + kotlin.math.abs(sel.col - pos.col) == 1) {
            attemptSwap(sel, pos)
        } else {
            audio.playButtonClick()
            _gameState.update { it?.copy(selectedCell = pos, hintPair = null) }
            scheduleHint()
        }
    }

    fun attemptSwap(from: GridPos, to: GridPos) {
        val gs = _gameState.value ?: return
        if (gs.isBusy || gs.isPaused || gs.outcome != GameOutcome.PLAYING) return
        if (!engine.canSwapCells(gs.board, from, to)) {
            audio.playInvalidSwap()
            _gameState.update { it?.copy(selectedCell = null) }
            return
        }
        hintJob?.cancel()
        viewModelScope.launch {
            _gameState.update { it?.copy(isBusy = true, selectedCell = null, hintPair = null) }
            audio.playSwap()

            // Animate forward swap
            animateSwap(from, to, forward = true)

            val currState = _gameState.value ?: return@launch
            val candyA = currState.board[from.row][from.col].candy
            val candyB = currState.board[to.row][to.col].candy
            val isCombo = engine.isSpecialCombo(candyA, candyB)
            val valid = engine.isValidMove(currState.board, from, to)

            if (!valid) {
                audio.playInvalidSwap()
                animateSwap(from, to, forward = false)
                _gameState.update { it?.copy(swapAnim = null, isBusy = false) }
                scheduleHint()
                return@launch
            }

            // Valid move! Swap board & consume 1 move
            val swappedBoard = engine.swap(currState.board, from, to)
            _gameState.update {
                it?.copy(
                    board = swappedBoard,
                    movesLeft = (it.movesLeft - 1).coerceAtLeast(0),
                    swapAnim = null,
                    comboCount = 0,
                )
            }

            if (isCombo) {
                val res = engine.resolveSpecialSwapCombo(swappedBoard, from, to, comboStep = 1)
                applyClearAndCascade(res, startCombo = 1)
            } else {
                val res = engine.resolveMatches(swappedBoard, preferredPivot = to, secondaryPivot = from, comboStep = 1)
                if (res != null) {
                    applyClearAndCascade(res, startCombo = 1)
                }
            }
        }
    }

    private suspend fun animateSwap(from: GridPos, to: GridPos, forward: Boolean) {
        val steps = 8
        for (i in 1..steps) {
            val t = i.toFloat() / steps
            val p = if (forward) t else (1f - t)
            _gameState.update { it?.copy(swapAnim = SwapAnimState(from, to, p)) }
            delay(18L)
        }
    }

    private suspend fun applyClearAndCascade(firstResult: ClearStepResult, startCombo: Int) {
        var currResult: ClearStepResult? = firstResult
        var combo = startCombo

        while (currResult != null) {
            val res = currResult
            val isSpecial = res.beams.isNotEmpty() || res.explosionCenters.isNotEmpty()
            if (isSpecial) {
                audio.playSpecialBlast()
            } else {
                audio.playMatchPop(combo)
            }

            // Spawn juicy particles, laser beams, shockwaves & floating score popup
            emitClearEffects(res)

            // Brief pop shrink animation
            _gameState.update {
                it?.copy(
                    clearingCells = res.clearedPositions,
                    clearScale = 1f,
                    comboCount = combo,
                    shakeIntensity = res.shakeIntensity,
                    shakeTrigger = if (res.shakeIntensity > 0f) it.shakeTrigger + 1L else it.shakeTrigger,
                )
            }
            for (step in 1..5) {
                _gameState.update { it?.copy(clearScale = 1f - step * 0.16f) }
                delay(24L)
            }

            // Update board state & score/objectives
            _gameState.update { st ->
                if (st == null) return@update null
                val mergedColors = st.colorCollected.toMutableMap()
                res.colorCountsCleared.forEach { (col, cnt) ->
                    mergedColors[col] = (mergedColors[col] ?: 0) + cnt
                }
                st.copy(
                    board = res.boardAfterClear,
                    clearingCells = emptySet(),
                    clearScale = 1f,
                    score = st.score + res.pointsEarned,
                    frostRemaining = countFrostLayers(res.boardAfterClear),
                    chocolateRemaining = countChocolate(res.boardAfterClear),
                    colorCollected = mergedColors,
                    fallingOffset = 1f,
                )
            }

            // Gravity & refill
            val afterClearState = _gameState.value ?: break
            val refilled = engine.applyGravityAndRefill(afterClearState.board, afterClearState.levelConfig.colorsCount)
            _gameState.update { it?.copy(board = refilled, fallingOffset = 1f) }
            for (step in 1..6) {
                val frac = 1f - step / 6f
                _gameState.update { it?.copy(fallingOffset = frac * frac) }
                delay(22L)
            }
            _gameState.update { it?.copy(fallingOffset = 0f) }

            combo++
            currResult = engine.resolveMatches(refilled, comboStep = combo)
        }

        // Check win / loss / deadlock
        val endState = _gameState.value ?: return
        if (endState.areAllObjectivesMet()) {
            handleVictory(endState)
        } else if (endState.movesLeft <= 0) {
            handleDefeat(endState)
        } else {
            // Ensure playable move always exists
            var nextBoard = endState.board
            if (engine.findValidMove(nextBoard) == null) {
                nextBoard = engine.shuffleBoard(nextBoard, endState.levelConfig.colorsCount)
                showToast("تم خلط اللوحة تلقائياً")
            }
            _gameState.update { it?.copy(board = nextBoard, isBusy = false) }
            scheduleHint()
        }
    }

    private suspend fun handleVictory(state: ActiveGameState) {
        val bonus = state.movesLeft * 250
        val finalScore = state.score + bonus
        val earnedStars = when {
            finalScore >= state.levelConfig.star3 -> 3
            finalScore >= state.levelConfig.star2 -> 2
            else -> 1
        }
        val coinsEarned = state.levelConfig.coinsReward + (earnedStars * 10)
        val prevBest = _levels.value.firstOrNull { it.levelId == state.levelConfig.id }?.bestScore ?: 0
        val isNewBest = finalScore > prevBest

        if (bonus > 0) {
            addFloatingText("+${bonus} مكافأة!", 0.5f, 0.45f, HoneyGold, isBig = true)
        }
        audio.playVictoryFanfare()
        repository.recordLevelVictory(
            levelId = state.levelConfig.id,
            score = finalScore,
            stars = earnedStars,
            coinsReward = coinsEarned,
        )
        _gameState.update {
            it?.copy(
                score = finalScore,
                earnedStars = earnedStars,
                earnedCoins = coinsEarned,
                isNewBest = isNewBest,
                outcome = GameOutcome.WON,
                isBusy = false,
            )
        }
    }

    private suspend fun handleDefeat(state: ActiveGameState) {
        audio.playDefeatTone()
        repository.consumeLife()
        repository.recordLevelScoreOnDefeat(state.levelConfig.id, state.score)
        _gameState.update {
            it?.copy(
                outcome = GameOutcome.LOST,
                isBusy = false,
            )
        }
    }

    fun continueWithCoinsAfterLoss() {
        val gs = _gameState.value ?: return
        viewModelScope.launch {
            val ok = repository.spendCoinsForContinue()
            if (!ok) {
                showToast("عملاتك غير كافية (+5 حركات بـ ${EconomyConfig.CONTINUE_MOVES_COST} عملة)")
                return@launch
            }
            audio.playVictoryFanfare()
            _gameState.update {
                it?.copy(
                    movesLeft = it.movesLeft + 5,
                    outcome = GameOutcome.PLAYING,
                    isBusy = false,
                )
            }
            scheduleHint()
        }
    }

    fun activateBooster(kind: BoosterKind) {
        val gs = _gameState.value ?: return
        if (gs.isBusy || gs.isPaused || gs.outcome != GameOutcome.PLAYING) return
        val p = _profile.value
        val count = when (kind) {
            BoosterKind.HAMMER -> p.hammerCount
            BoosterKind.COLOR_BOMB -> p.bombCount
            BoosterKind.SHUFFLE -> p.shuffleCount
            BoosterKind.EXTRA_MOVES -> p.extraMovesCount
        }
        if (count <= 0) {
            showToast("نفد هذا المعزز! يمكنك شراؤه من المتجر")
            return
        }
        audio.playButtonClick()
        when (kind) {
            BoosterKind.HAMMER -> {
                val toggle = if (gs.activeTool == BoosterTool.HAMMER) BoosterTool.NONE else BoosterTool.HAMMER
                _gameState.update { it?.copy(activeTool = toggle, selectedCell = null) }
                if (toggle == BoosterTool.HAMMER) showToast("اختر قطعة لتحطيمها بالمطرقة")
            }
            BoosterKind.COLOR_BOMB -> {
                val toggle = if (gs.activeTool == BoosterTool.COLOR_BOMB) BoosterTool.NONE else BoosterTool.COLOR_BOMB
                _gameState.update { it?.copy(activeTool = toggle, selectedCell = null) }
                if (toggle == BoosterTool.COLOR_BOMB) showToast("اختر مكاناً لزرع قنبلة الألوان")
            }
            BoosterKind.SHUFFLE -> {
                viewModelScope.launch {
                    if (repository.consumeBooster(BoosterKind.SHUFFLE)) {
                        val shuffled = engine.shuffleBoard(gs.board, gs.levelConfig.colorsCount)
                        audio.playSpecialBlast()
                        addFloatingText("خلط ذكي!", 0.5f, 0.5f, Color.White, isBig = true)
                        _gameState.update { it?.copy(board = shuffled, selectedCell = null, hintPair = null) }
                        scheduleHint()
                    }
                }
            }
            BoosterKind.EXTRA_MOVES -> {
                viewModelScope.launch {
                    if (repository.consumeBooster(BoosterKind.EXTRA_MOVES)) {
                        audio.playMatchPop(5)
                        addFloatingText("+5 حركات!", 0.5f, 0.35f, HoneyGold, isBig = true)
                        _gameState.update { it?.copy(movesLeft = it.movesLeft + 5) }
                    }
                }
            }
        }
    }

    private fun useHammerAt(pos: GridPos) {
        val gs = _gameState.value ?: return
        viewModelScope.launch {
            val res = engine.clearSingleCellHammer(gs.board, pos)
            if (res == null) {
                showToast("اختر خلية تحتوي على حلوى أو عائق")
                return@launch
            }
            if (!repository.consumeBooster(BoosterKind.HAMMER)) return@launch
            _gameState.update { it?.copy(activeTool = BoosterTool.NONE, isBusy = true) }
            applyClearAndCascade(res, startCombo = 1)
        }
    }

    private fun useColorBombAt(pos: GridPos) {
        val gs = _gameState.value ?: return
        viewModelScope.launch {
            val cell = gs.board[pos.row][pos.col]
            if (cell.obstacle == ObstacleType.CHOCOLATE) {
                showToast("لا يمكن وضع القنبلة على الشوكولاتة")
                return@launch
            }
            if (!repository.consumeBooster(BoosterKind.COLOR_BOMB)) return@launch
            val updated = engine.plantColorBomb(gs.board, pos)
            audio.playMatchPop(6)
            addFloatingText("قنبلة جاهزة!", 0.5f, 0.45f, HoneyGold, isBig = true)
            _gameState.update { it?.copy(board = updated, activeTool = BoosterTool.NONE) }
        }
    }

    fun buyBooster(kind: BoosterKind) {
        viewModelScope.launch {
            if (repository.buyBooster(kind)) {
                audio.playMatchPop(4)
                showToast("تم شراء ${kind.titleAr}")
            } else {
                audio.playInvalidSwap()
                showToast("عملاتك الذهبية غير كافية")
            }
        }
    }

    fun buyMegaBundle() {
        viewModelScope.launch {
            if (repository.buyMegaBundle()) {
                audio.playVictoryFanfare()
                showToast("تم شراء الحزمة الملكية بنجاح!")
            } else {
                audio.playInvalidSwap()
                showToast("عملاتك الذهبية غير كافية")
            }
        }
    }

    fun refillLives() {
        viewModelScope.launch {
            if (repository.refillLivesWithCoins()) {
                audio.playVictoryFanfare()
                _showNoLivesDialog.value = false
                showToast("تم شحن جميع الأرواح!")
            } else if (_profile.value.lives >= _profile.value.maxLives) {
                showToast("الأرواح ممتلئة بالفعل!")
            } else {
                audio.playInvalidSwap()
                showToast("تحتاج إلى ${EconomyConfig.REFILL_LIVES_COST} عملة")
            }
        }
    }

    fun claimDailyReward() {
        viewModelScope.launch {
            val reward = repository.claimDailyReward()
            if (reward != null) {
                audio.playVictoryFanfare()
                _claimedDailyReward.value = reward
            } else {
                showToast("لقد استلمت مكافأة اليوم بالفعل")
            }
        }
    }

    fun dismissDailyRewardDialog() {
        _claimedDailyReward.value = null
    }

    fun isDailyClaimAvailable(): Boolean =
        _profile.value.lastDailyClaimDay != repository.currentEpochDay()

    fun isWheelSpinAvailable(): Boolean =
        _profile.value.lastSpinDay != repository.currentEpochDay()

    fun onWheelSpinFinished(sliceIndex: Int) {
        viewModelScope.launch {
            repository.grantWheelReward(sliceIndex)
            audio.playVictoryFanfare()
            _wheelPrize.value = WheelPrizeInfo(sliceIndex, wheelSlices[sliceIndex % wheelSlices.size])
        }
    }

    fun dismissWheelPrize() {
        _wheelPrize.value = null
    }

    fun updatePlayerName(name: String) {
        viewModelScope.launch {
            repository.updateDisplayName(name)
            showToast("تم حفظ الاسم")
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateAudioSettings(sound = enabled) }
    }

    fun setMusicEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateAudioSettings(music = enabled) }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateAudioSettings(vibration = enabled) }
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            _gameState.value = null
            showToast("تمت إعادة ضبط التقدم")
            _screen.value = AppScreen.Home
        }
    }

    private fun scheduleHint() {
        hintJob?.cancel()
        hintJob = viewModelScope.launch {
            delay(4500L)
            val gs = _gameState.value ?: return@launch
            if (!gs.isBusy && !gs.isPaused && gs.outcome == GameOutcome.PLAYING) {
                val hint = engine.findValidMove(gs.board)
                _gameState.update { it?.copy(hintPair = hint) }
            }
        }
    }

    private fun emitClearEffects(res: ClearStepResult) {
        val newParticles = mutableListOf<ParticleItem>()
        res.clearedCandies.take(18).forEach { (pos, candy) ->
            val nx = (pos.col + 0.5f) / BOARD_SIZE
            val ny = (pos.row + 0.5f) / BOARD_SIZE
            newParticles += spawnBurstParticles(nx, ny, candy.color, count = 6)
        }
        val newWaves = res.explosionCenters.map { (pos, color) ->
            val (_, main, _) = candyPalette(color)
            ActiveShockwave(
                x = (pos.col + 0.5f) / BOARD_SIZE,
                y = (pos.row + 0.5f) / BOARD_SIZE,
                color = main,
                progress = 0f,
            )
        }
        val centerPos = res.clearedPositions.firstOrNull() ?: GridPos(4, 4)
        val newFloats = mutableListOf<FloatingTextItem>()
        newFloats += FloatingTextItem(
            id = floatIdGen.getAndIncrement(),
            text = "+${res.pointsEarned}",
            x = (centerPos.col + 0.5f) / BOARD_SIZE,
            y = (centerPos.row + 0.5f) / BOARD_SIZE,
            color = Color.White,
            progress = 0f,
            isBig = false,
        )
        if (res.labelAr != null) {
            newFloats += FloatingTextItem(
                id = floatIdGen.getAndIncrement(),
                text = res.labelAr,
                x = 0.5f,
                y = 0.42f,
                color = HoneyGold,
                progress = 0f,
                isBig = true,
            )
        }

        _gameState.update { st ->
            st?.copy(
                particles = (st.particles + newParticles).takeLast(140),
                beams = res.beams,
                beamProgress = if (res.beams.isNotEmpty()) 0.01f else 0f,
                shockwaves = (st.shockwaves + newWaves).takeLast(8),
                floatingTexts = (st.floatingTexts + newFloats).takeLast(10),
            )
        }
        ensureFxLoopRunning()
    }

    private fun addFloatingText(text: String, x: Float, y: Float, color: Color, isBig: Boolean) {
        val item = FloatingTextItem(floatIdGen.getAndIncrement(), text, x, y, color, 0f, isBig)
        _gameState.update { st -> st?.copy(floatingTexts = (st.floatingTexts + item).takeLast(10)) }
        ensureFxLoopRunning()
    }

    private fun ensureFxLoopRunning() {
        if (fxJob?.isActive == true) return
        fxJob = viewModelScope.launch {
            while (isActive) {
                val st = _gameState.value
                if (st == null ||
                    (st.particles.isEmpty() && st.shockwaves.isEmpty() &&
                        st.floatingTexts.isEmpty() && st.beamProgress <= 0f)
                ) {
                    break
                }
                _gameState.update { curr ->
                    curr?.copy(
                        particles = curr.particles.mapNotNull {
                            val np = it.progress + 0.055f
                            if (np >= 1f) null else it.copy(progress = np)
                        },
                        shockwaves = curr.shockwaves.mapNotNull {
                            val np = it.progress + 0.07f
                            if (np >= 1f) null else it.copy(progress = np)
                        },
                        floatingTexts = curr.floatingTexts.mapNotNull {
                            val np = it.progress + 0.032f
                            if (np >= 1f) null else it.copy(progress = np)
                        },
                        beamProgress = if (curr.beamProgress > 0f && curr.beamProgress < 1f) {
                            (curr.beamProgress + 0.09f).coerceAtMost(1f)
                        } else {
                            0f
                        },
                        beams = if (curr.beamProgress >= 1f) emptyList() else curr.beams,
                    )
                }
                delay(18L)
            }
        }
    }

    private fun countFrostLayers(board: List<List<Cell>>): Int {
        var total = 0
        for (row in board) {
            for (cell in row) {
                total += when (cell.obstacle) {
                    ObstacleType.FROST_1 -> 1
                    ObstacleType.FROST_2 -> 2
                    else -> 0
                }
            }
        }
        return total
    }

    private fun countChocolate(board: List<List<Cell>>): Int {
        var total = 0
        for (row in board) {
            for (cell in row) {
                if (cell.obstacle == ObstacleType.CHOCOLATE) total++
            }
        }
        return total
    }

    override fun onCleared() {
        super.onCleared()
        audio.release()
    }
}
