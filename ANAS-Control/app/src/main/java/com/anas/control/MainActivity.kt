package com.anas.control

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.provider.AlarmClock
import android.provider.Settings as AndroidSettings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF090B10)
private val Panel = Color(0xFF151A23)
private val Accent = Color(0xFF74D6B0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                background = Ink,
                surface = Panel,
                primary = Accent,
                onBackground = Color.White,
                onSurface = Color.White
            )) {
                HomeScreen(
                    onAlarmClick = {
                        val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                            putExtra(AlarmClock.EXTRA_MESSAGE, "ANAS CONTROL")
                        }
                        try {
                            startActivity(intent)
                        } catch (_: ActivityNotFoundException) {
                            // The device has no app that can handle the standard alarm action.
                        }
                    },
                    onSettingsClick = { action ->
                        val intent = Intent(action)
                        try {
                            startActivity(intent)
                        } catch (_: ActivityNotFoundException) {
                            startActivity(Intent(AndroidSettings.ACTION_SETTINGS))
                        }
                    },
                    onFilesClick = {
                        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                            addCategory(Intent.CATEGORY_OPENABLE)
                            type = "*/*"
                        }
                        try {
                            startActivity(intent)
                        } catch (_: ActivityNotFoundException) {
                            startActivity(Intent(AndroidSettings.ACTION_SETTINGS))
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun HomeScreen(
    onAlarmClick: () -> Unit,
    onSettingsClick: (String) -> Unit,
    onFilesClick: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("ANAS", color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("CONTROL", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.ExtraBold)
                }
                Icon(Icons.Rounded.Settings, contentDescription = "الإعدادات", tint = Color.LightGray)
            }

            Text(
                "مركز التحكم الخاص بك",
                color = Color(0xFFB9C2D0),
                fontSize = 15.sp
            )

            ActionCard(
                title = "المنبّه",
                description = "افتح تطبيق الساعة واضبط منبهاً جديداً",
                icon = { Icon(Icons.Rounded.Alarm, contentDescription = null, tint = Accent) },
                onClick = onAlarmClick
            )

            ActionCard(
                title = "شبكة Wi-Fi",
                description = "افتح إعدادات الشبكة لإدارتها بنفسك",
                icon = { Icon(Icons.Rounded.Wifi, contentDescription = null, tint = Accent) },
                onClick = { onSettingsClick(AndroidSettings.ACTION_WIFI_SETTINGS) }
            )

            ActionCard(
                title = "Bluetooth",
                description = "افتح إعدادات البلوتوث الرسمية",
                icon = { Icon(Icons.Rounded.Bluetooth, contentDescription = null, tint = Accent) },
                onClick = { onSettingsClick(AndroidSettings.ACTION_BLUETOOTH_SETTINGS) }
            )

            ActionCard(
                title = "الصوت ومستوى الصوت",
                description = "افتح إعدادات الصوت في الهاتف",
                icon = { Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = Accent) },
                onClick = { onSettingsClick(AndroidSettings.ACTION_SOUND_SETTINGS) }
            )

            ActionCard(
                title = "الملفات",
                description = "اختر ملفاً من منتقي ملفات Android الآمن",
                icon = { Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = Accent) },
                onClick = onFilesClick
            )

            ActionCard(
                title = "الحماية والخصوصية",
                description = "التطبيق يعمل حالياً دون طلب صلاحيات حساسة",
                icon = { Icon(Icons.Rounded.Security, contentDescription = null, tint = Accent) },
                onClick = { }
            )

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "ميزات التحكم الأخرى ستُضاف بعد اختبار توافقها مع Android.",
                color = Color(0xFF8993A3),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun ActionCard(
    title: String,
    description: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            icon()
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(description, color = Color(0xFFADB7C5), fontSize = 12.sp)
            }
        }
    }
}
