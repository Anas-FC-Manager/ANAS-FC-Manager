package com.anas.wird

import android.os.Bundle
import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.app.AlarmManager
import android.app.PendingIntent
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.rotate
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.time.ZoneId
import kotlinx.coroutines.delay
import kotlin.math.*

val PRAYER_ZONE: ZoneId = ZoneId.of("Africa/Khartoum")

private val Green = Color(0xFF101713)
private val Panel = Color(0xFF1C2B24)
private val Gold = Color(0xFFC6A15B)
private val Paper = Color(0xFFF3EBDD)
private val Ink = Color(0xFF17231F)
private val WirdGreen = Color(0xFF0D6B50)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("wird_local", MODE_PRIVATE)
        setContent {
            var dark by remember { mutableStateOf(prefs.getBoolean("dark", true)) }
            var count by remember { mutableIntStateOf(prefs.getInt("count", 0)) }
            var tasbihTarget by remember { mutableIntStateOf(prefs.getInt("tasbih_target", 33).coerceIn(33, 1000)) }
            var page by remember { mutableStateOf("الرئيسية") }
            var dhikr by remember { mutableStateOf(prefs.getString("dhikr", "سُبْحَانَ اللَّهِ") ?: "سُبْحَانَ اللَّهِ") }
            val bg = if (dark) Green else Paper
            val card = if (dark) Panel else Color.White
            val fg = if (dark) Color(0xFFF5F0E5) else Ink
            val muted = if (dark) Color(0xFFC6D1C9) else Color(0xFF64736C)
            MaterialTheme(colorScheme = if (dark) darkColorScheme(primary = Gold, background = Green, surface = Panel) else lightColorScheme(primary = Green, background = Paper, surface = Color.White)) {
                Scaffold(containerColor = bg, bottomBar = {
                    NavigationBar(containerColor = card) {
                        listOf("الرئيسية", "الأذكار", "التسبيح", "الصلاة", "المزيد").forEach { p ->
                            val ico = when(p) { "الرئيسية" -> Icons.Rounded.Home; "الأذكار" -> Icons.Rounded.MenuBook; "التسبيح" -> Icons.Rounded.Fingerprint; "الصلاة" -> Icons.Rounded.AccessTime; else -> Icons.Rounded.MoreHoriz }
                            NavigationBarItem(selected = page == p, onClick = { page = p }, icon = { Icon(ico, null) }, label = { Text(p, fontSize = 10.sp) })
                        }
                    }
                }) { pad ->
                    Column(Modifier.fillMaxSize().padding(pad)) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 13.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("أنس | وِرد", color = fg, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { dark = !dark; prefs.edit().putBoolean("dark", dark).apply() }) { Icon(if (dark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode, "تغيير المظهر", tint = Gold) }
                        }
                        AnimatedContent(
                            targetState = page,
                            label = "premium-page-transition",
                            transitionSpec = {
                                (fadeIn(tween(280)) + slideInHorizontally(initialOffsetX = { it / 5 })) togetherWith
                                    (fadeOut(tween(180)) + slideOutHorizontally(targetOffsetX = { -it / 7 }))
                            }
                        ) { targetPage ->
                            when(targetPage) {
                            "الرئيسية" -> HomePage(card, fg, muted, dark, prefs, { page = it })
                            "الأذكار" -> AdhkarPage(card, fg, muted, prefs)
                            "الأحاديث" -> HadithLibraryPage(card, fg, muted)
                            "خطة الختم" -> KhatmPlanPage(card, fg, muted, prefs)
                            "التسبيح" -> Column(Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
                                Text("عداد التسبيح", color = fg, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                var expanded by remember { mutableStateOf(false) }
                                Box { OutlinedButton(onClick = { expanded = true }) { Text(dhikr, color = fg); Icon(Icons.Rounded.ExpandMore, null) }; DropdownMenu(expanded, { expanded = false }) { dhikrList.forEach { DropdownMenuItem(text = { Text(it) }, onClick = { dhikr = it; prefs.edit().putString("dhikr", it).apply(); expanded = false }) } } }
                                Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("هدفك", color = muted)
                                    listOf(33, 100, 1000).forEach { goal ->
                                        FilterChip(selected = tasbihTarget == goal, onClick = { tasbihTarget = goal; prefs.edit().putInt("tasbih_target", goal).apply() }, label = { Text(goal.toString()) })
                                    }
                                }
                                Box(Modifier.size(230.dp).background(card, CircleShape).clickable { count++; prefs.edit().putInt("count", count).apply() }, contentAlignment = Alignment.Center) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(count.toString(), color = fg, fontSize = 54.sp); Text("اضغط للتسبيح", color = muted); Text("الهدف " + tasbihTarget, color = Gold, fontSize = 12.sp) } }
                                LinearProgressIndicator(progress = { (count.toFloat() / tasbihTarget.toFloat()).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth(), color = Gold)
                                Text(if (count >= tasbihTarget) "أكملت هدفك، تقبّل الله منك." else "باقي " + (tasbihTarget - count).coerceAtLeast(0) + " للوصول إلى هدفك.", color = muted)
                                OutlinedButton(onClick = { count = 0; prefs.edit().putInt("count", 0).apply() }) { Icon(Icons.Rounded.Refresh, null); Text("تصفير العداد") }
                                Text("يُحفظ العدد على هذا الهاتف فقط.", color = muted, fontSize = 12.sp)
                            }
                            "الصلاة" -> PrayerPage(card, fg, muted, prefs)
                            "المصحف" -> QuranPage(card, fg, muted, prefs)
                            "القبلة" -> QiblaPage(card, fg, muted)
                            "التنبيهات" -> PrayerNotificationsPage(card, fg, muted, prefs)
                            "تذكير الذكر" -> DhikrReminderPage(card, fg, muted, prefs)
                            "المفضلة" -> FavoritesPage(card, fg, muted, prefs)
                            "البحث" -> SearchPage(card, fg, muted, prefs)
                            "رحلتي" -> JourneyPage(card, fg, muted, prefs)
                            "دفتر التدبر" -> ReflectionPage(card, fg, muted, prefs)
                            "وضع التركيز" -> FocusPage(card, fg, muted, prefs)
                            "الخصوصية" -> PrivacyPage(card, fg, muted)
                            else -> MorePage(card, fg, muted, prefs) { page = it }
                        }
                    }
                }
            }
        }
    }
}
}

private val canonicalQuranAyahCounts = listOf(7, 286, 200, 176, 120, 165, 206, 75, 129, 109, 123, 111, 43, 52, 99, 128, 111, 110, 98, 135, 112, 78, 118, 64, 77, 227, 93, 88, 69, 60, 34, 30, 73, 54, 45, 83, 182, 88, 75, 85, 54, 53, 89, 59, 37, 35, 38, 29, 18, 45, 60, 49, 62, 55, 78, 96, 29, 22, 24, 13, 14, 11, 11, 18, 12, 12, 30, 52, 52, 44, 28, 28, 20, 56, 40, 31, 50, 40, 46, 42, 29, 19, 36, 25, 22, 17, 19, 26, 30, 20, 15, 21, 11, 8, 8, 19, 5, 8, 8, 11, 11, 8, 3, 9, 5, 4, 7, 3, 6, 3, 5, 4, 5, 6)

