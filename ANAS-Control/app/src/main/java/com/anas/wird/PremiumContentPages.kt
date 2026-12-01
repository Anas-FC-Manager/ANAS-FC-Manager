package com.anas.wird

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import kotlin.math.ceil

private val PremiumGold = Color(0xFFD6B879)

private data class HadithItem(val category: String, val text: String, val source: String)

private val expandedHadithLibrary = listOf(
    HadithItem("النية والإخلاص", "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى.", "صحيح البخاري 1 • صحيح مسلم 1907"),
    HadithItem("الأخلاق", "الدِّينُ النَّصِيحَةُ.", "صحيح مسلم 55"),
    HadithItem("الأخلاق", "مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الآخِرِ فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ.", "صحيح البخاري 6018 • صحيح مسلم 47"),
    HadithItem("الأخلاق", "لَا يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لِأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ.", "صحيح البخاري 13 • صحيح مسلم 45"),
    HadithItem("الأخلاق", "الْمُسْلِمُ مَنْ سَلِمَ الْمُسْلِمُونَ مِنْ لِسَانِهِ وَيَدِهِ.", "صحيح البخاري 10 • صحيح مسلم 40"),
    HadithItem("العمل الصالح", "مَنْ دَلَّ عَلَى خَيْرٍ فَلَهُ مِثْلُ أَجْرِ فَاعِلِهِ.", "صحيح مسلم 1893"),
    HadithItem("الطهارة", "الطُّهُورُ شَطْرُ الْإِيمَانِ.", "صحيح مسلم 223"),
    HadithItem("العبادة", "أَحَبُّ الأَعْمَالِ إِلَى اللَّهِ أَدْوَمُهَا وَإِنْ قَلَّ.", "صحيح البخاري 6464 • صحيح مسلم 783"),
    HadithItem("الصدقة", "الْكَلِمَةُ الطَّيِّبَةُ صَدَقَةٌ.", "صحيح البخاري 2989 • صحيح مسلم 1009"),
    HadithItem("الصدقة", "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ.", "جامع الترمذي 1956 • حسن"),
    HadithItem("الأخلاق", "لَا تَغْضَبْ.", "صحيح البخاري 6116"),
    HadithItem("الرحمة", "الرَّاحِمُونَ يَرْحَمُهُمُ الرَّحْمَنُ، ارْحَمُوا مَنْ فِي الأَرْضِ يَرْحَمْكُمْ مَنْ فِي السَّمَاءِ.", "جامع الترمذي 1924 • سنن أبي داود 4941"),
    HadithItem("الدعوة", "يَسِّرُوا وَلَا تُعَسِّرُوا، وَبَشِّرُوا وَلَا تُنَفِّرُوا.", "صحيح البخاري 69 • صحيح مسلم 1734"),
    HadithItem("العلم", "مَنْ سَلَكَ طَرِيقًا يَلْتَمِسُ فِيهِ عِلْمًا، سَهَّلَ اللَّهُ لَهُ بِهِ طَرِيقًا إِلَى الْجَنَّةِ.", "صحيح مسلم 2699"),
    HadithItem("الأخلاق", "إِنَّ اللَّهَ جَمِيلٌ يُحِبُّ الْجَمَالَ.", "صحيح مسلم 91"),
    HadithItem("الذكر", "كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي الْمِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَنِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ.", "صحيح البخاري 6406 • صحيح مسلم 2694"),
    HadithItem("الذكر", "مَثَلُ الَّذِي يَذْكُرُ رَبَّهُ وَالَّذِي لَا يَذْكُرُ رَبَّهُ مَثَلُ الْحَيِّ وَالْمَيِّتِ.", "صحيح البخاري 6407"),
    HadithItem("الأسرة", "خَيْرُكُمْ خَيْرُكُمْ لِأَهْلِهِ، وَأَنَا خَيْرُكُمْ لِأَهْلِي.", "جامع الترمذي 3895 • صحيح"),
    HadithItem("الرفق", "إِنَّ الرِّفْقَ لَا يَكُونُ فِي شَيْءٍ إِلَّا زَانَهُ، وَلَا يُنْزَعُ مِنْ شَيْءٍ إِلَّا شَانَهُ.", "صحيح مسلم 2594"),
    HadithItem("التوبة", "كُلُّ بَنِي آدَمَ خَطَّاءٌ، وَخَيْرُ الْخَطَّائِينَ التَّوَّابُونَ.", "جامع الترمذي 2499 • حسن"),
    HadithItem("العبادة", "إِنَّ اللَّهَ لَا يَنْظُرُ إِلَى صُوَرِكُمْ وَأَمْوَالِكُمْ، وَلَكِنْ يَنْظُرُ إِلَى قُلُوبِكُمْ وَأَعْمَالِكُمْ.", "صحيح مسلم 2564")
)

