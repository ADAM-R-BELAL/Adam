package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.PlayerProfileEntity
import com.example.ui.components.GlossyCandyButton
import com.example.ui.components.ScreenHeaderBar
import com.example.ui.theme.BerryMagenta
import com.example.ui.theme.DangerRose
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.SkySapphire
import com.example.ui.theme.VelvetNight

@Composable
fun SettingsScreen(
    profile: PlayerProfileEntity,
    onBack: () -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onTestSound: () -> Unit,
    onResetProgress: () -> Unit,
) {
    BackHandler(onBack = onBack)

    var showConfirmReset by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(RoyalPlum, DeepPlum, VelvetNight))),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            ScreenHeaderBar(
                title = stringResource(R.string.settings),
                coins = null,
                onBack = onBack,
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SettingToggleRow(
                    icon = Icons.AutoMirrored.Filled.VolumeUp,
                    title = stringResource(R.string.sound_effects),
                    checked = profile.soundEnabled,
                    onCheckedChange = onToggleSound,
                    tag = "setting_sound_switch",
                )
                SettingToggleRow(
                    icon = Icons.Filled.MusicNote,
                    title = stringResource(R.string.background_music),
                    checked = profile.musicEnabled,
                    onCheckedChange = onToggleMusic,
                    tag = "setting_music_switch",
                )
                SettingToggleRow(
                    icon = Icons.Filled.Vibration,
                    title = stringResource(R.string.vibration),
                    checked = profile.vibrationEnabled,
                    onCheckedChange = onToggleVibration,
                    tag = "setting_vibration_switch",
                )

                Spacer(Modifier.height(6.dp))
                GlossyCandyButton(
                    text = "اختبار الصوت",
                    icon = Icons.AutoMirrored.Filled.VolumeUp,
                    onClick = onTestSound,
                    topColor = SkySapphire,
                    bottomColor = Color(0xFF0369A1),
                    modifier = Modifier.fillMaxWidth(),
                    tag = "setting_test_sound",
                )

                Spacer(Modifier.height(12.dp))
                GlossyCandyButton(
                    text = stringResource(R.string.reset_progress),
                    icon = Icons.Filled.DeleteForever,
                    onClick = { showConfirmReset = true },
                    topColor = DangerRose,
                    bottomColor = Color(0xFF9F1239),
                    modifier = Modifier.fillMaxWidth(),
                    tag = "setting_reset_button",
                )

                Spacer(Modifier.height(20.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "${stringResource(R.string.app_name)} • الإصدار 1.0",
                        style = MaterialTheme.typography.titleMedium,
                        color = HoneyGold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "لعبة ألغاز Match-3 تعمل بالكامل بدون إنترنت مع حفظ تلقائي لتقدمك محلياً.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.78f),
                    )
                }
            }
        }
    }

    if (showConfirmReset) {
        AlertDialog(
            onDismissRequest = { showConfirmReset = false },
            containerColor = RoyalPlum,
            title = { Text("تأكيد إعادة الضبط", color = Color.White) },
            text = { Text("سيتم حذف جميع النجوم والعملات والمراحل المفتوحة والبدء من جديد.", color = Color.White.copy(alpha = 0.85f)) },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmReset = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRose),
                ) {
                    Text("نعم، أعد الضبط")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmReset = false }) {
                    Text("إلغاء", color = HoneyGold)
                }
            },
        )
    }
}

@Composable
private fun SettingToggleRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .border(1.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = title, tint = HoneyGold, modifier = Modifier.size(26.dp))
            Spacer(Modifier.width(12.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = HoneyGold,
                checkedTrackColor = BerryMagenta,
            ),
            modifier = Modifier.testTag(tag),
        )
    }
}