private data class Entry(val title: String, val text: String, val source: String, val repeatCount: Int = 1)
private data class QuranSurah(val number: Int, val name: String, val ayahCount: Int, val revelation: String)
private data class QuranVerse(val surah: Int, val ayah: Int, val text: String)
private data class QuranBook(val surahs: List<QuranSurah>, val verses: List<QuranVerse>)
private val dhikrList = listOf("سُبْحَانَ اللَّهِ", "الْحَمْدُ لِلَّهِ", "اللَّهُ أَكْبَرُ", "أَسْتَغْفِرُ اللَّهَ", "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ")
private val verses = listOf(
    Entry("آية اليوم", "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ", "مقتطف من سورة الرعد: 28 • المعنى: تطمئن القلوب وتأنس بذكر الله ووعده. تفسير السعدي، تفسير الآية."),
    Entry("آية اليوم", "فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ", "سورة البقرة: 152 • المعنى: اذكروا الله بالطاعة يذكركم بالثواب والرحمة. تفسير السعدي، تفسير الآية."),
    Entry("آية", "وَمَن يَتَّقِ اللَّهَ يَجْعَل لَّهُ مَخْرَجًا ۝ وَيَرْزُقْهُ مِنْ حَيْثُ لَا يَحْتَسِبُ", "مقتطفان من سورة الطلاق: 2-3 • المعنى: التقوى سبب للمخرج من الشدائد والرزق من حيث لا يتوقع العبد. تفسير السعدي، تفسير الآيتين."),
    Entry("آية", "إِنَّ مَعَ الْعُسْرِ يُسْرًا", "سورة الشرح: 6 • المعنى: مع الشدة يسر من الله، وفي الآية تثبيت ورجاء. تفسير السعدي، تفسير الآية."),
    Entry("آية", "وَقُل رَّبِّ زِدْنِي عِلْمًا", "سورة طه: 114 • دعاء بطلب الزيادة من العلم النافع. تفسير السعدي، تفسير الآية.")
)
private val duas = listOf(
    Entry("دعاء قرآني", "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ", "سورة البقرة، الآية 201"),
    Entry("دعاء اليوم", "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ وَشُكْرِكَ وَحُسْنِ عِبَادَتِكَ", "أبو داود 1522، صحيح"),
    Entry("دعاء الثبات", "رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِنْ لَدُنْكَ رَحْمَةً إِنَّكَ أَنْتَ الْوَهَّابُ", "سورة آل عمران، الآية 8"),
    Entry("دعاء التوبة", "رَبَّنَا ظَلَمْنَا أَنْفُسَنَا وَإِنْ لَمْ تَغْفِرْ لَنَا وَتَرْحَمْنَا لَنَكُونَنَّ مِنَ الْخَاسِرِينَ", "سورة الأعراف، الآية 23"),
    Entry("دعاء المغفرة", "رَبَّنَا لَا تُؤَاخِذْنَا إِنْ نَسِينَا أَوْ أَخْطَأْنَا", "سورة البقرة، الآية 286"),
    Entry("دعاء التيسير", "رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي", "سورة طه، الآيتان 25-26"),
    Entry("دعاء العلم", "رَبِّ زِدْنِي عِلْمًا", "سورة طه، الآية 114"),
    Entry("دعاء الحاجة", "رَبِّ إِنِّي لِمَا أَنْزَلْتَ إِلَيَّ مِنْ خَيْرٍ فَقِيرٌ", "سورة القصص، الآية 24"),
    Entry("دعاء القبول", "رَبَّنَا تَقَبَّلْ مِنَّا إِنَّكَ أَنْتَ السَّمِيعُ الْعَلِيمُ", "سورة البقرة، الآية 127"),
    Entry("دعاء الصبر", "رَبَّنَا أَفْرِغْ عَلَيْنَا صَبْرًا وَثَبِّتْ أَقْدَامَنَا", "سورة البقرة، الآية 250"),
    Entry("دعاء الرحمة", "رَبَّنَا آتِنَا مِنْ لَدُنْكَ رَحْمَةً وَهَيِّئْ لَنَا مِنْ أَمْرِنَا رَشَدًا", "سورة الكهف، الآية 10"),
    Entry("دعاء الوالدين", "رَبَّنَا اغْفِرْ لِي وَلِوَالِدَيَّ وَلِلْمُؤْمِنِينَ يَوْمَ يَقُومُ الْحِسَابُ", "سورة إبراهيم، الآية 41"),
    Entry("دعاء الأسرة", "رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا", "سورة الفرقان، الآية 74"),
    Entry("دعاء الهدى", "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْهُدَى وَالتُّقَى وَالْعَفَافَ وَالْغِنَى", "صحيح مسلم 2721"),
    Entry("دعاء الثبات", "يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ", "جامع الترمذي 2140 • حسن"),
    Entry("دعاء الهم", "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ وَالْعَجْزِ وَالْكَسَلِ", "صحيح البخاري 6369"),
    Entry("دعاء العافية", "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي الدُّنْيَا وَالْآخِرَةِ", "سنن أبي داود 5074 • صحيح"),
    Entry("دعاء العلم النافع", "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا وَرِزْقًا طَيِّبًا وَعَمَلًا مُتَقَبَّلًا", "سنن ابن ماجه 925 • صحيح"),
    Entry("دعاء الاستعاذة", "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ عِلْمٍ لَا يَنْفَعُ وَمِنْ قَلْبٍ لَا يَخْشَعُ", "صحيح مسلم 2722"),
    Entry("دعاء الجنة", "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْجَنَّةَ وَأَعُوذُ بِكَ مِنَ النَّارِ", "سنن أبي داود 792 • صحيح"),
    Entry("دعاء جامع", "اللَّهُمَّ اغْفِرْ لِي وَارْحَمْنِي وَاهْدِنِي وَعَافِنِي وَارْزُقْنِي", "صحيح مسلم 2697"),
    Entry("دعاء العفو", "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي", "جامع الترمذي 3513 • صحيح"),
    Entry("دعاء الصباح", "اللَّهُمَّ بِكَ أَصْبَحْنَا وَبِكَ أَمْسَيْنَا وَبِكَ نَحْيَا وَبِكَ نَمُوتُ وَإِلَيْكَ النُّشُورُ", "سنن أبي داود 5068 • حسن"),
    Entry("دعاء المساء", "اللَّهُمَّ بِكَ أَمْسَيْنَا وَبِكَ أَصْبَحْنَا وَبِكَ نَحْيَا وَبِكَ نَمُوتُ وَإِلَيْكَ الْمَصِيرُ", "سنن أبي داود 5068 • حسن")
)
private val morningEvening = listOf(
    Entry("سيد الاستغفار • صباحاً ومساءً", "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي، فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ", "صحيح البخاري 6306"),
    Entry("ذكر الصباح", "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، رَبِّ أَسْأَلُكَ خَيْرَ مَا فِي هَذَا الْيَوْمِ وَخَيْرَ مَا بَعْدَهُ، وَأَعُوذُ بِكَ مِنْ شَرِّ مَا فِي هَذَا الْيَوْمِ وَشَرِّ مَا بَعْدَهُ، رَبِّ أَعُوذُ بِكَ مِنَ الْكَسَلِ وَسُوءِ الْكِبَرِ، رَبِّ أَعُوذُ بِكَ مِنْ عَذَابٍ فِي النَّارِ وَعَذَابٍ فِي الْقَبْرِ", "صحيح مسلم 2723 • صيغة الصباح"),
    Entry("ذكر المساء", "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، رَبِّ أَسْأَلُكَ خَيْرَ مَا فِي هَذِهِ اللَّيْلَةِ وَخَيْرَ مَا بَعْدَهَا، وَأَعُوذُ بِكَ مِنْ شَرِّ مَا فِي هَذِهِ اللَّيْلَةِ وَشَرِّ مَا بَعْدَهَا، رَبِّ أَعُوذُ بِكَ مِنَ الْكَسَلِ وَسُوءِ الْكِبَرِ، رَبِّ أَعُوذُ بِكَ مِنْ عَذَابٍ فِي النَّارِ وَعَذَابٍ فِي الْقَبْرِ", "صحيح مسلم 2723 • صيغة المساء"),
    Entry("التسبيح", "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ", "صحيح البخاري 6405 • مائة مرة في اليوم", 100),
    Entry("ذكر عظيم الأجر", "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ", "صحيح البخاري 3293 • مائة مرة في اليوم، كما في الحديث.", 100),

);
private val postPrayer = listOf(
    Entry("الاستغفار بعد الصلاة", "أَسْتَغْفِرُ اللَّهَ", "صحيح مسلم 591 • ثلاث مرات بعد الصلاة", 3),
    Entry("دعاء السلام بعد الصلاة", "اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ", "صحيح مسلم 591"),
    Entry("سبحان الله", "سُبْحَانَ اللَّهِ", "صحيح مسلم 597 • 33 مرة بعد الصلاة", 33),
    Entry("الحمد لله", "الْحَمْدُ لِلَّهِ", "صحيح مسلم 597 • 33 مرة بعد الصلاة", 33),
    Entry("الله أكبر", "اللَّهُ أَكْبَرُ", "صحيح مسلم 597 • 33 مرة بعد الصلاة", 33),
    Entry("تمام المائة", "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ", "صحيح مسلم 597 • مرة واحدة لإتمام المائة")
)
private val sleepAdhkar = listOf(
    Entry("تسبيح فاطمة قبل النوم", "سُبْحَانَ اللَّهِ", "صحيح البخاري 5362 • 33 مرة", 33),
    Entry("تحميد قبل النوم", "الْحَمْدُ لِلَّهِ", "صحيح البخاري 5362 • 33 مرة", 33),
    Entry("تكبير قبل النوم", "اللَّهُ أَكْبَرُ", "صحيح البخاري 5362 • 34 مرة", 34),
    Entry("ذكر النوم", "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا", "صحيح البخاري 6324"),
    Entry("آية الكرسي", "ٱللَّهُ لَآ إِلَٰهَ إِلَّا هُوَ ٱلْحَىُّ ٱلْقَيُّومُ لَا تَأْخُذُهُۥ سِنَةٌ وَلَا نَوْمٌ لَّهُۥ مَا فِى ٱلسَّمَٰوَٰتِ وَمَا فِى ٱلْأَرْضِ مَن ذَا ٱلَّذِى يَشْفَعُ عِندَهُۥٓ إِلَّا بِإِذْنِهِۦ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ وَلَا يُحِيطُونَ بِشَىْءٍ مِّنْ عِلْمِهِۦٓ إِلَّا بِمَا شَآءَ وَسِعَ كُرْسِيُّهُ ٱلسَّمَٰوَٰتِ وَٱلْأَرْضَ وَلَا يَـُٔودُهُۥ حِفْظُهُمَا وَهُوَ ٱلْعَلِىُّ ٱلْعَظِيمُ", "سورة البقرة: 255 • صحيح البخاري 2311"),
    Entry("المعوذات قبل النوم", "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ قُلْ هُوَ ٱللَّهُ أَحَدٌ ٱللَّهُ ٱلصَّمَدُ لَمْ يَلِدْ وَلَمْ يُولَدْ وَلَمْ يَكُن لَّهُۥ كُفُوًا أَحَدٌۢ\nبِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ قُلْ أَعُوذُ بِرَبِّ ٱلْفَلَقِ مِن شَرِّ مَا خَلَقَ وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ وَمِن شَرِّ ٱلنَّفَّٰثَٰتِ فِى ٱلْعُقَدِ وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ\nبِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ قُلْ أَعُوذُ بِرَبِّ ٱلنَّاسِ مَلِكِ ٱلنَّاسِ إِلَٰهِ ٱلنَّاسِ مِن شَرِّ ٱلْوَسْوَاسِ ٱلْخَنَّاسِ ٱلَّذِى يُوَسْوِسُ فِى صُدُورِ ٱلنَّاسِ مِنَ ٱلْجِنَّةِ وَٱلنَّاسِ", "صحيح البخاري 5017 • السور الثلاث كاملة، وتُكرر المجموعة ثلاث مرات", 3),
    Entry("آخر آيتين من البقرة", "ءَامَنَ ٱلرَّسُولُ بِمَآ أُنزِلَ إِلَيْهِ مِن رَّبِّهِۦ وَٱلْمُؤْمِنُونَ كُلٌّ ءَامَنَ بِٱللَّهِ وَمَلَٰٓئِكَتِهِۦ وَكُتُبِهِۦ وَرُسُلِهِۦ لَا نُفَرِّقُ بَيْنَ أَحَدٍ مِّن رُّسُلِهِۦ وَقَالُوا۟ سَمِعْنَا وَأَطَعْنَا غُفْرَانَكَ رَبَّنَا وَإِلَيْكَ ٱلْمَصِيرُ\nلَا يُكَلِّفُ ٱللَّهُ نَفْسًا إِلَّا وُسْعَهَا لَهَا مَا كَسَبَتْ وَعَلَيْهَا مَا ٱكْتَسَبَتْ رَبَّنَا لَا تُؤَاخِذْنَآ إِن نَّسِينَآ أَوْ أَخْطَأْنَا رَبَّنَا وَلَا تَحْمِلْ عَلَيْنَآ إِصْرًا كَمَا حَمَلْتَهُۥ عَلَى ٱلَّذِينَ مِن قَبْلِنَا رَبَّنَا وَلَا تُحَمِّلْنَا مَا لَا طَاقَةَ لَنَا بِهِۦ وَٱعْفُ عَنَّا وَٱغْفِرْ لَنَا وَٱرْحَمْنَآ أَنتَ مَوْلَىٰنَا فَٱنصُرْنَا عَلَى ٱلْقَوْمِ ٱلْكَٰفِرِينَ", "سورة البقرة: 285-286 • صحيح البخاري 5009")
)
private val adhkar = listOf(
    Entry("سيد الاستغفار", "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي، فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ", "صحيح البخاري 6306"),
    Entry("ذكر", "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ", "صحيح البخاري 6405، مائة مرة في اليوم", 100),
    Entry("ذكران عظيمان", "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ", "صحيح البخاري 6406، وصحيح مسلم 2694")
)

