package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.PlayerProfileEntity
import com.example.ui.components.GoldCandyButton
import com.example.ui.components.ScreenHeaderBar
import com.example.ui.theme.BerryMagenta
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.GoldStarActive
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.SkySapphire
import com.example.ui.theme.VelvetNight

@Composable
fun ProfileScreen(
    profile: PlayerProfileEntity,
    totalStars: Int,
    completedLevels: Int,
    onBack: () -> Unit,
    onSaveName: (String) -> Unit,
) {
    BackHandler(onBack = onBack)

    var showEditDialog by remember { mutableStateOf(false) }
    val avatarPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_avatar_1798336222844)
    } else null

    val rankTitle = when {
        totalStars >= 220 -> "أسطورة مملكة السكر"
        totalStars >= 120 -> "فارس الحلوى الملكي"
        totalStars >= 50 -> "صانع النجوم"
        totalStars >= 15 -> "مغامر السكر"
        else -> "مبتدئ الحلوى"
    }

    val achievements = listOf(
        Triple("بداية حلوة", "أكمل المرحلة الأولى", completedLevels >= 1),
        Triple("جامع النجوم", "احصل على 30 نجمة", totalStars >= 30),
        Triple("عاشق الألغاز", "أكمل 20 مرحلة", completedLevels >= 20),
        Triple("نتيجة ذهبية", "تجاوز 5000 نقطة في مرحلة واحدة", profile.bestSingleScore >= 5000),
        Triple("مثابرة يومية", "حقق سلسلة 3 أيام دخول", profile.currentStreak >= 3),
    )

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
                title = stringResource(R.string.profile),
                coins = profile.coins,
                onBack = onBack,
            )

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(28.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .border(2.dp, HoneyGold.copy(alpha = 0.7f), RoundedCornerShape(28.dp))
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        AsyncImage(
                            model = R.drawable.img_hero_avatar_1798336222844,
                            contentDescription = stringResource(R.string.cd_avatar),
                            placeholder = avatarPreview,
                            error = avatarPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(110.dp)
                                .clip(CircleShape)
                                .border(4.dp, HoneyGold, CircleShape),
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = profile.displayName,
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White,
                            )
                            IconButton(
                                onClick = { showEditDialog = true },
                                modifier = Modifier.testTag("profile_edit_name_button"),
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = "تعديل الاسم", tint = HoneyGold, modifier = Modifier.size(20.dp))
                            }
                        }
                        Text(
                            text = rankTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepPlum,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(HoneyGold)
                                .padding(horizontal = 14.dp, vertical = 4.dp),
                        )
                    }
                }

                // Stats 2x2 grid
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatCard(Icons.Filled.EmojiEvents, "أفضل نتيجة", profile.bestSingleScore.toString(), HoneyGold, Modifier.weight(1f))
                        StatCard(Icons.Filled.Star, "مجموع النجوم", "$totalStars / 300", GoldStarActive, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatCard(Icons.Filled.Flag, "مراحل مكتملة", "$completedLevels / 100", MintEmerald, Modifier.weight(1f))
                        StatCard(Icons.Filled.LocalFireDepartment, "سلسلة الأيام", "${profile.currentStreak} أيام", BerryMagenta, Modifier.weight(1f))
                    }
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "الإنجازات",
                            style = MaterialTheme.typography.headlineMedium,
                            color = HoneyGold,
                        )
                        achievements.forEach { (title, desc, unlocked) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (unlocked) MintEmerald.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.06f))
                                    .border(
                                        1.dp,
                                        if (unlocked) MintEmerald else Color.White.copy(alpha = 0.2f),
                                        RoundedCornerShape(16.dp),
                                    )
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.WorkspacePremium,
                                    contentDescription = null,
                                    tint = if (unlocked) HoneyGold else Color.White.copy(alpha = 0.35f),
                                    modifier = Modifier.size(28.dp),
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(title, color = Color.White, style = MaterialTheme.typography.titleMedium)
                                    Text(desc, color = Color.White.copy(alpha = 0.72f), style = MaterialTheme.typography.bodyMedium)
                                }
                                if (unlocked) {
                                    Text("مكتمل ✓", color = MintEmerald, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        var draftName by remember { mutableStateOf(profile.displayName) }
        Dialog(onDismissRequest = { showEditDialog = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(RoyalPlum)
                    .border(2.5.dp, HoneyGold, RoundedCornerShape(26.dp))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("تعديل اسم اللاعب", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it.take(20) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = HoneyGold,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("profile_name_input"),
                )
                Spacer(Modifier.height(16.dp))
                GoldCandyButton(
                    text = "حفظ",
                    onClick = {
                        onSaveName(draftName)
                        showEditDialog = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    tag = "profile_save_name_button",
                )
            }
        }
    }
}

@Composable
private fun StatCard(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .border(1.5.dp, tint.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(26.dp))
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = Color.White)
        Text(label, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.78f))
    }
}

@Suppress("unused")
private val unusedColorRef = SkySapphire