@Composable
internal fun HadithLibraryPage(card: Color, fg: Color, muted: Color) {
    var category by remember { mutableStateOf("الكل") }
    var query by remember { mutableStateOf("") }
    val categories = listOf("الكل", "النية والإخلاص", "الأخلاق", "العمل الصالح", "الطهارة", "العبادة", "الصدقة", "الرحمة", "الدعوة", "العلم", "الذكر", "الأسرة", "الرفق", "التوبة")
    val shown = expandedHadithLibrary.filter {
        (category == "الكل" || it.category == category) &&
            (query.isBlank() || it.text.contains(query) || it.category.contains(query))
    }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Column(Modifier.fillMaxWidth().background(card, RoundedCornerShape(24.dp)).padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("مكتبة الحديث النبوي", color = PremiumGold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("مختارات مرتبة حسب الموضوع، مع عزو كل حديث إلى مصدره.", color = muted)
                Text("${expandedHadithLibrary.size} حديثاً في هذه المكتبة", color = PremiumGold, fontSize = 12.sp)
            }
        }
        item {
            OutlinedTextField(query, { query = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("ابحث في الأحاديث") }, trailingIcon = { Icon(Icons.Rounded.Search, null) })
        }
        item {
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                items(categories) { c -> FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) }) }
            }
        }
        item { Text("النتائج • ${shown.size}", color = PremiumGold, fontWeight = FontWeight.Bold) }
        items(shown) { h ->
            Column(Modifier.fillMaxWidth().background(card, RoundedCornerShape(20.dp)).padding(18.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                Text(h.category, color = PremiumGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text(h.text, color = fg, fontSize = 20.sp, lineHeight = 36.sp, textAlign = TextAlign.Start)
                Divider(color = muted.copy(alpha = 0.25f))
                Text(h.source, color = muted, fontSize = 12.sp)
            }
        }
        item { Text("هذه مكتبة مختارات أولية. تُراجع الألفاظ والتخريجات قبل توسيعها، ولا تُنسب أي رواية بلا مصدر.", color = muted, fontSize = 11.sp) }
    }
}