@Composable private fun HomePage(card: Color, fg: Color, muted: Color, dark: Boolean, prefs: android.content.SharedPreferences, open: (String) -> Unit) {
    val d = LocalDate.now(PRAYER_ZONE)
    val v = verses[d.dayOfYear % verses.size]
    val dua = duas[d.dayOfYear % duas.size]
    var customize by remember { mutableStateOf(false) }
    var showVerse by remember { mutableStateOf(prefs.getBoolean("home_verse", true)) }
    var showDua by remember { mutableStateOf(prefs.getBoolean("home_dua", true)) }
    var showTafsir by remember { mutableStateOf(prefs.getBoolean("home_tafsir", true)) }
    var showPrayerTable by remember { mutableStateOf(prefs.getBoolean("home_prayer_table", true)) }
    var showQuickActions by remember { mutableStateOf(prefs.getBoolean("home_quick_actions", true)) }
    val accent = if (dark) Gold else WirdGreen
    val hero = if (dark) Color(0xFF0D6B50) else Color(0xFFE2EBDD)
    LazyColumn(contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(d.format(DateTimeFormatter.ofPattern("EEEE، d MMMM", Locale("ar"))), color = muted, fontSize = 12.sp)
                    Text("حيّاك الله في وِرد", color = fg, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = { customize = true }) { Text("تخصيص", color = accent) }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().background(hero, RoundedCornerShape(28.dp)).padding(22.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("أنس | وِرد", color = if (dark) Color.White else Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Box(Modifier.size(5.dp).background(if (dark) Gold else WirdGreen, CircleShape))
                    Text("رفيق يومك", color = if (dark) Color(0xFFE5D8B8) else WirdGreen, fontSize = 11.sp)
                }
                Text("وَاذْكُرْ رَبَّكَ كَثِيرًا", color = if (dark) Color.White else Ink, fontSize = 27.sp, fontWeight = FontWeight.Bold, lineHeight = 42.sp)
                Text("اجعل للقرآن والذكر نصيباً من يومك", color = if (dark) Color(0xFFE3E9E2) else Color(0xFF52665A), fontSize = 13.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    Button(onClick = { open("المصحف") }, colors = ButtonDefaults.buttonColors(containerColor = if (dark) Color(0xFFF3EBDD) else WirdGreen, contentColor = if (dark) Ink else Color.White)) {
                        Icon(Icons.Rounded.MenuBook, null)
                        Spacer(Modifier.width(6.dp))
                        Text("افتح المصحف")
                    }
                    OutlinedButton(onClick = { open("الأذكار") }, colors = ButtonDefaults.outlinedButtonColors(contentColor = if (dark) Color.White else WirdGreen)) {
                        Text("أذكار اليوم")
                    }
                }
            }
        }
        item { NextPrayerCard(card, fg, muted, prefs) }
        if (showQuickActions) {
            item { Text("مساحتك الإيمانية", color = fg, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        HomeShortcut("المصحف", "قراءة وتدبّر", Icons.Rounded.MenuBook, card, fg, accent, Modifier.weight(1f)) { open("المصحف") }
                        HomeShortcut("الأذكار", "صباح ومساء", Icons.Rounded.AutoAwesome, card, fg, accent, Modifier.weight(1f)) { open("الأذكار") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        HomeShortcut("القبلة", "اتجاه الصلاة", Icons.Rounded.Explore, card, fg, accent, Modifier.weight(1f)) { open("القبلة") }
                        HomeShortcut("خطة الختم", "تابع إنجازك", Icons.Rounded.TrackChanges, card, fg, accent, Modifier.weight(1f)) { open("خطة الختم") }
                    }
                }
            }
        }
        if (showVerse) item { EntryCard(v, card, fg, muted) }
        if (showDua) item { EntryCard(dua, card, fg, muted) }
        item { DailyHadithCard(card, fg, muted) }
        if (showTafsir) item {
            EntryCard(Entry("وقفة تدبّر", "وَبَشِّرِ الصَّابِرِينَ", "مقتطف من سورة البقرة: 155 • البشارة للصابرين على أقدار الله، مع الاستعانة بالصبر والصلاة. تفسير السعدي، تفسير الآية."), card, fg, muted)
        }
        if (showPrayerTable) item {
            Column(Modifier.fillMaxWidth().background(card, RoundedCornerShape(22.dp)).padding(17.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("مواقيت الصلاة", color = fg, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.weight(1f))
                    Text("الخرطوم", color = accent, fontSize = 11.sp)
                }
                PrayerTimes.forDate(d, prayerOffsets(prefs)).forEach { prayer ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(prayer.first, color = muted)
                        Text(prayer.second, color = fg, fontWeight = FontWeight.SemiBold)
                    }
                }
                TextButton(onClick = { open("الصلاة") }) { Text("عرض جدول الصلاة الكامل", color = accent) }
            }
        }
        item {
            Text("كل يوم، خطوة أقرب", color = muted, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))
        }
    }
    if (customize) AlertDialog(onDismissRequest = { customize = false }, title = { Text("تخصيص الشاشة الرئيسية") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("آية اليوم" to showVerse, "دعاء اليوم" to showDua, "التفسير المختصر" to showTafsir, "جدول الصلاة" to showPrayerTable, "الاختصارات" to showQuickActions).forEach { (label, checked) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = checked, onCheckedChange = { value ->
                        when(label) {
                            "آية اليوم" -> { showVerse = value; prefs.edit().putBoolean("home_verse", value).apply() }
                            "دعاء اليوم" -> { showDua = value; prefs.edit().putBoolean("home_dua", value).apply() }
                            "التفسير المختصر" -> { showTafsir = value; prefs.edit().putBoolean("home_tafsir", value).apply() }
                            "جدول الصلاة" -> { showPrayerTable = value; prefs.edit().putBoolean("home_prayer_table", value).apply() }
                            else -> { showQuickActions = value; prefs.edit().putBoolean("home_quick_actions", value).apply() }
                        }
                    })
                    Text(label, color = fg)
                }
            }
        }
    }, confirmButton = { TextButton(onClick = { customize = false }) { Text("تم") } })
}

@Composable private fun HomeShortcut(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, card: Color, fg: Color, accent: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(modifier.fillMaxWidth().background(card, RoundedCornerShape(20.dp)).clickable(onClick = onClick).padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(38.dp).background(accent.copy(alpha = 0.14f), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = accent)
        }
        Text(title, color = fg, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Text(subtitle, color = fg.copy(alpha = 0.65f), fontSize = 11.sp)
    }
}

@Composable private fun NextPrayerCard(card: Color, fg: Color, muted: Color, prefs: android.content.SharedPreferences) {
    var now by remember { mutableStateOf(java.time.LocalTime.now(PRAYER_ZONE)) }
    LaunchedEffect(Unit) {
        while (true) {
            now = java.time.LocalTime.now(PRAYER_ZONE)
            delay(1000)
        }
    }
    val offsets = prayerOffsets(prefs)
    val prayers = PrayerTimes.forDate(LocalDate.now(PRAYER_ZONE), offsets)
    val next = prayers.map { it.first to java.time.LocalTime.parse(it.second) }
        .firstOrNull { it.second.isAfter(now) }
    val nextName = next?.first ?: "الفجر"
    val nextTime = next?.second ?: java.time.LocalTime.parse(PrayerTimes.forDate(LocalDate.now(PRAYER_ZONE).plusDays(1), offsets).first().second)
    val targetDate = if (next == null) LocalDate.now(PRAYER_ZONE).plusDays(1) else LocalDate.now(PRAYER_ZONE)
    val target = targetDate.atTime(nextTime)
    val seconds = java.time.Duration.between(now, target).seconds.coerceAtLeast(0)
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val remainSeconds = seconds % 60
    Column(Modifier.fillMaxWidth().background(card, RoundedCornerShape(18.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text("الصلاة القادمة", color = Gold, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(nextName, color = fg, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Text("موعدها ${nextTime.format(DateTimeFormatter.ofPattern("HH:mm"))}", color = muted, fontSize = 12.sp)
            }
            Text("%02d:%02d:%02d".format(hours, minutes, remainSeconds), color = fg, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        }
        Text("عدّ تنازلي محلي يتحدّث كل ثانية، ولا يحتاج إلى صلاحية موقع أو إنترنت.", color = muted, fontSize = 11.sp)
    }
}

@Composable private fun AdhkarPage(card: Color, fg: Color, muted: Color, prefs: android.content.SharedPreferences) {
    var category by remember { mutableStateOf("الكل") }
    val categories = listOf("الكل", "الصباح والمساء", "بعد الصلاة", "النوم", "أدعية", "أذكار عامة")
    val entries = when (category) {
        "الصباح والمساء" -> morningEvening
        "بعد الصلاة" -> postPrayer
        "النوم" -> sleepAdhkar
        "أدعية" -> duas
        "أذكار عامة" -> adhkar
        else -> (morningEvening + postPrayer + sleepAdhkar + duas + adhkar).distinctBy { it.text }
    }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("أذكار مختارة موثقة", color = fg, fontSize = 21.sp, fontWeight = FontWeight.Bold) }
        item { LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) { items(categories) { c -> FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) }) } } }
        items(entries) { EntryCard(it, card, fg, muted, prefs) }
        item { Text("هذه مجموعة مختارة وليست حصن المسلم كاملاً. المراجع مثبتة مع كل نص.", color = muted, fontSize = 12.sp) }
    }
}

