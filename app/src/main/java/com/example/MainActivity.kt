package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.DailyRewardsScreen
import com.example.ui.screens.DefeatDialog
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LevelMapScreen
import com.example.ui.screens.NoLivesDialog
import com.example.ui.screens.PauseDialog
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.VictoryDialog
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.SugarBloomTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.GameOutcome
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val gameViewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                SugarBloomTheme {
                    SugarBloomAppRoot(vm = gameViewModel)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (gameViewModel.screen.value != AppScreen.Splash &&
            gameViewModel.profile.value.musicEnabled
        ) {
            gameViewModel.audio.startMusic()
        }
    }

    override fun onPause() {
        super.onPause()
        gameViewModel.audio.stopMusic()
    }
}

@Composable
private fun SugarBloomAppRoot(vm: GameViewModel) {
    val screen by vm.screen.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val levels by vm.levels.collectAsStateWithLifecycle()
    val nextLifeText by vm.nextLifeText.collectAsStateWithLifecycle()
    val gameState by vm.gameState.collectAsStateWithLifecycle()
    val toastMsg by vm.toastMessage.collectAsStateWithLifecycle()
    val showNoLives by vm.showNoLivesDialog.collectAsStateWithLifecycle()
    val previewConfig by vm.previewLevelConfig.collectAsStateWithLifecycle()
    val claimedDaily by vm.claimedDailyReward.collectAsStateWithLifecycle()
    val wheelPrize by vm.wheelPrize.collectAsStateWithLifecycle()

    LaunchedEffect(toastMsg) {
        if (toastMsg != null) {
            delay(2200L)
            vm.clearToast()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "screen_transition",
        ) { target ->
            when (target) {
                AppScreen.Splash -> SplashScreen(onFinished = vm::finishSplash)

                AppScreen.Home -> HomeScreen(
                    profile = profile,
                    totalStars = vm.totalStars(),
                    highestLevel = vm.highestUnlockedLevel(),
                    nextLifeLabel = nextLifeText,
                    hasDailyGift = vm.isDailyClaimAvailable(),
                    hasWheelSpin = vm.isWheelSpinAvailable(),
                    onPlayNow = vm::playHighestUnlockedLevel,
                    onOpenMap = { vm.navigateTo(AppScreen.LevelMap) },
                    onOpenShop = { vm.navigateTo(AppScreen.Shop) },
                    onOpenDaily = { vm.navigateTo(AppScreen.DailyRewards) },
                    onOpenProfile = { vm.navigateTo(AppScreen.Profile) },
                    onOpenSettings = { vm.navigateTo(AppScreen.Settings) },
                    onRefillLivesClick = {
                        if (profile.lives < profile.maxLives) vm.refillLives()
                    },
                )

                AppScreen.LevelMap -> LevelMapScreen(
                    levels = levels,
                    coins = profile.coins,
                    highestUnlocked = vm.highestUnlockedLevel(),
                    previewConfig = previewConfig,
                    onBack = { vm.navigateTo(AppScreen.Home) },
                    onSelectLevel = vm::openLevelPreview,
                    onDismissPreview = vm::dismissLevelPreview,
                    onStartLevel = vm::startLevel,
                )

                AppScreen.Game -> {
                    val gs = gameState
                    if (gs != null) {
                        GameScreen(
                            state = gs,
                            profile = profile,
                            onCellTap = vm::onCellTap,
                            onSwap = vm::attemptSwap,
                            onPauseClick = { vm.togglePause(true) },
                            onBoosterClick = vm::activateBooster,
                        )
                        if (gs.isPaused) {
                            PauseDialog(
                                soundEnabled = profile.soundEnabled,
                                musicEnabled = profile.musicEnabled,
                                onToggleSound = vm::setSoundEnabled,
                                onToggleMusic = vm::setMusicEnabled,
                                onResume = { vm.togglePause(false) },
                                onRestart = vm::restartCurrentLevel,
                                onMap = vm::exitGameToMap,
                                onHome = vm::exitGameToHome,
                            )
                        }
                        when (gs.outcome) {
                            GameOutcome.WON -> VictoryDialog(
                                state = gs,
                                onNextLevel = vm::startNextLevel,
                                onReplay = vm::restartCurrentLevel,
                                onMap = vm::exitGameToMap,
                            )
                            GameOutcome.LOST -> DefeatDialog(
                                state = gs,
                                userCoins = profile.coins,
                                onContinueMoves = vm::continueWithCoinsAfterLoss,
                                onRetry = vm::restartCurrentLevel,
                                onMap = vm::exitGameToMap,
                            )
                            GameOutcome.PLAYING -> Unit
                        }
                    } else {
                        vm.navigateTo(AppScreen.LevelMap)
                    }
                }

                AppScreen.Shop -> ShopScreen(
                    profile = profile,
                    onBack = { vm.navigateTo(AppScreen.Home) },
                    onBuyBooster = vm::buyBooster,
                    onBuyBundle = vm::buyMegaBundle,
                    onRefillLives = vm::refillLives,
                    onGoDailyRewards = { vm.navigateTo(AppScreen.DailyRewards) },
                )

                AppScreen.DailyRewards -> DailyRewardsScreen(
                    profile = profile,
                    isDailyAvailable = vm.isDailyClaimAvailable(),
                    isWheelAvailable = vm.isWheelSpinAvailable(),
                    wheelSlices = vm.wheelSlices,
                    claimedDailyDialog = claimedDaily,
                    wheelPrizeDialog = wheelPrize,
                    onBack = { vm.navigateTo(AppScreen.Home) },
                    onClaimDaily = vm::claimDailyReward,
                    onDismissDailyDialog = vm::dismissDailyRewardDialog,
                    onWheelTick = { vm.audio.playWheelTick() },
                    onWheelFinished = vm::onWheelSpinFinished,
                    onDismissWheelPrize = vm::dismissWheelPrize,
                )

                AppScreen.Profile -> ProfileScreen(
                    profile = profile,
                    totalStars = vm.totalStars(),
                    completedLevels = vm.completedLevelsCount(),
                    onBack = { vm.navigateTo(AppScreen.Home) },
                    onSaveName = vm::updatePlayerName,
                )

                AppScreen.Settings -> SettingsScreen(
                    profile = profile,
                    onBack = { vm.navigateTo(AppScreen.Home) },
                    onToggleSound = vm::setSoundEnabled,
                    onToggleMusic = vm::setMusicEnabled,
                    onToggleVibration = vm::setVibrationEnabled,
                    onTestSound = { vm.audio.playVictoryFanfare() },
                    onResetProgress = vm::resetProgress,
                )
            }
        }

        if (showNoLives) {
            NoLivesDialog(
                nextLifeLabel = nextLifeText,
                userCoins = profile.coins,
                onRefill = vm::refillLives,
                onDismiss = vm::dismissNoLivesDialog,
            )
        }

        // Floating candy toast banner
        AnimatedVisibility(
            visible = toastMsg != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 84.dp, start = 20.dp, end = 20.dp),
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(DeepPlum.copy(alpha = 0.94f))
                    .border(2.dp, HoneyGold, RoundedCornerShape(24.dp))
                    .padding(horizontal = 20.dp, vertical = 10.dp),
            ) {
                Text(
                    text = toastMsg.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                )
            }
        }
    }
}