@Composable
internal fun KhatmPlanPage(card: Color, fg: Color, muted: Color, prefs: android.content.SharedPreferences) {
    val todayEpoch = LocalDate.now().toEpochDay()
    var days by remember { mutableIntStateOf(prefs.getInt("khatm_days", 30).coerceIn(7, 60)) }
    var completed by remember { mutableIntStateOf(prefs.getInt("khatm_completed_pages", 0).coerceIn(0, 604)) }
    var startEpoch by remember { androidx.compose.runtime.mutableLongStateOf(prefs.getLong("khatm_start_epoch", todayEpoch)) }
    var todayCount by remember(todayEpoch) { mutableIntStateOf(prefs.getInt("khatm_today_$todayEpoch", 0)) }
    val dayNumber = ((todayEpoch - startEpoch).toInt() + 1).coerceIn(1, days)
    val base = 604 / days
    val extra = 604 % days
    val dailyTarget = base + if (dayNumber <= extra) 1 else 0
    val pagesBeforeToday = (dayNumber - 1) * base + minOf(dayNumber - 1, extra)
    val firstPage = pagesBeforeToday + 1
    val lastPage = pagesBeforeToday + dailyTarget
    val pagesPerDay = ceil(604.0 / days).toInt()
    val remaining = 604 - completed
    val progress = completed / 604f
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Column(Modifier.fillMaxWidth().background(card, RoundedCornerShape(26.dp)).padding(20.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("خطة ختم القرآن الكريم", color = PremiumGold, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Text("اختر المدة التي تناسب وقتك، وسنقسم صفحات المصحف الـ604 إلى ورد يومي واضح.", color = muted, lineHeight = 24.sp)
                Text("خطة مرنة بلا ضغط، ويمكنك تغيير المدة في أي وقت.", color = fg, fontSize = 12.sp)
            }
        }
        item {
            Column(Modifier.fillMaxWidth().background(card, RoundedCornerShape(20.dp)).padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("مدة الختم", color = fg, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    Text("$days يوماً", color = PremiumGold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
                Slider(value = days.toFloat(), onValueChange = { days = it.toInt().coerceIn(7, 60) }, onValueChangeFinished = {
                    prefs.edit().putInt("khatm_days", days).putLong("khatm_start_epoch", todayEpoch).apply()
                    startEpoch = todayEpoch
                    todayCount = 0
                    prefs.edit().putInt("khatm_today_$todayEpoch", 0).apply()
                }, valueRange = 7f..60f, steps = 52)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("7 أيام", color = muted, fontSize = 11.sp)
                    Text("30 يوماً", color = muted, fontSize = 11.sp)
                    Text("60 يوماً", color = muted, fontSize = 11.sp)
                }
                Text("وردك اليومي التقريبي", color = muted)
                Text("$pagesPerDay صفحة يومياً", color = PremiumGold, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            }
        }
        item {
            Column(Modifier.fillMaxWidth().background(card, RoundedCornerShape(20.dp)).padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("ورد اليوم • اليوم " + dayNumber + " من " + days, color = fg, fontWeight = FontWeight.Bold)
                Text("من الصفحة " + firstPage + " إلى الصفحة " + lastPage, color = PremiumGold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("أنجزت اليوم " + todayCount + " من " + dailyTarget + " صفحة", color = muted)
                LinearProgressIndicator(progress = { (todayCount.toFloat() / dailyTarget).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth(), color = PremiumGold)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        todayCount = (todayCount - 1).coerceAtLeast(0)
                        completed = (completed - 1).coerceAtLeast(0)
                        prefs.edit().putInt("khatm_today_$todayEpoch", todayCount).putInt("khatm_completed_pages", completed).apply()
                    }) { Text("− صفحة") }
                    Button(enabled = todayCount < dailyTarget && completed < 604, onClick = {
                        todayCount = (todayCount + 1).coerceAtMost(dailyTarget)
                        completed = (completed + 1).coerceAtMost(604)
                        prefs.edit().putInt("khatm_today_$todayEpoch", todayCount).putInt("khatm_completed_pages", completed).apply()
                    }) { Text("+ أتممت صفحة") }
                }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().background(card, RoundedCornerShape(20.dp)).padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("إنجاز الختمة", color = fg, fontWeight = FontWeight.Bold)
                Text("$completed من 604 صفحة", color = PremiumGold, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth(), color = PremiumGold)
                Text("المتبقي " + remaining + " صفحة • " + (progress * 100).toInt() + "٪", color = muted)
                TextButton(onClick = {
                    completed = 0
                    todayCount = 0
                    startEpoch = todayEpoch
                    prefs.edit().putInt("khatm_completed_pages", 0).putInt("khatm_today_$todayEpoch", 0).putLong("khatm_start_epoch", todayEpoch).apply()
                }) { Text("بدء سجل ختمة جديد") }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().background(card, RoundedCornerShape(20.dp)).padding(18.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("تقسيم الخطة", color = fg, fontWeight = FontWeight.Bold)
                Text("تُوزَّع الصفحات الـ604 بالتساوي قدر الإمكان، وتُضاف الصفحات الزائدة إلى الأيام الأولى حتى لا يبقى يوم أخير بحمل غير متوازن.", color = muted, lineHeight = 23.sp)
                Text("صفحتك التالية في المصحف: " + (completed + 1).coerceAtMost(604), color = PremiumGold, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun DailyHadithCard(card: Color, fg: Color, muted: Color) {
    val today = LocalDate.now(PRAYER_ZONE)
    val hadith = expandedHadithLibrary[today.dayOfYear % expandedHadithLibrary.size]
    Column(Modifier.fillMaxWidth().background(card, RoundedCornerShape(20.dp)).padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("حديث اليوم", color = PremiumGold, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text(hadith.category, color = muted, fontSize = 11.sp)
        }
        Text(hadith.text, color = fg, fontSize = 19.sp, lineHeight = 33.sp, textAlign = TextAlign.Start)
        Text(hadith.source, color = muted, fontSize = 11.sp)
    }
}