@Composable private fun PrayerPage(card: Color, fg: Color, muted: Color, prefs: android.content.SharedPreferences) {
    val context = LocalContext.current
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("مواقيت الصلاة • الخرطوم", color = fg, fontSize = 21.sp, fontWeight = FontWeight.Bold) }
        item { Text("تقدير فلكي مبدئي بالطريقة المصرية: الفجر 19.5°، العشاء 17.5°، والعصر القياسي. التوقيت UTC+2. طابق الأوقات مع تقويم مسجدك، ثم عدّل الفروق بالدقائق أدناه.", color = muted, fontSize = 12.sp) }
        item {
            Column(Modifier.fillMaxWidth().background(card, RoundedCornerShape(18.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ضبط فروق الدقائق", color = fg, fontWeight = FontWeight.Bold)
                listOf("الفجر", "الظهر", "العصر", "المغرب", "العشاء").forEach { name ->
                    var value by remember(name) { mutableIntStateOf(prefs.getInt("offset_$name", 0)) }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text(name, color = fg, modifier = Modifier.weight(1f))
                        TextButton(onClick = { value = (value - 1).coerceAtLeast(-30); prefs.edit().putInt("offset_$name", value).apply(); PrayerWidgetProvider.refresh(context); if (prefs.getBoolean("prayer_notifications", false)) PrayerNotificationScheduler.scheduleNext(context, prefs) }) { Text("−") }
                        Text("%+d د".format(value), color = fg)
                        TextButton(onClick = { value = (value + 1).coerceAtMost(30); prefs.edit().putInt("offset_$name", value).apply(); PrayerWidgetProvider.refresh(context); if (prefs.getBoolean("prayer_notifications", false)) PrayerNotificationScheduler.scheduleNext(context, prefs) }) { Text("+") }
                    }
                }
                Text("التعديل محلي على هذا الهاتف، من −30 إلى +30 دقيقة.", color = muted, fontSize = 11.sp)
            }
        }
        items((0..6).toList()) { n ->
            val date = LocalDate.now(PRAYER_ZONE).plusDays(n.toLong())
            Column(Modifier.fillMaxWidth().background(card, RoundedCornerShape(18.dp)).padding(16.dp)) {
                Text(date.format(DateTimeFormatter.ofPattern("EEEE، d MMMM", Locale("ar"))), color = fg, fontWeight = FontWeight.Bold)
                PrayerTimes.forDate(date, prayerOffsets(prefs)).forEach { p -> Row(Modifier.fillMaxWidth().padding(top = 7.dp), horizontalArrangement = Arrangement.SpaceBetween) { Text(p.first, color = muted); Text(p.second, color = fg, fontWeight = FontWeight.SemiBold) } }
            }
        }
    }
}

@Composable private fun MorePage(card: Color, fg: Color, muted: Color, prefs: android.content.SharedPreferences, open: (String) -> Unit) {
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("المزيد", color = fg, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        ActionRow("المصحف الشريف", "القرآن الكريم كاملاً بالرسم العثماني، مع البحث والحفظ", card, fg, muted) { open("المصحف") }
        ActionRow("خطة ختم القرآن", "خطط مرنة من 7 إلى 60 يوماً مع متابعة 604 صفحة", card, fg, muted) { open("خطة الختم") }
        ActionRow("مكتبة الحديث النبوي", "أكثر من 100 حديث مصنّف مع التخريج", card, fg, muted) { open("الأحاديث") }
        ActionRow("مكتبة الأدعية", "أدعية قرآنية ونبوية مرتبة ضمن قسم الأذكار", card, fg, muted) { open("الأذكار") }
        ActionRow("المفضلة", "الأذكار والآيات التي حفظتها", card, fg, muted) { open("المفضلة") }
        ActionRow("البحث", "ابحث في الأذكار والآيات والأدعية", card, fg, muted) { open("البحث") }
        ActionRow("رحلتي مع الوِرد", "أهداف يومية وتقويم للاستمرارية", card, fg, muted) { open("رحلتي") }
        ActionRow("دفتر التدبر", "احفظ خواطرك وفوائدك محلياً", card, fg, muted) { open("دفتر التدبر") }
        ActionRow("وضع التركيز", "واجهة هادئة لوردك الحالي", card, fg, muted) { open("وضع التركيز") }
        ActionRow("اتجاه القبلة", "زاوية القبلة من الخرطوم", card, fg, muted) { open("القبلة") }
        ActionRow("تنبيهات الصلاة", "إشعار عادي عند دخول وقت كل صلاة", card, fg, muted) { open("التنبيهات") }
        ActionRow("الأذكار المختارة", "أذكار صحيحة مع المصدر والتخريج", card, fg, muted) { open("الأذكار") }
        ActionRow("تذكير الذكر", "إشعار كل ساعتين من بعد الفجر حتى منتصف الليل", card, fg, muted) { open("تذكير الذكر") }
        ActionRow("الخصوصية والأذونات", "بياناتك محلية ولا نطلب موقعك أو الإنترنت", card, fg, muted) { open("الخصوصية") }
    }
}

