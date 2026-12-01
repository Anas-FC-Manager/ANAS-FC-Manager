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
    HadithItem("العبادة", "إِنَّ اللَّهَ لَا يَنْظُرُ إِلَى صُوَرِكُمْ وَأَمْوَالِكُمْ، وَلَكِنْ يَنْظُرُ إِلَى قُلُوبِكُمْ وَأَعْمَالِكُمْ.", "صحيح مسلم 2564"),
    HadithItem("القرآن", "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ.", "صحيح البخاري 5027"),
    HadithItem("القرآن", "اقْرَؤُوا الْقُرْآنَ؛ فَإِنَّهُ يَأْتِي يَوْمَ الْقِيَامَةِ شَفِيعًا لِأَصْحَابِهِ.", "صحيح مسلم 804"),
    HadithItem("القرآن", "الْمَاهِرُ بِالْقُرْآنِ مَعَ السَّفَرَةِ الْكِرَامِ الْبَرَرَةِ، وَالَّذِي يَقْرَأُ الْقُرْآنَ وَيَتَتَعْتَعُ فِيهِ وَهُوَ عَلَيْهِ شَاقٌّ لَهُ أَجْرَانِ.", "صحيح البخاري 4937 • صحيح مسلم 798"),
    HadithItem("القرآن", "لَا حَسَدَ إِلَّا فِي اثْنَتَيْنِ: رَجُلٌ آتَاهُ اللَّهُ الْقُرْآنَ فَهُوَ يَقُومُ بِهِ آنَاءَ اللَّيْلِ وَآنَاءَ النَّهَارِ، وَرَجُلٌ آتَاهُ اللَّهُ مَالًا فَهُوَ يُنْفِقُهُ آنَاءَ اللَّيْلِ وَآنَاءَ النَّهَارِ.", "صحيح البخاري 5025 • صحيح مسلم 815"),
    HadithItem("القرآن", "إِنَّ اللَّهَ يَرْفَعُ بِهَذَا الْكِتَابِ أَقْوَامًا وَيَضَعُ بِهِ آخَرِينَ.", "صحيح مسلم 817"),
    HadithItem("العلم", "مَنْ يُرِدِ اللَّهُ بِهِ خَيْرًا يُفَقِّهْهُ فِي الدِّينِ.", "صحيح البخاري 71 • صحيح مسلم 1037"),
    HadithItem("العلم", "بَلِّغُوا عَنِّي وَلَوْ آيَةً.", "صحيح البخاري 3461"),
    HadithItem("العلم", "نَضَّرَ اللَّهُ امْرَأً سَمِعَ مِنَّا حَدِيثًا فَحَفِظَهُ حَتَّى يُبَلِّغَهُ.", "سنن أبي داود 3660 • جامع الترمذي 2656"),
    HadithItem("الفقه", "الْحَلَالُ بَيِّنٌ، وَالْحَرَامُ بَيِّنٌ، وَبَيْنَهُمَا مُشْتَبِهَاتٌ.", "صحيح البخاري 52 • صحيح مسلم 1599"),
    HadithItem("الفقه", "دَعْ مَا يَرِيبُكَ إِلَى مَا لَا يَرِيبُكَ.", "جامع الترمذي 2518 • سنن النسائي 5711"),
    HadithItem("الأخلاق", "الْبِرُّ حُسْنُ الْخُلُقِ.", "صحيح مسلم 2553"),
    HadithItem("الأخلاق", "لَا يَدْخُلُ الْجَنَّةَ نَمَّامٌ.", "صحيح البخاري 6056 • صحيح مسلم 105"),
    HadithItem("الأخلاق", "لَا يَدْخُلُ الْجَنَّةَ مَنْ كَانَ فِي قَلْبِهِ مِثْقَالُ ذَرَّةٍ مِنْ كِبْرٍ.", "صحيح مسلم 91"),
    HadithItem("الأخلاق", "الْكِبْرُ بَطَرُ الْحَقِّ وَغَمْطُ النَّاسِ.", "صحيح مسلم 91"),
    HadithItem("الأخلاق", "لَيْسَ الشَّدِيدُ بِالصُّرَعَةِ، إِنَّمَا الشَّدِيدُ الَّذِي يَمْلِكُ نَفْسَهُ عِنْدَ الْغَضَبِ.", "صحيح البخاري 6114 • صحيح مسلم 2609"),
    HadithItem("الأخلاق", "إِنَّ اللَّهَ كَتَبَ الْإِحْسَانَ عَلَى كُلِّ شَيْءٍ.", "صحيح مسلم 1955"),
    HadithItem("الأخلاق", "مِنْ حُسْنِ إِسْلَامِ الْمَرْءِ تَرْكُهُ مَا لَا يَعْنِيهِ.", "جامع الترمذي 2317 • حسن"),
    HadithItem("الأخلاق", "اتَّقِ اللَّهَ حَيْثُمَا كُنْتَ، وَأَتْبِعِ السَّيِّئَةَ الْحَسَنَةَ تَمْحُهَا، وَخَالِقِ النَّاسَ بِخُلُقٍ حَسَنٍ.", "جامع الترمذي 1987 • حسن"),
    HadithItem("الأخلاق", "إِيَّاكُمْ وَالظَّنَّ؛ فَإِنَّ الظَّنَّ أَكْذَبُ الْحَدِيثِ.", "صحيح البخاري 6064 • صحيح مسلم 2563"),
    HadithItem("الأخلاق", "لَا تَحَاسَدُوا، وَلَا تَنَاجَشُوا، وَلَا تَبَاغَضُوا، وَلَا تَدَابَرُوا، وَلَا يَبِعْ بَعْضُكُمْ عَلَى بَيْعِ بَعْضٍ.", "صحيح مسلم 2564"),
    HadithItem("الأخلاق", "الْمُؤْمِنُ لِلْمُؤْمِنِ كَالْبُنْيَانِ يَشُدُّ بَعْضُهُ بَعْضًا.", "صحيح البخاري 481 • صحيح مسلم 2585"),
    HadithItem("الأخلاق", "الْمَرْءُ مَعَ مَنْ أَحَبَّ.", "صحيح البخاري 6168 • صحيح مسلم 2640"),
    HadithItem("الأخلاق", "الْمَرْءُ عَلَى دِينِ خَلِيلِهِ، فَلْيَنْظُرْ أَحَدُكُمْ مَنْ يُخَالِلُ.", "سنن أبي داود 4833 • جامع الترمذي 2378"),
    HadithItem("الأخلاق", "الْحَيَاءُ لَا يَأْتِي إِلَّا بِخَيْرٍ.", "صحيح البخاري 6117 • صحيح مسلم 37"),
    HadithItem("الأسرة", "كُلُّكُمْ رَاعٍ وَكُلُّكُمْ مَسْئُولٌ عَنْ رَعِيَّتِهِ.", "صحيح البخاري 893 • صحيح مسلم 1829"),
    HadithItem("الأسرة", "لَيْسَ الْوَاصِلُ بِالْمُكَافِئِ، وَلَكِنِ الْوَاصِلُ الَّذِي إِذَا قُطِعَتْ رَحِمُهُ وَصَلَهَا.", "صحيح البخاري 5991"),
    HadithItem("الأسرة", "مَنْ أَحَبَّ أَنْ يُبْسَطَ لَهُ فِي رِزْقِهِ، وَيُنْسَأَ لَهُ فِي أَثَرِهِ، فَلْيَصِلْ رَحِمَهُ.", "صحيح البخاري 5986 • صحيح مسلم 2557"),
    HadithItem("الأسرة", "لَا يَدْخُلُ الْجَنَّةَ قَاطِعُ رَحِمٍ.", "صحيح البخاري 5984 • صحيح مسلم 2556"),
    HadithItem("الأسرة", "مَا زَالَ جِبْرِيلُ يُوصِينِي بِالْجَارِ حَتَّى ظَنَنْتُ أَنَّهُ سَيُوَرِّثُهُ.", "صحيح البخاري 6014 • صحيح مسلم 2624"),
    HadithItem("الأسرة", "مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الْآخِرِ فَلْيُكْرِمْ جَارَهُ.", "صحيح البخاري 6018 • صحيح مسلم 47"),
    HadithItem("الأسرة", "مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الْآخِرِ فَلْيُكْرِمْ ضَيْفَهُ.", "صحيح البخاري 6018 • صحيح مسلم 47"),
    HadithItem("الأسرة", "وَاللَّهِ لَا يُؤْمِنُ، وَاللَّهِ لَا يُؤْمِنُ، وَاللَّهِ لَا يُؤْمِنُ. قِيلَ: مَنْ يَا رَسُولَ اللَّهِ؟ قَالَ: الَّذِي لَا يَأْمَنُ جَارُهُ بَوَائِقَهُ.", "صحيح البخاري 6016"),
    HadithItem("الرحمة", "مَنْ لَا يَرْحَمُ لَا يُرْحَمُ.", "صحيح البخاري 5997 • صحيح مسلم 2318"),
    HadithItem("الرحمة", "مَنْ لَا يَرْحَمِ النَّاسَ لَا يَرْحَمْهُ اللَّهُ.", "صحيح البخاري 7376 • صحيح مسلم 2319"),
    HadithItem("الرحمة", "مَنْ لَا يَشْكُرِ النَّاسَ لَا يَشْكُرِ اللَّهَ.", "سنن أبي داود 4811 • جامع الترمذي 1954"),
    HadithItem("الرفق", "إِنَّ اللَّهَ رَفِيقٌ يُحِبُّ الرِّفْقَ فِي الْأَمْرِ كُلِّهِ.", "صحيح البخاري 6927 • صحيح مسلم 2593"),
    HadithItem("الرفق", "مَنْ يُحْرَمِ الرِّفْقَ يُحْرَمِ الْخَيْرَ.", "صحيح مسلم 2592"),
    HadithItem("الصحبة", "أَفْشُوا السَّلَامَ بَيْنَكُمْ.", "صحيح مسلم 54"),
    HadithItem("الصحبة", "لَا تَدْخُلُوا الْجَنَّةَ حَتَّى تُؤْمِنُوا، وَلَا تُؤْمِنُوا حَتَّى تَحَابُّوا.", "صحيح مسلم 54"),
    HadithItem("الصحبة", "لَا يَحِلُّ لِمُسْلِمٍ أَنْ يَهْجُرَ أَخَاهُ فَوْقَ ثَلَاثِ لَيَالٍ.", "صحيح البخاري 6077 • صحيح مسلم 2560"),
    HadithItem("الصحبة", "خَيْرُ الْأَصْحَابِ عِنْدَ اللَّهِ خَيْرُهُمْ لِصَاحِبِهِ.", "جامع الترمذي 1944 • حسن"),
    HadithItem("الصدقة", "كُلُّ مَعْرُوفٍ صَدَقَةٌ.", "صحيح البخاري 6021 • صحيح مسلم 1005"),
    HadithItem("الصدقة", "لَا تَحْقِرَنَّ مِنَ الْمَعْرُوفِ شَيْئًا، وَلَوْ أَنْ تَلْقَى أَخَاكَ بِوَجْهٍ طَلْقٍ.", "صحيح مسلم 2626"),
    HadithItem("الصدقة", "إِمَاطَةُ الْأَذَى عَنِ الطَّرِيقِ صَدَقَةٌ.", "صحيح مسلم 35"),
    HadithItem("الصدقة", "اتَّقُوا النَّارَ وَلَوْ بِشِقِّ تَمْرَةٍ.", "صحيح البخاري 1417 • صحيح مسلم 1016"),
    HadithItem("الصدقة", "الْيَدُ الْعُلْيَا خَيْرٌ مِنَ الْيَدِ السُّفْلَى.", "صحيح البخاري 1427 • صحيح مسلم 1033"),
    HadithItem("الصدقة", "مَا نَقَصَتْ صَدَقَةٌ مِنْ مَالٍ.", "صحيح مسلم 2588"),
    HadithItem("الصدقة", "السَّاعِي عَلَى الْأَرْمَلَةِ وَالْمِسْكِينِ كَالْمُجَاهِدِ فِي سَبِيلِ اللَّهِ.", "صحيح البخاري 5353 • صحيح مسلم 2982"),
    HadithItem("الصدقة", "أَنَا وَكَافِلُ الْيَتِيمِ فِي الْجَنَّةِ هَكَذَا.", "صحيح البخاري 6005"),
    HadithItem("الصلاة", "مَنْ بَنَى مَسْجِدًا لِلَّهِ بَنَى اللَّهُ لَهُ فِي الْجَنَّةِ مِثْلَهُ.", "صحيح البخاري 450 • صحيح مسلم 533"),
    HadithItem("الصلاة", "صَلَاةُ الْجَمَاعَةِ تَفْضُلُ صَلَاةَ الْفَذِّ بِسَبْعٍ وَعِشْرِينَ دَرَجَةً.", "صحيح البخاري 645 • صحيح مسلم 650"),
    HadithItem("الصلاة", "الصَّلَوَاتُ الْخَمْسُ، وَالْجُمُعَةُ إِلَى الْجُمُعَةِ، وَرَمَضَانُ إِلَى رَمَضَانَ، مُكَفِّرَاتٌ مَا بَيْنَهُنَّ إِذَا اجْتُنِبَتِ الْكَبَائِرُ.", "صحيح مسلم 233"),
    HadithItem("الصلاة", "أَحَبُّ الْأَعْمَالِ إِلَى اللَّهِ الصَّلَاةُ لِوَقْتِهَا.", "صحيح البخاري 527 • صحيح مسلم 85"),
    HadithItem("الصلاة", "بُنِيَ الْإِسْلَامُ عَلَى خَمْسٍ: شَهَادَةِ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَأَنَّ مُحَمَّدًا رَسُولُ اللَّهِ، وَإِقَامِ الصَّلَاةِ، وَإِيتَاءِ الزَّكَاةِ، وَالْحَجِّ، وَصَوْمِ رَمَضَانَ.", "صحيح البخاري 8 • صحيح مسلم 16"),
    HadithItem("الصلاة", "مَنْ صَلَّى الْبَرْدَيْنِ دَخَلَ الْجَنَّةَ.", "صحيح البخاري 574 • صحيح مسلم 635"),
    HadithItem("الصلاة", "لَنْ يَلِجَ النَّارَ أَحَدٌ صَلَّى قَبْلَ طُلُوعِ الشَّمْسِ وَقَبْلَ غُرُوبِهَا.", "صحيح مسلم 634"),
    HadithItem("الصلاة", "رَكْعَتَا الْفَجْرِ خَيْرٌ مِنَ الدُّنْيَا وَمَا فِيهَا.", "صحيح مسلم 725"),
    HadithItem("الصلاة", "إِذَا أُقِيمَتِ الصَّلَاةُ فَلَا صَلَاةَ إِلَّا الْمَكْتُوبَةُ.", "صحيح مسلم 710"),
    HadithItem("الصلاة", "اجْعَلُوا آخِرَ صَلَاتِكُمْ بِاللَّيْلِ وِتْرًا.", "صحيح البخاري 998 • صحيح مسلم 751"),
    HadithItem("الصلاة", "أَوْتِرُوا قَبْلَ أَنْ تُصْبِحُوا.", "صحيح مسلم 754"),
    HadithItem("العبادة", "مَنْ قَامَ رَمَضَانَ إِيمَانًا وَاحْتِسَابًا غُفِرَ لَهُ مَا تَقَدَّمَ مِنْ ذَنْبِهِ.", "صحيح البخاري 37 • صحيح مسلم 759"),
    HadithItem("العبادة", "مَنْ صَامَ رَمَضَانَ إِيمَانًا وَاحْتِسَابًا غُفِرَ لَهُ مَا تَقَدَّمَ مِنْ ذَنْبِهِ.", "صحيح البخاري 38 • صحيح مسلم 760"),
    HadithItem("العبادة", "الْعُمْرَةُ إِلَى الْعُمْرَةِ كَفَّارَةٌ لِمَا بَيْنَهُمَا.", "صحيح البخاري 1773 • صحيح مسلم 1349"),
    HadithItem("العبادة", "مَنْ حَجَّ فَلَمْ يَرْفُثْ وَلَمْ يَفْسُقْ رَجَعَ كَيَوْمِ وَلَدَتْهُ أُمُّهُ.", "صحيح البخاري 1521 • صحيح مسلم 1350"),
    HadithItem("العبادة", "إِنَّ فِي السَّحُورِ بَرَكَةً.", "صحيح البخاري 1923 • صحيح مسلم 1095"),
    HadithItem("العبادة", "تَسَحَّرُوا؛ فَإِنَّ فِي السَّحُورِ بَرَكَةً.", "صحيح البخاري 1923 • صحيح مسلم 1095"),
    HadithItem("العبادة", "إِذَا جَاءَ رَمَضَانُ فُتِّحَتْ أَبْوَابُ الْجَنَّةِ، وَغُلِّقَتْ أَبْوَابُ النَّارِ، وَصُفِّدَتِ الشَّيَاطِينُ.", "صحيح البخاري 1899 • صحيح مسلم 1079"),
    HadithItem("العبادة", "أَحَبُّ الصِّيَامِ إِلَى اللَّهِ صِيَامُ دَاوُدَ؛ كَانَ يَصُومُ يَوْمًا وَيُفْطِرُ يَوْمًا.", "صحيح البخاري 3420 • صحيح مسلم 1159"),
    HadithItem("الذكر", "لَا يَزَالُ لِسَانُكَ رَطْبًا مِنْ ذِكْرِ اللَّهِ.", "جامع الترمذي 3375 • حسن"),
    HadithItem("الذكر", "سَبَقَ الْمُفَرِّدُونَ. قَالُوا: وَمَا الْمُفَرِّدُونَ؟ قَالَ: الذَّاكِرُونَ اللَّهَ كَثِيرًا وَالذَّاكِرَاتُ.", "صحيح مسلم 2676"),
    HadithItem("الذكر", "أَحَبُّ الْكَلَامِ إِلَى اللَّهِ أَرْبَعٌ: سُبْحَانَ اللَّهِ، وَالْحَمْدُ لِلَّهِ، وَلَا إِلَهَ إِلَّا اللَّهُ، وَاللَّهُ أَكْبَرُ.", "صحيح مسلم 2137"),
    HadithItem("الذكر", "مَنْ قَالَ سُبْحَانَ اللَّهِ وَبِحَمْدِهِ فِي يَوْمٍ مِائَةَ مَرَّةٍ حُطَّتْ خَطَايَاهُ وَإِنْ كَانَتْ مِثْلَ زَبَدِ الْبَحْرِ.", "صحيح البخاري 6405 • صحيح مسلم 2691"),
    HadithItem("الذكر", "مَنْ قَالَ لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ فِي يَوْمٍ مِائَةَ مَرَّةٍ.", "صحيح البخاري 3293 • صحيح مسلم 2691"),
    HadithItem("الطهارة", "مَنْ تَوَضَّأَ فَأَحْسَنَ الْوُضُوءَ خَرَجَتْ خَطَايَاهُ مِنْ جَسَدِهِ.", "صحيح مسلم 245"),
    HadithItem("الطهارة", "إِذَا تَوَضَّأَ الْعَبْدُ الْمُسْلِمُ فَغَسَلَ وَجْهَهُ خَرَجَ مِنْ وَجْهِهِ كُلُّ خَطِيئَةٍ نَظَرَ إِلَيْهَا بِعَيْنَيْهِ.", "صحيح مسلم 244"),
    HadithItem("التوبة", "إِنَّ اللَّهَ يَقْبَلُ تَوْبَةَ الْعَبْدِ مَا لَمْ يُغَرْغِرْ.", "جامع الترمذي 3537 • حسن"),
    HadithItem("التوبة", "إِنَّ اللَّهَ تَجَاوَزَ لِأُمَّتِي عَمَّا حَدَّثَتْ بِهِ أَنْفُسَهَا مَا لَمْ تَعْمَلْ أَوْ تَتَكَلَّمْ.", "صحيح البخاري 5269 • صحيح مسلم 127"),
    HadithItem("الآخرة", "إِذَا مَاتَ الْإِنْسَانُ انْقَطَعَ عَنْهُ عَمَلُهُ إِلَّا مِنْ ثَلَاثَةٍ: إِلَّا مِنْ صَدَقَةٍ جَارِيَةٍ، أَوْ عِلْمٍ يُنْتَفَعُ بِهِ، أَوْ وَلَدٍ صَالِحٍ يَدْعُو لَهُ.", "صحيح مسلم 1631"),
    HadithItem("الآخرة", "يُتْبَعُ الْمَيِّتَ ثَلَاثَةٌ: أَهْلُهُ وَمَالُهُ وَعَمَلُهُ، فَيَرْجِعُ اثْنَانِ وَيَبْقَى وَاحِدٌ.", "صحيح البخاري 6514 • صحيح مسلم 2960"),
    HadithItem("الآخرة", "مَنْ سَرَّهُ أَنْ يُبْسَطَ لَهُ فِي رِزْقِهِ وَأَنْ يُنْسَأَ لَهُ فِي أَثَرِهِ فَلْيَصِلْ رَحِمَهُ.", "صحيح البخاري 5986"),
    HadithItem("المعاملات", "مَنْ غَشَّنَا فَلَيْسَ مِنَّا.", "صحيح مسلم 102"),
    HadithItem("المعاملات", "لَا ضَرَرَ وَلَا ضِرَارَ.", "سنن ابن ماجه 2340 • حسن"),
    HadithItem("المعاملات", "الْبَيِّعَانِ بِالْخِيَارِ مَا لَمْ يَتَفَرَّقَا، فَإِنْ صَدَقَا وَبَيَّنَا بُورِكَ لَهُمَا فِي بَيْعِهِمَا.", "صحيح البخاري 2079 • صحيح مسلم 1532"),
    HadithItem("المعاملات", "مَنْ أَخَذَ أَمْوَالَ النَّاسِ يُرِيدُ أَدَاءَهَا أَدَّى اللَّهُ عَنْهُ، وَمَنْ أَخَذَ يُرِيدُ إِتْلَافَهَا أَتْلَفَهُ اللَّهُ.", "صحيح البخاري 2387"),
    HadithItem("المعاملات", "مَطْلُ الْغَنِيِّ ظُلْمٌ.", "صحيح البخاري 2400 • صحيح مسلم 1564"),
    HadithItem("القرآن", "مَنْ قَرَأَ حَرْفًا مِنْ كِتَابِ اللَّهِ فَلَهُ بِهِ حَسَنَةٌ، وَالْحَسَنَةُ بِعَشْرِ أَمْثَالِهَا.", "جامع الترمذي 2910 • حسن صحيح"),
    HadithItem("الأخلاق", "إِنَّمَا بُعِثْتُ لِأُتَمِّمَ مَكَارِمَ الْأَخْلَاقِ.", "مسند أحمد 8952 • صححه بعض أهل العلم"),
    HadithItem("الأخلاق", "الْحَيَاءُ شُعْبَةٌ مِنَ الْإِيمَانِ.", "صحيح البخاري 9 • صحيح مسلم 35"),
    HadithItem("الأسرة", "خَيْرُكُمْ خَيْرُكُمْ لِأَهْلِهِ، وَأَنَا خَيْرُكُمْ لِأَهْلِي.", "جامع الترمذي 3895 • صحيح"),
    HadithItem("الآخرة", "مَنْ نَفَّسَ عَنْ مُؤْمِنٍ كُرْبَةً مِنْ كُرَبِ الدُّنْيَا نَفَّسَ اللَّهُ عَنْهُ كُرْبَةً مِنْ كُرَبِ يَوْمِ الْقِيَامَةِ.", "صحيح مسلم 2699"),
    HadithItem("العلم", "مَنْ سَلَكَ طَرِيقًا يَلْتَمِسُ فِيهِ عِلْمًا سَهَّلَ اللَّهُ لَهُ بِهِ طَرِيقًا إِلَى الْجَنَّةِ.", "صحيح مسلم 2699"),
    HadithItem("الصدقة", "مَنْ دَلَّ عَلَى خَيْرٍ فَلَهُ مِثْلُ أَجْرِ فَاعِلِهِ.", "صحيح مسلم 1893")
).distinctBy { it.text }

@Composable
internal fun HadithLibraryPage(card: Color, fg: Color, muted: Color) {
    var category by remember { mutableStateOf("الكل") }
    var query by remember { mutableStateOf("") }
    val categories = listOf("الكل") + expandedHadithLibrary.map { it.category }.distinct().sorted()
    val shown = expandedHadithLibrary.filter {
        (category == "الكل" || it.category == category) &&
            (query.isBlank() || it.text.contains(query) || it.category.contains(query) || it.source.contains(query))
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