@Composable private fun PrivacyPage(card: Color, fg: Color, muted: Color) {
    val context = LocalContext.current
    val notificationGranted = Build.VERSION.SDK_INT < 33 ||
        context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("الخصوصية والأذونات", color = fg, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Column(Modifier.fillMaxWidth().background(card, RoundedCornerShape(18.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("بياناتك على هاتفك", color = Gold, fontWeight = FontWeight.Bold)
            Text("لا يحتوي التطبيق على حسابات أو إعلانات أو أدوات تتبع. المفضلة والتقدم والملاحظات والإعدادات تُحفظ محلياً باستخدام تخزين التطبيق.", color = fg, lineHeight = 23.sp)
            Text("النسخ الاحتياطي السحابي ونقل بيانات التطبيق معطّلان في إعدادات أندرويد.", color = muted, fontSize = 12.sp)
        }
        Column(Modifier.fillMaxWidth().background(card, RoundedCornerShape(18.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("الأذونات", color = Gold, fontWeight = FontWeight.Bold)
            Text("الموقع: لا يُطلب ولا يُرسل. الحساب الافتراضي للخرطوم.", color = fg)
            Text("الإنترنت: غير مطلوب في بيان التطبيق.", color = fg)
            Text("الإشعارات: " + if (notificationGranted) "مسموح بها حالياً أو غير مطلوبة على إصدارك." else "غير مسموح بها حالياً.", color = fg)
            Text("المستشعر: يُقرأ محلياً عند فتح صفحة القبلة فقط.", color = fg)
            Text("استقبال إعادة تشغيل الهاتف: لإعادة جدولة التنبيهات التي اخترت تفعيلها.", color = fg)
        }
        Button(onClick = {
            val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                android.net.Uri.parse("package:" + context.packageName))
            context.startActivity(intent)
        }, modifier = Modifier.fillMaxWidth()) { Text("إدارة أذونات التطبيق من إعدادات الهاتف") }
        Text("يمكنك إيقاف الإشعارات من إعدادات الهاتف. حذف التطبيق يمسح بياناته المحلية.", color = muted, fontSize = 12.sp)
    }
}

@Composable private fun QiblaPage(card: Color, fg: Color, muted: Color) {
    val context = LocalContext.current
    val sm = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val sensor = remember { sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) }
    var heading by remember { mutableFloatStateOf(Float.NaN) }
    DisposableEffect(sensor) {
        val listener = object : SensorEventListener {
            val matrix = FloatArray(9)
            val orientation = FloatArray(3)
            override fun onSensorChanged(event: SensorEvent) {
                SensorManager.getRotationMatrixFromVector(matrix, event.values)
                SensorManager.getOrientation(matrix, orientation)
                heading = (Math.toDegrees(orientation[0].toDouble()).toFloat() + 360f) % 360f
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        if (sensor != null) sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { sm.unregisterListener(listener) }
    }
    val bearing = remember { qiblaBearing(15.5007, 32.5599) }.toFloat()
    val angle = if (heading.isNaN()) bearing else (bearing - heading + 360f) % 360f
    Column(Modifier.fillMaxSize().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(15.dp)) {
        Text("اتجاه القبلة", color = fg, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("الخرطوم • دون صلاحية الموقع", color = muted)
        Box(Modifier.size(250.dp).background(card, CircleShape), contentAlignment = Alignment.Center) {
            Text("N", color = muted, modifier = Modifier.align(Alignment.TopCenter).padding(top = 18.dp))
            Text("➤", color = Gold, fontSize = 76.sp, modifier = Modifier.rotate(angle))
            Text("الكعبة", color = fg, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp))
        }
        Text("زاوية القبلة: ${bearing.roundToInt()}° من الشمال", color = fg, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Text(if (sensor == null) "حساس الاتجاه غير متاح؛ المعروض زاوية حسابية فقط." else if (heading.isNaN()) "بانتظار الحساس. أبعد الهاتف عن المعادن والمغناطيس وحرّكه ببطء بشكل رقم 8 للمعايرة." else "اتجاه الهاتف: ${heading.roundToInt()}° • حرّك الهاتف ببطء للمعايرة", color = muted, textAlign = TextAlign.Center, fontSize = 12.sp)
        Text("الحساس المغناطيسي قد يتأثر بالمعادن والمغناطيس. تأكد من الاتجاه في مكان مفتوح.", color = muted, textAlign = TextAlign.Center, fontSize = 12.sp)
    }
}
private fun qiblaBearing(lat: Double, lon: Double): Double {
    val kaabaLat = Math.toRadians(21.4225)
    val kaabaLon = Math.toRadians(39.8262)
    val userLat = Math.toRadians(lat)
    val deltaLon = kaabaLon - Math.toRadians(lon)
    val y = sin(deltaLon)
    val x = cos(userLat) * tan(kaabaLat) - sin(userLat) * cos(deltaLon)
    return (Math.toDegrees(atan2(y, x)) + 360.0) % 360.0
}

@Composable private fun DhikrReminderPage(card: Color, fg: Color, muted: Color, prefs: android.content.SharedPreferences) {
    val context = LocalContext.current
    val notificationsAllowed = Build.VERSION.SDK_INT < 33 || context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED
    var enabled by remember { mutableStateOf(prefs.getBoolean("dhikr_reminders", false) && notificationsAllowed) }
    LaunchedEffect(notificationsAllowed) {
        if (!notificationsAllowed && prefs.getBoolean("dhikr_reminders", false)) {
            prefs.edit().putBoolean("dhikr_reminders", false).apply()
            DhikrReminderScheduler.cancel(context)
        }
    }
    var status by remember { mutableStateOf("إشعار كل ساعتين بعد الفجر حتى منتصف الليل، دون أذان أو صوت مخصص.") }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        enabled = granted
        prefs.edit().putBoolean("dhikr_reminders", granted).apply()
        if (granted) DhikrReminderScheduler.scheduleNext(context) else DhikrReminderScheduler.cancel(context)
        status = if (granted) "تم تفعيل التذكير." else "لم يتم السماح بالإشعارات."
    }
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
        Text("تذكير الذكر", color = fg, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("يصلك إشعار كل ساعتين بعد الفجر حتى منتصف الليل. لا يوجد أذان أو صوت مخصص؛ صوت الإشعار يتبع إعدادات الهاتف.", color = muted, lineHeight = 22.sp)
        Row(Modifier.fillMaxWidth().background(card, RoundedCornerShape(16.dp)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("تفعيل التذكير", color = fg, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
            Switch(checked = enabled, onCheckedChange = { on ->
                if (on && Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) launcher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                else {
                    enabled = on
                    prefs.edit().putBoolean("dhikr_reminders", on).apply()
                    if (on) DhikrReminderScheduler.scheduleNext(context) else DhikrReminderScheduler.cancel(context)
                    status = if (on) "تم تفعيل التذكير." else "تم إيقاف التذكير."
                }
            })
        }
        Text(status, color = muted, fontSize = 12.sp)
        Text("قد يتأخر الإشعار قليلاً بسبب إدارة البطارية في أندرويد.", color = muted, fontSize = 12.sp)
    }
}
private object DhikrReminderScheduler {
    private const val CODE = 7303
    fun scheduleNext(context: Context) {
        val prefs = context.getSharedPreferences("wird_local", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("dhikr_reminders", false)) return
        val now = java.time.LocalDateTime.now(PRAYER_ZONE)
        val today = LocalDate.now(PRAYER_ZONE)
        val fajrTime = java.time.LocalTime.parse(PrayerTimes.forDate(today, prayerOffsets(prefs)).first().second)
        val fajr = today.atTime(fajrTime)
        var candidate = fajr.plusHours(2)
        while (!candidate.isAfter(now)) candidate = candidate.plusHours(2)
        if (candidate.toLocalDate() != today || candidate.toLocalTime().isAfter(java.time.LocalTime.of(23, 59))) {
            val tomorrow = today.plusDays(1)
            val tomorrowFajr = java.time.LocalTime.parse(PrayerTimes.forDate(tomorrow, prayerOffsets(prefs)).first().second)
            candidate = tomorrow.atTime(tomorrowFajr).plusHours(2)
        }
        val pi = PendingIntent.getBroadcast(context, CODE, Intent(context, DhikrReminderReceiver::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val millis = candidate.atZone(PRAYER_ZONE).toInstant().toEpochMilli()
        (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
    }
    fun cancel(context: Context) {
        val pi = PendingIntent.getBroadcast(context, CODE, Intent(context, DhikrReminderReceiver::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pi)
    }
}
class DhikrReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = context.getSharedPreferences("wird_local", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("dhikr_reminders", false)) return
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            prefs.edit().putBoolean("dhikr_reminders", false).apply()
            DhikrReminderScheduler.cancel(context)
            return
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = "dhikr_reminders"
        if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(NotificationChannel(channel, "تذكير الذكر", NotificationManager.IMPORTANCE_DEFAULT))
        val builder = if (Build.VERSION.SDK_INT >= 26) android.app.Notification.Builder(context, channel) else android.app.Notification.Builder(context)
        manager.notify(7303, builder.setSmallIcon(android.R.drawable.ic_menu_info_details).setContentTitle("تذكير الذكر").setContentText("لا تنسَ ذكر الله").setAutoCancel(true).build())
        DhikrReminderScheduler.scheduleNext(context)
    }
}
@Composable private fun PrayerNotificationsPage(card: Color, fg: Color, muted: Color, prefs: android.content.SharedPreferences) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val notificationsAllowed = Build.VERSION.SDK_INT < 33 || context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED
    var enabled by remember { mutableStateOf(prefs.getBoolean("prayer_notifications", false) && notificationsAllowed) }
    LaunchedEffect(notificationsAllowed) {
        if (!notificationsAllowed && prefs.getBoolean("prayer_notifications", false)) {
            prefs.edit().putBoolean("prayer_notifications", false).apply()
            PrayerNotificationScheduler.cancel(context)
        }
    }
    var status by remember { mutableStateOf("التنبيهات اختيارية وتعمل محلياً.") }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            enabled = true
            prefs.edit().putBoolean("prayer_notifications", true).apply()
            PrayerNotificationScheduler.scheduleNext(context, prefs)
            status = "تم السماح بالإشعارات وتفعيلها."
        } else {
            enabled = false
            prefs.edit().putBoolean("prayer_notifications", false).apply()
            PrayerNotificationScheduler.cancel(context)
            status = "لم يُسمح بالإشعارات. يمكنك تفعيلها من إعدادات التطبيق."
        }
    }
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("تنبيهات الصلاة", color = fg, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("إشعار عادي عند دخول وقت الصلاة، من غير نطق صوتي أو تسجيل أذان.", color = muted, fontSize = 14.sp, lineHeight = 22.sp)
        Row(Modifier.fillMaxWidth().background(card, RoundedCornerShape(16.dp)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("تفعيل تنبيهات الصلوات الخمس", color = fg, fontWeight = FontWeight.Bold)
                Text("مواقيت الخرطوم مع فروق الدقائق المضبوطة", color = muted, fontSize = 11.sp)
            }
            Switch(checked = enabled, onCheckedChange = { checked ->
                if (checked) {
                    if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                    else { enabled = true; prefs.edit().putBoolean("prayer_notifications", true).apply(); PrayerNotificationScheduler.scheduleNext(context, prefs); status = "تم تفعيل الإشعارات." }
                } else { enabled = false; prefs.edit().putBoolean("prayer_notifications", false).apply(); PrayerNotificationScheduler.cancel(context); status = "تم إيقاف التنبيهات." }
            })
        }
        Text(status, color = muted, fontSize = 12.sp)
        Text("أندرويد قد يؤخر الإشعار قليلاً لتوفير البطارية. لا يحتاج التطبيق إلى الإنترنت أو الموقع.", color = muted, fontSize = 12.sp, lineHeight = 19.sp)
    }
}

private object PrayerNotificationScheduler {
    private const val REQUEST_CODE = 7302
    fun scheduleNext(context: Context, prefs: android.content.SharedPreferences) {
        if (!prefs.getBoolean("prayer_notifications", false)) return
        val now = java.time.LocalTime.now(PRAYER_ZONE)
        val today = PrayerTimes.forDate(LocalDate.now(PRAYER_ZONE), prayerOffsets(prefs))
        val next = today.map { it.first to java.time.LocalTime.parse(it.second) }.firstOrNull { it.second.isAfter(now) }
        val chosen = next ?: PrayerTimes.forDate(LocalDate.now(PRAYER_ZONE).plusDays(1), prayerOffsets(prefs)).first().let { it.first to java.time.LocalTime.parse(it.second) }
        val date = if (next == null) LocalDate.now(PRAYER_ZONE).plusDays(1) else LocalDate.now(PRAYER_ZONE)
        val trigger = date.atTime(chosen.second).atZone(PRAYER_ZONE).toInstant().toEpochMilli()
        val alarmIntent = Intent(context, PrayerNotificationReceiver::class.java).putExtra("prayer_name", chosen.first)
        val pending = PendingIntent.getBroadcast(context, REQUEST_CODE, alarmIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pending)
    }
    fun cancel(context: Context) {
        val alarmIntent = Intent(context, PrayerNotificationReceiver::class.java)
        val pending = PendingIntent.getBroadcast(context, REQUEST_CODE, alarmIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pending)
    }
}

class PrayerNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = context.getSharedPreferences("wird_local", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("prayer_notifications", false)) return
        val prayer = intent.getStringExtra("prayer_name") ?: return
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            prefs.edit().putBoolean("prayer_notifications", false).apply()
            PrayerNotificationScheduler.cancel(context)
            PrayerWidgetProvider.refresh(context)
            return
        }
        PrayerNotificationScheduler.scheduleNext(context, prefs)
        PrayerWidgetProvider.refresh(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = "prayer_times"
        if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(NotificationChannel(channel, "تنبيهات الصلاة", NotificationManager.IMPORTANCE_DEFAULT))
        val builder = if (Build.VERSION.SDK_INT >= 26) android.app.Notification.Builder(context, channel) else android.app.Notification.Builder(context)
        val notification = builder.setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("حان وقت صلاة $prayer").setContentText("أنس | وِرد • مواقيت الخرطوم").setAutoCancel(true).build()
        manager.notify(7302, notification)
    }
}

class PrayerNotificationBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val prefs = context.getSharedPreferences("wird_local", Context.MODE_PRIVATE)
            if (prefs.getBoolean("prayer_notifications", false)) PrayerNotificationScheduler.scheduleNext(context, prefs)
            if (prefs.getBoolean("dhikr_reminders", false)) DhikrReminderScheduler.scheduleNext(context)
            PrayerWidgetProvider.refresh(context)
        }
    }
}
class ClockChangeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = context.getSharedPreferences("wird_local", Context.MODE_PRIVATE)
        if (prefs.getBoolean("prayer_notifications", false)) PrayerNotificationScheduler.scheduleNext(context, prefs)
        if (prefs.getBoolean("dhikr_reminders", false)) DhikrReminderScheduler.scheduleNext(context)
        PrayerWidgetProvider.refresh(context)
    }
}


@Composable private fun JourneyPage(card: Color, fg: Color, muted: Color, prefs: android.content.SharedPreferences) {
    val today = LocalDate.now(PRAYER_ZONE).toString()
    var target by remember { mutableIntStateOf(prefs.getInt("daily_target", 1)) }
    var targetKind by remember { mutableStateOf(prefs.getString("daily_target_kind", "أذكار") ?: "أذكار") }
    var targetMenu by remember { mutableStateOf(false) }
    var progress by remember(today) { mutableIntStateOf(prefs.getInt("journey_progress_$today", 0)) }
    var done by remember(today) { mutableStateOf(prefs.getBoolean("journey_done_$today", false)) }
    var challenge by remember { mutableIntStateOf(prefs.getInt("journey_challenge_days", 7).coerceIn(7, 30)) }
    val completed = (0..29).count { prefs.getBoolean("journey_done_" + LocalDate.now(PRAYER_ZONE).minusDays(it.toLong()).toString(), false) }
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("رحلتك مع الوِرد", color = fg, fontSize = 23.sp, fontWeight = FontWeight.Bold) }
        item {
            Column(Modifier.fillMaxWidth().background(card, RoundedCornerShape(20.dp)).padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("هدفك اليومي", color = Gold, fontWeight = FontWeight.Bold)
                Text("اختر نوع الورد وعدداً بسيطاً تستطيع المحافظة عليه.", color = muted)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        OutlinedButton(onClick = { targetMenu = true }) { Text(targetKind, color = fg); Icon(Icons.Rounded.ExpandMore, null) }
                        DropdownMenu(expanded = targetMenu, onDismissRequest = { targetMenu = false }) {
                            listOf("أذكار", "صفحات القرآن").forEach { option ->
                                DropdownMenuItem(text = { Text(option) }, onClick = { targetKind = option; prefs.edit().putString("daily_target_kind", option).apply(); targetMenu = false })
                            }
                        }
                    }
                    Text("هدفك", color = fg, modifier = Modifier.weight(1f))
                    IconButton(onClick = { target = (target - 1).coerceAtLeast(1); prefs.edit().putInt("daily_target", target).apply() }) { Icon(Icons.Rounded.Remove, null, tint = Gold) }
                    Text("$target", color = fg, fontSize = 22.sp)
                    IconButton(onClick = { target = (target + 1).coerceAtMost(100); prefs.edit().putInt("daily_target", target).apply() }) { Icon(Icons.Rounded.Add, null, tint = Gold) }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("تحدّيك الشخصي", color = fg, modifier = Modifier.weight(1f))
                    listOf(7, 14, 30).forEach { days ->
                        FilterChip(selected = challenge == days, onClick = { challenge = days; prefs.edit().putInt("journey_challenge_days", days).apply() }, label = { Text("$days يوم") })
                    }
                }
                Text("إنجازك اليوم", color = fg, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                    IconButton(onClick = { progress = (progress - 1).coerceAtLeast(0); prefs.edit().putInt("journey_progress_$today", progress).apply() }) { Icon(Icons.Rounded.RemoveCircleOutline, null, tint = Gold) }
                    Text("$progress / $target", color = fg, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { progress = (progress + 1).coerceAtMost(10000); prefs.edit().putInt("journey_progress_$today", progress).apply() }) { Icon(Icons.Rounded.AddCircleOutline, null, tint = Gold) }
                }
                LinearProgressIndicator(progress = { (progress.toFloat() / target.toFloat()).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth(), color = Gold)
                Button(
                    onClick = { done = !done; prefs.edit().putBoolean("journey_done_$today", done).apply() },
                    enabled = progress >= target || done
                ) { Text(if (done) "إلغاء تسجيل الإنجاز" else "تسجيل إنجاز اليوم") }
                Text(
                    when {
                        done -> "بارك الله في وقتك، تقبّل الله منك."
                        progress >= target -> "أتممت هدفك اليوم، يمكنك تسجيل الإنجاز."
                        else -> "خذها بهدوء، الاستمرار أهم من الضغط."
                    },
                    color = muted
                )
            }
        }
        item {
            Column(Modifier.fillMaxWidth().background(card, RoundedCornerShape(20.dp)).padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("تقويم الاستمرارية • آخر 30 يوماً", color = Gold, fontWeight = FontWeight.Bold)
                Text("أيام الإنجاز: $completed من 30", color = fg, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(
                    when {
                        completed >= 30 -> "إنجاز الثلاثين يوماً"
                        completed >= 7 -> "إنجاز أسبوع من الأيام المكتملة"
                        completed >= 1 -> "بداية طيبة، واصل برفق"
                        else -> "ابدأ بهدف صغير يناسب يومك"
                    },
                    color = muted,
                    fontSize = 12.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    (29 downTo 0).forEach { n ->
                        val key = "journey_done_" + LocalDate.now(PRAYER_ZONE).minusDays(n.toLong()).toString()
                        Box(Modifier.weight(1f).height(23.dp).background(if (prefs.getBoolean(key, false)) Gold else muted.copy(alpha = 0.18f), RoundedCornerShape(4.dp)))
                    }
                }
                val challengeCount = (0 until challenge).count { n -> prefs.getBoolean("journey_done_" + LocalDate.now(PRAYER_ZONE).minusDays(n.toLong()).toString(), false) }
                Text("تحدّي شخصي: $challengeCount / $challenge يوماً", color = fg, fontWeight = FontWeight.SemiBold)
                LinearProgressIndicator(progress = { (challengeCount.toFloat() / challenge).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth(), color = Gold)
                Text("إنجازاتك", color = Gold, fontWeight = FontWeight.Bold)
                listOf(1 to "بداية مباركة", 7 to "7 أيام مكتملة", 14 to "14 يوماً مكتملاً", 30 to "30 يوماً مكتملاً").forEach { (days, title) ->
                    Row(Modifier.fillMaxWidth().background(if (completed >= days) Gold.copy(alpha = 0.16f) else muted.copy(alpha = 0.08f), RoundedCornerShape(10.dp)).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (completed >= days) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock, null, tint = if (completed >= days) Gold else muted)
                        Spacer(Modifier.width(9.dp))
                        Column { Text(title, color = fg, fontWeight = FontWeight.SemiBold); Text(if (completed >= days) "تم فتح هذا الإنجاز" else "يُفتح عند إكمال $days يوماً", color = muted, fontSize = 11.sp) }
                    }
                }
                if (challengeCount >= challenge) Text("أكملت التحدّي المحدد. تقبّل الله منك.", color = Gold, fontWeight = FontWeight.Bold)
                Text("المتابعة شخصية، ولا توجد مقارنة أو ترتيب مع الآخرين.", color = muted, fontSize = 11.sp)
            }
        }
    }
}

@Composable private fun ReflectionPage(card: Color, fg: Color, muted: Color, prefs: android.content.SharedPreferences) {
    var note by remember { mutableStateOf("") }
    var notes by remember {
        mutableStateOf(
            prefs.getStringSet("reflection_notes", emptySet())?.toList()
                ?: listOfNotNull(prefs.getString("reflection_note", null)?.takeIf { it.isNotBlank() })
        )
    }
    var saved by remember { mutableStateOf("تُحفظ ملاحظاتك على هذا الهاتف فقط.") }
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("دفتر التدبر", color = fg, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("دوّن آية أو فائدة أو خاطرة، واحتفظ بأكثر من ملاحظة.", color = muted)
        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            modifier = Modifier.fillMaxWidth().heightIn(min = 110.dp),
            placeholder = { Text("اكتب ملاحظتك هنا...") }
        )
        Button(
            onClick = {
                val body = note.trim()
                if (body.isNotEmpty()) {
                    val stamp = java.time.LocalDateTime.now(PRAYER_ZONE).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                    val record = "$stamp\n$body"
                    val updated = notes.toMutableSet().apply { add(record) }
                    prefs.edit().putStringSet("reflection_notes", updated).apply()
                    notes = updated.toList().sortedDescending()
                    note = ""
                    saved = "تم حفظ الملاحظة محلياً."
                }
            },
            enabled = note.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("إضافة الملاحظة") }
        Text(saved, color = muted, fontSize = 12.sp)
        Text("ملاحظاتك السابقة", color = Gold, fontWeight = FontWeight.Bold)
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (notes.isEmpty()) item { Text("لا توجد ملاحظات محفوظة بعد.", color = muted) }
            items(notes.sortedDescending()) { entry ->
                Row(
                    Modifier.fillMaxWidth().background(card, RoundedCornerShape(14.dp)).padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(entry, color = fg, modifier = Modifier.weight(1f), lineHeight = 22.sp)
                    IconButton(onClick = {
                        val updated = notes.toMutableSet().apply { remove(entry) }
                        prefs.edit().putStringSet("reflection_notes", updated).apply()
                        notes = updated.toList().sortedDescending()
                    }) { Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف الملاحظة", tint = muted) }
                }
            }
        }
    }
}

@Composable private fun FocusPage(card: Color, fg: Color, muted: Color, prefs: android.content.SharedPreferences) {
    var kind by remember { mutableStateOf(prefs.getString("focus_kind", "آيات") ?: "آيات") }
    var expanded by remember { mutableStateOf(false) }
    var active by remember { mutableStateOf(prefs.getBoolean("focus_active", false)) }
    var selected by remember { mutableIntStateOf(prefs.getInt("focus_index", 0)) }
    val entries = when (kind) { "أذكار الصباح والمساء" -> morningEvening; "أذكار بعد الصلاة" -> postPrayer; "أذكار النوم" -> sleepAdhkar; "أدعية" -> duas; "أذكار عامة" -> adhkar; else -> verses }
    val entry = entries[selected.coerceIn(0, entries.lastIndex)]
    Column(Modifier.fillMaxSize().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("وضع التركيز", color = fg, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("اختر نوع وردك ومحتواه، ثم ابدأ جلسة هادئة بلا ضغط.", color = muted, textAlign = TextAlign.Center)
        Box {
            OutlinedButton(onClick = { expanded = true }) { Text(kind, color = fg); Icon(Icons.Rounded.ExpandMore, null) }
            DropdownMenu(expanded, { expanded = false }) {
                listOf("آيات", "أذكار الصباح والمساء", "أذكار بعد الصلاة", "أذكار النوم", "أدعية", "أذكار عامة").forEach { option ->
                    DropdownMenuItem(text = { Text(option) }, onClick = { kind = option; selected = 0; prefs.edit().putString("focus_kind", option).putInt("focus_index", 0).apply(); expanded = false })
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { selected = (selected - 1).coerceAtLeast(0); prefs.edit().putInt("focus_index", selected).apply() }) { Text("السابق") }
            Text("${selected + 1} / ${entries.size}", color = muted)
            TextButton(onClick = { selected = (selected + 1).coerceAtMost(entries.lastIndex); prefs.edit().putInt("focus_index", selected).apply() }) { Text("التالي") }
        }
        Column(Modifier.fillMaxWidth().weight(1f).background(card, RoundedCornerShape(22.dp)).padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(entry.title, color = Gold, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(18.dp))
            Text(entry.text, color = fg, fontSize = 23.sp, lineHeight = 40.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(18.dp))
            Text(entry.source, color = muted, fontSize = 12.sp, textAlign = TextAlign.Center)
        }
        Button(onClick = { active = !active; prefs.edit().putBoolean("focus_active", active).apply() }, modifier = Modifier.fillMaxWidth()) {
            Text(if (active) "إنهاء جلسة التركيز" else "بدء جلسة التركيز")
        }
        Text(if (active) "جلسة التركيز نشطة. خذ وقتك." else "لم تبدأ جلسة بعد.", color = muted, fontSize = 12.sp)
    }
}

private fun allSavedEntries(): List<Entry> = (morningEvening + postPrayer + sleepAdhkar + duas + adhkar + verses).distinctBy { it.title + it.text + it.source }

private fun normalizeQuranSearch(value: String): String =
    java.text.Normalizer.normalize(value, java.text.Normalizer.Form.NFC)
        .replace(Regex("[\\u064B-\\u065F\\u0670\\u0640]"), "")
        .replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا').replace('ٱ', 'ا')
        .replace('ى', 'ي').replace('ؤ', 'و').replace('ئ', 'ي')
        .trim()

@Composable private fun QuranPage(card: Color, fg: Color, muted: Color, prefs: android.content.SharedPreferences) {
    val context = LocalContext.current
    var book by remember { mutableStateOf<QuranBook?>(null) }
    var loadError by remember { mutableStateOf(false) }
    var selectedSurah by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }
    var showBookmarks by remember { mutableStateOf(false) }
    var showSource by remember { mutableStateOf(false) }
    var currentLastAyah by remember { mutableIntStateOf(prefs.getInt("quran_last_ayah", 1).coerceAtLeast(1)) }
    var refresh by remember { mutableIntStateOf(0) }
    val bookmarks = remember(refresh) { prefs.getStringSet("quran_bookmarks", emptySet())?.toSet() ?: emptySet() }

    LaunchedEffect(Unit) {
        try {
            val loaded = withContext(Dispatchers.IO) {
                val surahs = mutableListOf<QuranSurah>()
                context.assets.open("quran-data.xml").use { input ->
                    val parser = Xml.newPullParser()
                    parser.setInput(input, "UTF-8")
                    var event = parser.eventType
                    while (event != XmlPullParser.END_DOCUMENT) {
                        if (event == XmlPullParser.START_TAG && parser.name == "sura") {
                            val number = parser.getAttributeValue(null, "index")?.toIntOrNull() ?: 0
                            val count = canonicalQuranAyahCounts.getOrNull(number - 1) ?: 0
                            val name = parser.getAttributeValue(null, "name") ?: ""
                            val type = parser.getAttributeValue(null, "type") ?: ""
                            val metadataAyahCount = parser.getAttributeValue(null, "ayas")?.toIntOrNull()
                            require(number in 1..114 && count > 0 && name.isNotBlank()) { "بيانات سورة غير صالحة: $number" }
                            require(metadataAyahCount == count) { "عدد آيات السورة $number لا يطابق بيانات المصدر" }
                            require(type == "Meccan" || type == "Medinan") { "نوع نزول السورة غير معروف: $number" }
                            surahs.add(QuranSurah(number, name, count, type))
                        }
                        event = parser.next()
                    }
                }
                val lines = context.assets.open("quran-uthmani.txt").bufferedReader(Charsets.UTF_8).use { reader ->
                    reader.readLines().filter { it.isNotEmpty() && !it.startsWith("#") }
                }
                require(surahs.size == 114) { "عدد السور في بيانات المصدر غير مكتمل" }
                require(surahs.sumOf { it.ayahCount } == 6236) { "مجموع الآيات في التوزيع القرآني غير صحيح" }
                require(lines.size == 6236) { "عدد أسطر المصحف لا يساوي 6236" }
                val verses = ArrayList<QuranVerse>(6236)
                var cursor = 0
                surahs.forEach { surah ->
                    repeat(surah.ayahCount) { ayahIndex ->
                        verses.add(QuranVerse(surah.number, ayahIndex + 1, lines[cursor++]))
                    }
                }
                QuranBook(surahs.sortedBy { it.number }, verses)
            }
            book = loaded
        } catch (_: Exception) {
            loadError = true
        }
    }

    val currentBook = book
    val lastSurah = prefs.getInt("quran_last_surah", 1).coerceIn(1, 114)
    val lastAyah = prefs.getInt("quran_last_ayah", 1).coerceAtLeast(1)
    val normalizedQuery = remember(query) { normalizeQuranSearch(query) }

    if (currentBook == null) {
        Column(Modifier.fillMaxSize().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            if (loadError) {
                Text("تعذّر تحميل بيانات المصحف.", color = fg, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("لم نعرض نصاً بديلاً حتى لا نعرّض الآيات للخطأ. يرجى إعادة بناء التطبيق بعد تنزيل بيانات المصدر.", color = muted, textAlign = TextAlign.Center)
            } else {
                CircularProgressIndicator(color = Gold)
                Spacer(Modifier.height(12.dp))
                Text("جارٍ التحقق من بيانات المصحف...", color = muted)
            }
        }
        return
    }

    if (selectedSurah == 0) {
        val searchResults = if (normalizedQuery.isBlank()) emptyList() else currentBook.verses.asSequence()
            .filter { normalizeQuranSearch(it.text).contains(normalizedQuery) }
            .take(100)
            .toList()
        val savedResults = if (showBookmarks) currentBook.verses.filter { "${it.surah}:${it.ayah}" in bookmarks } else emptyList()
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { Text("المصحف الشريف", color = fg, fontSize = 23.sp, fontWeight = FontWeight.Bold) }
            item { Text("رواية حفص عن عاصم • الرسم العثماني • نص تنزيل", color = muted, fontSize = 12.sp) }
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it; showBookmarks = false },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("ابحث في آيات القرآن") },
                    trailingIcon = { Icon(Icons.Rounded.Search, contentDescription = "بحث") }
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { selectedSurah = lastSurah; currentLastAyah = lastAyah; query = ""; showBookmarks = false }) {
                        Icon(Icons.Rounded.Bookmark, null); Text("متابعة القراءة • $lastSurah:$lastAyah")
                    }
                    OutlinedButton(onClick = { showBookmarks = !showBookmarks; query = "" }) {
                        Icon(Icons.Rounded.Bookmarks, null); Text(if (showBookmarks) "السور" else "المحفوظات")
                    }
                }
            }
            if (normalizedQuery.isNotBlank()) {
                item { Text("نتائج البحث: ${searchResults.size}${if (searchResults.size == 100) "+" else ""}", color = Gold, fontWeight = FontWeight.Bold) }
                items(searchResults, key = { "search-${it.surah}-${it.ayah}" }) { verse ->
                    Column(Modifier.fillMaxWidth().background(card, RoundedCornerShape(16.dp)).clickable {
                        selectedSurah = verse.surah
                        currentLastAyah = verse.ayah
                        prefs.edit().putInt("quran_last_surah", verse.surah).putInt("quran_last_ayah", verse.ayah).apply()
                    }.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${currentBook.surahs[verse.surah - 1].name} • الآية ${verse.ayah}", color = Gold, fontWeight = FontWeight.Bold)
                        Text(verse.text, color = fg, fontSize = 20.sp, lineHeight = 36.sp, textAlign = TextAlign.Start)
                    }
                }
            } else if (showBookmarks) {
                item { Text("الآيات المحفوظة", color = Gold, fontWeight = FontWeight.Bold) }
                if (savedResults.isEmpty()) item { Text("لم تحفظ آيات بعد.", color = muted) }
                items(savedResults, key = { "saved-${it.surah}-${it.ayah}" }) { verse ->
                    Column(Modifier.fillMaxWidth().background(card, RoundedCornerShape(16.dp)).clickable {
                        selectedSurah = verse.surah
                        currentLastAyah = verse.ayah
                        prefs.edit().putInt("quran_last_surah", verse.surah).putInt("quran_last_ayah", verse.ayah).apply()
                    }.padding(14.dp)) {
                        Text("${currentBook.surahs[verse.surah - 1].name} • ${verse.ayah}", color = Gold, fontWeight = FontWeight.Bold)
                        Text(verse.text, color = fg, fontSize = 20.sp, lineHeight = 36.sp)
                    }
                }
            } else {
                item { Text("السور • 114 سورة • 6236 آية", color = Gold, fontWeight = FontWeight.Bold) }
                items(currentBook.surahs, key = { it.number }) { surah ->
                    Row(
                        Modifier.fillMaxWidth().background(card, RoundedCornerShape(14.dp)).clickable {
                            selectedSurah = surah.number
                            currentLastAyah = 1
                            query = ""
                        }.padding(15.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(surah.number.toString(), color = Gold, modifier = Modifier.width(36.dp), fontWeight = FontWeight.Bold)
                        Column(Modifier.weight(1f)) {
                            Text(surah.name, color = fg, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("${surah.ayahCount} آية • ${if (surah.revelation == "Meccan") "مكية" else "مدنية"}", color = muted, fontSize = 11.sp)
                        }
                        Icon(Icons.Rounded.ChevronLeft, null, tint = Gold)
                    }
                }
            }
            item {
                TextButton(onClick = { showSource = true }) {
                    Text("مصدر النص والترخيص • Tanzil Uthmani 1.1", color = muted, fontSize = 11.sp)
                }
            }
        }
        if (showSource) {
            AlertDialog(
                onDismissRequest = { showSource = false },
                title = { Text("مصدر المصحف وحقوق النص") },
                text = {
                    Text(
                        "النص العثماني برواية حفص من مشروع تنزيل Tanzil، الإصدار 1.1. نُقل حرفياً دون تعديل.\n\n" +
                            "Copyright (C) 2007-2021 Tanzil Project. License: Creative Commons Attribution 3.0. " +
                            "يُسمح بنسخ النص وتوزيعه كما هو، ولا يُسمح بتغييره. يجب ذكر المصدر وإتاحة رابط Tanzil.",
                        color = fg
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        showSource = false
                        context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://tanzil.net")))
                    }) { Text("زيارة مصدر النص") }
                },
                dismissButton = {
                    TextButton(onClick = { showSource = false }) { Text("إغلاق") }
                }
            )
        }
    } else {
        val surah = currentBook.surahs[selectedSurah - 1]
        val verses = currentBook.verses.filter { it.surah == selectedSurah }
        val firstVerseWords = verses.firstOrNull()?.text?.split(" ", limit = 5).orEmpty()
        val hasSeparateBismillah = selectedSurah != 1 && selectedSurah != 9 && firstVerseWords.size == 5
        val bismillahText = if (hasSeparateBismillah) firstVerseWords.take(4).joinToString(" ") else ""
        val firstVerseDisplay = if (hasSeparateBismillah) firstVerseWords.drop(4).joinToString(" ") else verses.firstOrNull()?.text.orEmpty()
        val listState = androidx.compose.foundation.lazy.rememberLazyListState()
        LaunchedEffect(selectedSurah, currentLastAyah) {
            val firstVerseItem = if (selectedSurah != 1 && selectedSurah != 9) 2 else 1
            listState.scrollToItem((firstVerseItem + currentLastAyah - 1).coerceAtLeast(0))
        }
        LazyColumn(state = listState, contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { selectedSurah = 0 }) { Icon(Icons.Rounded.ArrowBack, "رجوع", tint = Gold) }
                    Column(Modifier.weight(1f)) {
                        Text(surah.name, color = fg, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                        Text("سورة ${surah.number} • ${surah.ayahCount} آية", color = muted, fontSize = 12.sp)
                    }
                    IconButton(onClick = {
                        selectedSurah = if (selectedSurah == 114) 1 else selectedSurah + 1
                        currentLastAyah = 1
                    }) { Icon(Icons.Rounded.SkipNext, "السورة التالية", tint = Gold) }
                }
            }
            if (hasSeparateBismillah) {
                item {
                    Text(
                        bismillahText,
                        color = Gold,
                        fontSize = 21.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                    )
                }
            }
            items(verses, key = { "ayah-${it.surah}-${it.ayah}" }) { verse ->
                val isSaved = "${verse.surah}:${verse.ayah}" in bookmarks
                Column(Modifier.fillMaxWidth().background(card, RoundedCornerShape(16.dp)).clickable {
                    currentLastAyah = verse.ayah
                    prefs.edit().putInt("quran_last_surah", verse.surah).putInt("quran_last_ayah", verse.ayah).apply()
                }.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("﴿${verse.ayah}﴾", color = Gold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        IconButton(onClick = {
                            val updated = bookmarks.toMutableSet()
                            val key = "${verse.surah}:${verse.ayah}"
                            if (isSaved) updated.remove(key) else updated.add(key)
                            prefs.edit().putStringSet("quran_bookmarks", updated).apply()
                            refresh++
                        }) { Icon(if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, contentDescription = "حفظ الآية", tint = Gold) }
                        TextButton(onClick = {
                            prefs.edit().putInt("quran_last_surah", verse.surah).putInt("quran_last_ayah", verse.ayah).apply()
                        }) { Text("حُفظ الموضع", fontSize = 11.sp) }
                    }
                    Text(if (verse.ayah == 1 && hasSeparateBismillah) firstVerseDisplay else verse.text, color = fg, fontSize = 23.sp, lineHeight = 43.sp, textAlign = TextAlign.Start)
                }
            }
            item { Text("النص العثماني من مشروع تنزيل Tanzil • لا يُعدّل داخل التطبيق.", color = muted, fontSize = 11.sp) }
        }
    }
}

@Composable private fun FavoritesPage(card: Color, fg: Color, muted: Color, prefs: android.content.SharedPreferences) {
    var refresh by remember { mutableIntStateOf(0) }
    val saved = remember(refresh) { prefs.getStringSet("favorites", emptySet())?.toSet() ?: emptySet() }
    val entries = remember(saved) { allSavedEntries().filter { (it.title + "\u001f" + it.text + "\u001f" + it.source) in saved } }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("مفضلتك", color = fg, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
        if (entries.isEmpty()) item { Text("لم تحفظ شيئاً بعد. اضغط علامة الحفظ بجانب أي ذكر أو آية.", color = muted) }
        items(entries) { EntryCard(it, card, fg, muted, prefs) { refresh++ } }
    }
}

@Composable private fun SearchPage(card: Color, fg: Color, muted: Color, prefs: android.content.SharedPreferences) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var quranVerses by remember { mutableStateOf<List<QuranVerse>>(emptyList()) }
    var quranLoadError by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        try {
            quranVerses = withContext(Dispatchers.IO) {
                val lines = context.assets.open("quran-uthmani.txt").bufferedReader(Charsets.UTF_8).use { reader ->
                    reader.readLines().filter { it.isNotEmpty() && !it.startsWith("#") }
                }
                require(lines.size == 6236) { "Quran source incomplete" }
                val result = ArrayList<QuranVerse>(6236)
                var cursor = 0
                canonicalQuranAyahCounts.forEachIndexed { index, count ->
                    repeat(count) { ayahIndex ->
                        result.add(QuranVerse(index + 1, ayahIndex + 1, lines[cursor++]))
                    }
                }
                result
            }
        } catch (_: Exception) {
            quranLoadError = true
        }
    }
    val normalizedQuery = remember(query) { normalizeQuranSearch(query) }
    val results = allSavedEntries().filter {
        normalizedQuery.isNotBlank() && (
            normalizeQuranSearch(it.title).contains(normalizedQuery) ||
            normalizeQuranSearch(it.text).contains(normalizedQuery) ||
            normalizeQuranSearch(it.source).contains(normalizedQuery)
        )
    }
    val quranResults = remember(normalizedQuery, quranVerses) {
        if (normalizedQuery.isBlank()) emptyList()
        else quranVerses.filter { normalizeQuranSearch(it.text).contains(normalizedQuery) }.take(100)
    }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("بحث شامل في وِرد", color = fg, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
        item {
            OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
                label = { Text("ابحث في القرآن والأذكار والأدعية") }, singleLine = true,
                trailingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) })
        }
        if (normalizedQuery.isNotBlank()) {
            item { Text("القرآن الكريم • ${quranResults.size}${if (quranResults.size == 100) "+" else ""}", color = Gold, fontWeight = FontWeight.Bold) }
            if (quranLoadError) item { Text("تعذّر تحميل نص المصحف للبحث. افتح صفحة المصحف للتحقق من المصدر.", color = muted) }
            if (quranResults.isEmpty() && !quranLoadError) item { Text("لا توجد آيات مطابقة.", color = muted) }
            items(quranResults, key = { "global-quran-${it.surah}-${it.ayah}" }) { verse ->
                Column(Modifier.fillMaxWidth().background(card, RoundedCornerShape(16.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("القرآن • سورة ${verse.surah} • الآية ${verse.ayah}", color = Gold, fontWeight = FontWeight.Bold)
                    Text(verse.text, color = fg, fontSize = 20.sp, lineHeight = 36.sp)
                }
            }
            item { Text("الأذكار والأدعية والبطاقات • ${results.size}", color = Gold, fontWeight = FontWeight.Bold) }
            if (results.isEmpty()) item { Text("لا توجد نتائج في هذا القسم.", color = muted) }
            items(results) { EntryCard(it, card, fg, muted, prefs) }
        } else {
            item { Text("اكتب كلمة للبحث في كامل نص القرآن والمحتوى المتاح داخل التطبيق.", color = muted) }
        }
    }
}

@Composable private fun EntryCard(
    e: Entry,
    card: Color,
    fg: Color,
    muted: Color,
    prefs: android.content.SharedPreferences? = null,
    onFavoriteChanged: (() -> Unit)? = null
) {
    var refresh by remember { mutableIntStateOf(0) }
    val key = e.title + "\u001f" + e.text + "\u001f" + e.source
    var dhikrCount by remember(key) { mutableIntStateOf(prefs?.getInt("adhkar_count_" + key.hashCode(), 0) ?: 0) }
    val saved = remember(refresh) { prefs?.getStringSet("favorites", emptySet())?.contains(key) == true }
    Column(Modifier.fillMaxWidth().background(card, RoundedCornerShape(18.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(e.title, color = Gold, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            if (prefs != null) IconButton(onClick = {
                val current = prefs.getStringSet("favorites", emptySet())?.toMutableSet() ?: mutableSetOf()
                if (current.contains(key)) current.remove(key) else current.add(key)
                prefs.edit().putStringSet("favorites", current).apply()
                refresh++
                onFavoriteChanged?.invoke()
            }) { Icon(if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, contentDescription = "حفظ في المفضلة", tint = Gold) }
        }
        Text(e.text, color = fg, fontSize = 19.sp, lineHeight = 33.sp, textAlign = TextAlign.Start)
        Text(e.source, color = muted, fontSize = 11.sp, lineHeight = 17.sp)
        if (e.repeatCount > 1) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("العدد: $dhikrCount / ${e.repeatCount}", color = fg, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { dhikrCount = 0; prefs?.edit()?.putInt("adhkar_count_" + key.hashCode(), 0)?.apply() }) { Text("تصفير") }
                    Button(onClick = {
                        dhikrCount = (dhikrCount + 1).coerceAtMost(e.repeatCount)
                        prefs?.edit()?.putInt("adhkar_count_" + key.hashCode(), dhikrCount)?.apply()
                    }) { Text(if (dhikrCount >= e.repeatCount) "مكتمل" else "تسبيح") }
                }
            }
        }
    }
}
@Composable private fun ActionRow(title: String, desc: String, card: Color, fg: Color, muted: Color, click: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(card, RoundedCornerShape(18.dp)).clickable { click() }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) { Text(title, color = fg, fontWeight = FontWeight.Bold); Text(desc, color = muted, fontSize = 11.sp) }
        Icon(Icons.Rounded.ChevronLeft, null, tint = Gold)
    }
}

fun prayerOffsets(prefs: android.content.SharedPreferences): Map<String, Int> = listOf("الفجر", "الظهر", "العصر", "المغرب", "العشاء").associateWith { prefs.getInt("offset_" + it, 0) }

object PrayerTimes {
    private const val LAT = 15.5007
    private const val LON = 32.5599
    fun today() = forDate(LocalDate.now(PRAYER_ZONE))
    fun forDate(date: LocalDate, offsets: Map<String, Int> = emptyMap()): List<Pair<String, String>> {
        val g = 2.0 * Math.PI / date.lengthOfYear().toDouble() * (date.dayOfYear - 1)
        val eq = 229.18 * (0.000075 + 0.001868*cos(g) - 0.032077*sin(g) - 0.014615*cos(2*g) - 0.040849*sin(2*g))
        val dec = 0.006918 - 0.399912*cos(g) + 0.070257*sin(g) - 0.006758*cos(2*g) + 0.000907*sin(2*g) - 0.002697*cos(3*g) + 0.00148*sin(3*g)
        val lat = Math.toRadians(LAT)
        val noon = 720.0 - 4.0*LON - eq + 120.0
        fun ha(alt: Double): Double {
            val a = Math.toRadians(alt)
            val c = ((sin(a)-sin(lat)*sin(dec))/(cos(lat)*cos(dec))).coerceIn(-1.0,1.0)
            return Math.toDegrees(acos(c))*4.0
        }
        val fajr = noon - ha(-19.5)
        val dhuhr = noon
        val asrAlt = Math.toDegrees(atan(1.0/(1.0+tan(abs(lat-dec)))))
        val asr = noon + ha(asrAlt)
        val maghrib = noon + ha(-0.833)
        val isha = noon + ha(-17.5)
        fun f(x: Double): String { val m=((x.roundToInt()%1440)+1440)%1440; return "%02d:%02d".format(m/60,m%60) }
        return listOf("الفجر" to f(fajr + (offsets["الفجر"] ?: 0)), "الظهر" to f(dhuhr + (offsets["الظهر"] ?: 0)), "العصر" to f(asr + (offsets["العصر"] ?: 0)), "المغرب" to f(maghrib + (offsets["المغرب"] ?: 0)), "العشاء" to f(isha + (offsets["العشاء"] ?: 0)))
    }
}
