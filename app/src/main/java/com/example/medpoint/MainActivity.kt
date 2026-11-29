package com.example.medpoint

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

val MedBlue = Color(0xFF0066FF)
val MedBlueDark = Color(0xFF0052CC)
val EmiasBlue = MedBlue
val EmiasBlueDark = MedBlueDark

data class AppPalette(
    val bg: Color,
    val card: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val skyLight: Color,
    val isDark: Boolean
)

val LightPalette = AppPalette(
    bg = Color(0xFFF3F5F8),
    card = Color.White,
    textPrimary = Color(0xFF111827),
    textSecondary = Color(0xFF6B7280),
    skyLight = Color(0xFFE6F0FF),
    isDark = false
)

val DarkPalette = AppPalette(
    bg = Color(0xFF0F172A),
    card = Color(0xFF1E293B),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFF94A3B8),
    skyLight = Color(0xFF1E3A8A),
    isDark = true
)

val LocalAppPalette = staticCompositionLocalOf { LightPalette }

data class DoctorInfo(
    val id: Int,
    val name: String,
    val specialty: String,
    val cabinet: String,
    val address: String,
    val datesCsv: String
)

data class AppointmentRecord(
    val id: Int,
    val doctorName: String,
    val specialty: String,
    val purpose: String,
    val date: String,
    val time: String,
    val cabinet: String,
    val address: String
)

data class ReferralRecord(
    val id: Int,
    val title: String,
    val fromDoctor: String,
    val validUntil: String,
    val targetSpecialty: String
)

data class QuickPurposeItem(
    val title: String,
    val iconRes: Int
)

data class MedDocumentItem(
    val id: Int,
    val categoryTitle: String,
    val title: String,
    val date: String,
    val doctorOrLab: String,
    val complaints: String,
    val anamnesis: String,
    val objectiveData: String,
    val diagnosis: String,
    val healthGroup: String,
    val recommendations: String
)

data class MedDocCategoryInfo(
    val title: String,
    val iconRes: Int,
    val isTopSingleCard: Boolean
)

data class UserAccount(
    val phone: String,
    val password: String,
    val fullName: String,
    val birthDate: String,
    val polisNumber: String,
    val snils: String,
    val email: String,
    val pinCode: String,
    val appointments: MutableList<AppointmentRecord>,
    val referrals: MutableList<ReferralRecord>,
    val medDocuments: MutableList<MedDocumentItem>
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                MedSphereApp()
            }
        }
    }
}

@Composable
fun MedSphereApp() {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = MedBlue.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    var selectedTheme by remember { mutableStateOf("Светлая") }
    val systemDark = isSystemInDarkTheme()
    val useDark = when (selectedTheme) {
        "Темная" -> true
        "Светлая" -> false
        else -> systemDark
    }
    val palette = if (useDark) DarkPalette else LightPalette

    val accounts = remember {
        mutableStateListOf(
            UserAccount(
                phone = "+7 (999) 123-45-67",
                password = "1234",
                fullName = "Иванов Александр",
                birthDate = "14.05.2007",
                polisNumber = "7700 0012 3456 7890",
                snils = "123-456-789 00",
                email = "alex.ivanov@medsfera.ru",
                pinCode = "",
                appointments = mutableStateListOf(
                    AppointmentRecord(
                        id = 1,
                        doctorName = "Соколова Анна Михайловна",
                        specialty = "Участковый врач",
                        purpose = "Плановый прием без жалоб",
                        date = "21 мая",
                        time = "10:30",
                        cabinet = "Каб. 312",
                        address = "ГП №209, ул. Раменки, д. 29"
                    )
                ),
                referrals = mutableStateListOf(
                    ReferralRecord(1, "Консультация специалиста", "Соколова А.М. (Терапевт)", "до 15 июня", "Хирург"),
                    ReferralRecord(2, "УЗИ брюшной полости", "Соколова А.М. (Терапевт)", "до 20 июня", "Участковый врач")
                ),
                medDocuments = mutableStateListOf(
                    MedDocumentItem(101, "Тесты на COVID-19", "ПЦР-тест РНК SARS-CoV-2", "14.11.2026", "Лаборатория №4", "Жалоб нет", "Контакт отрицает", "Температура 36.6 °C • SpO2: 99%", "Z11.5 Результат отрицательный", "I группа здоровья", "Карантин не требуется."),
                    MedDocumentItem(102, "Тесты на COVID-19", "Экспресс-тест на антиген SARS-CoV-2", "02.09.2026", "ГП №209, каб. 104", "Першение в горле", "Переохлаждение", "Температура 36.8 °C • АД 118/76", "J06.9 ОРВИ. COVID-19 отрицательный", "I группа здоровья", "Обильное теплое питье."),
                    MedDocumentItem(103, "Тесты на COVID-19", "ИФА исследование антител IgG", "18.04.2026", "Центральная КДЛ", "Жалоб нет", "Плановый контроль", "IgG: 148.5 BAU/мл", "Z01.7 Иммунитет сформирован", "I группа здоровья", "Повторный тест не требуется."),
                    MedDocumentItem(201, "Приёмы", "Осмотр врача-терапевта участкового (ДВН I этап)", "12.11.2026", "Соколова Анна Михайловна • ГП №209", "Активных жалоб не предъявляет.", "Хронические заболевания отрицает.", "Рост: 178 см • Вес: 72 кг • ИМТ: 22.7 • АД: 120/80 мм рт. ст. • ЧСС: 70 в мин.", "Z00.0 Практически здоров", "Группа здоровья: I", "Соблюдение режима дня и контроля АД."),
                    MedDocumentItem(202, "Приёмы", "Прием врача стоматолога-терапевта", "28.10.2026", "Кузнецов Артём Владимирович • СП №5", "Реакция на холодное (зуб 4.6).", "Беспокоит 5 дней.", "Глубокая кариозная полость зуба 4.6.", "K02.1 Кариес дентина", "Группа здоровья: I", "Установлена светоотверждаемая пломба. Осмотр раз в 6 месяцев."),
                    MedDocumentItem(203, "Приёмы", "Консультация врача-офтальмолога", "04.10.2026", "Белова Ольга Андреевна • ГП №209", "Усталость глаз за ПК.", "Носит очки.", "Visus OD 0.8 • OS 0.9 • ВГД в норме.", "H52.1 Миопия слабой степени", "Группа здоровья: I", "Перерывы при работе за компьютером каждые 40 минут."),
                    MedDocumentItem(301, "Анализы", "Общий (клинический) анализ крови", "05.11.2026", "Лаборатория ГП №209", "Плановое обследование", "Натощак", "Гемоглобин: 148 г/л • Лейкоциты: 6.2 × 10^9/л • СОЭ: 5 мм/ч", "Показатели в пределах нормы", "I группа здоровья", "Отклонений не выявлено."),
                    MedDocumentItem(302, "Анализы", "Биохимический анализ крови", "05.11.2026", "Лаборатория ГП №209", "Плановое обследование", "Натощак", "Глюкоза: 4.9 ммоль/л • Общий белок: 74 г/л • Креатинин: 78 мкмоль/л", "Биохимические показатели в норме", "I группа здоровья", "Консультация не требуется."),
                    MedDocumentItem(303, "Анализы", "Общий анализ мочи", "12.09.2026", "Лаборатория ГП №209", "Диспансеризация", "Утренняя порция", "Цвет соломенно-желтый • Плотность 1018 • Белок отр.", "Норма", "I группа здоровья", "Патологии не выявлено.")
                )
            )
        )
    }

    var currentAccountIndex by remember { mutableIntStateOf(0) }
    var isLoggedIn by remember { mutableStateOf(true) }
    var isPinUnlocked by remember { mutableStateOf(true) }

    val activeUser = accounts.elementAt(currentAccountIndex)

    var bottomTab by remember { mutableIntStateOf(0) }
    var currentScreen by remember { mutableStateOf("home") }

    var bookingTopTab by remember { mutableIntStateOf(0) }
    var selectedSpecialty by remember { mutableStateOf("") }
    var selectedPurpose by remember { mutableStateOf("") }
    var selectedDoctorId by remember { mutableIntStateOf(0) }
    var selectedDate by remember { mutableStateOf("") }
    var selectedTime by remember { mutableStateOf("") }
    var selectedMedCategory by remember { mutableStateOf("") }
    var selectedMedDocId by remember { mutableIntStateOf(0) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    val medCategories = listOf(
        MedDocCategoryInfo("Тесты на COVID-19", R.drawable.ic_covid, true),
        MedDocCategoryInfo("Приёмы", R.drawable.ic_stetho, false),
        MedDocCategoryInfo("Анализы", R.drawable.ic_lab, false),
        MedDocCategoryInfo("Исследования", R.drawable.ic_pulse, false),
        MedDocCategoryInfo("Госпитализации", R.drawable.ic_hospital, false),
        MedDocCategoryInfo("Выписки из стационаров", R.drawable.ic_bed, false),
        MedDocCategoryInfo("Вызовы скорой", R.drawable.ic_ambulance, false),
        MedDocCategoryInfo("Врачебные консилиумы", R.drawable.ic_group, false),
        MedDocCategoryInfo("Справки", R.drawable.ic_cert, false),
        MedDocCategoryInfo("Рецепты", R.drawable.ic_recipe, false),
        MedDocCategoryInfo("Вакцинация", R.drawable.ic_vaccine, false)
    )
    val allSpecialties = listOf(
        "Участковый врач",
        "Кабинет выдачи справок и направлений",
        "Хирург",
        "Офтальмолог",
        "Оториноларинголог",
        "Уролог",
        "Диспансеризация",
        "Дерматовенеролог",
        "Стоматолог-терапевт",
        "Психолог",
        "Стоматолог-хирург",
        "Зубной врач"
    )
    val allDoctors = remember {
        listOf(
            DoctorInfo(1, "Соколова Анна Михайловна", "Участковый врач", "Каб. 312", "ул. Раменки, 29", "30 ноя,1 дек,3 дек,4 дек"),
            DoctorInfo(2, "Петров Дмитрий Сергеевич", "Участковый врач", "Каб. 314", "ул. Раменки, 29", "1 дек,2 дек,5 дек"),
            DoctorInfo(3, "Иванова Елена Викторовна", "Кабинет выдачи справок и направлений", "Каб. 105", "ул. Раменки, 29", "30 ноя,1 дек,2 дек,3 дек,4 дек"),
            DoctorInfo(4, "Громов Алексей Игоревич", "Хирург", "Каб. 402", "ул. Раменки, 29", "1 дек,3 дек"),
            DoctorInfo(5, "Белова Ольга Андреевна", "Офтальмолог", "Каб. 210", "ул. Раменки, 29", "30 ноя,2 дек,4 дек"),
            DoctorInfo(6, "Захаров Максим Олегович", "Оториноларинголог", "Каб. 215", "ул. Раменки, 29", "1 дек,4 дек"),
            DoctorInfo(7, "Воронцов Илья Николаевич", "Уролог", "Каб. 410", "ул. Раменки, 29", "2 дек,5 дек"),
            DoctorInfo(8, "Кабинет профилактики №1", "Диспансеризация", "Каб. 112", "ул. Раменки, 29", "30 ноя,1 дек,2 дек,3 дек"),
            DoctorInfo(9, "Морозова Ксения Павловна", "Дерматовенеролог", "Каб. 18", "МНПЦДК, Ленинский пр-т, 17", "1 дек,3 дек"),
            DoctorInfo(10, "Кузнецов Артём Владимирович", "Стоматолог-терапевт", "Каб. 12", "СП №5, ул. Удальцова, 8", "30 ноя,2 дек"),
            DoctorInfo(11, "Лебедева Наталья Юрьевна", "Психолог", "Каб. 501", "ул. Раменки, 29", "1 дек,3 дек,5 дек"),
            DoctorInfo(12, "Орлов Денис Станиславович", "Стоматолог-хирург", "Каб. 14", "СП №5, ул. Удальцова, 8", "2 дек,4 дек"),
            DoctorInfo(13, "Тихонова Марина Сергеевна", "Зубной врач", "Каб. 10", "СП №5, ул. Удальцова, 8", "30 ноя,1 дек,3 дек")
        )
    }
    CompositionLocalProvider(LocalAppPalette provides palette) {
        val appStage = when {
            !isLoggedIn -> "auth"
            activeUser.pinCode.isNotEmpty() && !isPinUnlocked -> "pin"
            else -> "main"
        }
        AnimatedContent(
            targetState = appStage,
            transitionSpec = {
                fadeIn(animationSpec = tween(260)) togetherWith fadeOut(animationSpec = tween(200))
            },
            label = "stageTransition"
        ) { stage ->
            when (stage) {
                "auth" -> {
                    AuthScreen(
                        onLoginAttempt = { inputPhone, inputPass ->
                            val foundIndex = accounts.indexOfFirst {
                                it.phone.trim() == inputPhone.trim() && it.password == inputPass
                            }
                            if (foundIndex >= 0) {
                                currentAccountIndex = foundIndex
                                isLoggedIn = true
                                isPinUnlocked = accounts.elementAt(foundIndex).pinCode.isEmpty()
                                bottomTab = 0
                                currentScreen = "home"
                                true
                            } else {
                                false
                            }
                        },
                        onRegister = { newName, newPhone, newPass, newBirth ->
                            val generatedPolis = "7700 ${(1000..9999).random()} ${(1000..9999).random()} ${(1000..9999).random()}"
                            val newAccount = UserAccount(
                                phone = newPhone.trim(),
                                password = newPass,
                                fullName = newName.trim(),
                                birthDate = if (newBirth.isNotBlank()) newBirth.trim() else "01.01.2000",
                                polisNumber = generatedPolis,
                                snils = "${(100..999).random()}-${(100..999).random()}-${(100..999).random()} ${(10..99).random()}",
                                email = "patient@medsfera.ru",
                                pinCode = "",
                                appointments = mutableStateListOf(),
                                referrals = mutableStateListOf(),
                                medDocuments = mutableStateListOf()
                            )
                            accounts.add(newAccount)
                            currentAccountIndex = accounts.size - 1
                            isLoggedIn = true
                            isPinUnlocked = true
                            bottomTab = 0
                            currentScreen = "home"
                        }
                    )
                }
                "pin" -> {
                    PinLockScreen(
                        userName = activeUser.fullName,
                        expectedPin = activeUser.pinCode,
                        onUnlocked = { isPinUnlocked = true },
                        onLogout = {
                            isLoggedIn = false
                            isPinUnlocked = false
                        }
                    )
                }
                else -> {
                    val mainTabs = listOf("home", "medcard", "chats", "more")
                    val showBottomBar = currentScreen in mainTabs
                    Scaffold(
                        containerColor = palette.bg,
                        bottomBar = {
                            AnimatedVisibility(
                                visible = showBottomBar,
                                enter = expandVertically(animationSpec = tween(220)) + fadeIn(animationSpec = tween(220)),
                                exit = shrinkVertically(animationSpec = tween(200)) + fadeOut(animationSpec = tween(180))
                            ) {
                                NavigationBar(containerColor = palette.card, tonalElevation = 8.dp) {
                                    val navItems = listOf(
                                        Pair("Главный", R.drawable.ic_home),
                                        Pair("Медкарта", R.drawable.ic_doc),
                                        Pair("Чаты", R.drawable.ic_heart),
                                        Pair("Еще", R.drawable.ic_person)
                                    )
                                    navItems.forEachIndexed { index, pair ->
                                        NavigationBarItem(
                                            selected = bottomTab == index,
                                            onClick = {
                                                bottomTab = index
                                                currentScreen = when (index) {
                                                    0 -> "home"
                                                    1 -> "medcard"
                                                    2 -> "chats"
                                                    else -> "more"
                                                }
                                            },
                                            icon = {
                                                Icon(
                                                    painter = painterResource(id = pair.second),
                                                    contentDescription = pair.first,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            },
                                            label = { Text(pair.first, fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = MedBlue,
                                                selectedTextColor = MedBlue,
                                                unselectedIconColor = palette.textSecondary,
                                                unselectedTextColor = palette.textSecondary,
                                                indicatorColor = palette.skyLight
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    ) { padding ->
                        AnimatedContent(
                            targetState = currentScreen,
                            modifier = Modifier.padding(padding),
                            transitionSpec = {
                                if (initialState in mainTabs && targetState in mainTabs) {
                                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
                                } else if (targetState in mainTabs) {
                                    (fadeIn(animationSpec = tween(240)) + slideInHorizontally(animationSpec = tween(240)) { -it / 10 })
                                        .togetherWith(fadeOut(animationSpec = tween(200)) + slideOutHorizontally(animationSpec = tween(200)) { it / 10 })
                                } else {
                                    (fadeIn(animationSpec = tween(240)) + slideInHorizontally(animationSpec = tween(240)) { it / 10 })
                                        .togetherWith(fadeOut(animationSpec = tween(200)) + slideOutHorizontally(animationSpec = tween(200)) { -it / 10 })
                                }
                            },
                            label = "screenTransition"
                        ) { screen ->
                            when (screen) {
                                "home" -> {
                                    val nearestDateText = if (activeUser.appointments.isNotEmpty()) {
                                        "Ближайшая " + activeUser.appointments.first().date
                                    } else {
                                        "Нет активных записей"
                                    }
                                    HomeScreen(
                                        userFullName = activeUser.fullName,
                                        nearestDateSubtitle = nearestDateText,
                                        appointmentsCount = activeUser.appointments.size,
                                        referralsCount = activeUser.referrals.size,
                                        onOpenProfile = { currentScreen = "profile_data" },
                                        onPurposeClick = { purpose ->
                                            selectedPurpose = purpose
                                            selectedSpecialty = when (purpose) {
                                                "Оформление документов", "Выписка рецептов" -> "Кабинет выдачи справок и направлений"
                                                "Диспансеризация" -> "Диспансеризация"
                                                else -> "Участковый врач"
                                            }
                                            currentScreen = "select_doctor"
                                        },
                                        onBookButtonClick = {
                                            bookingTopTab = 0
                                            currentScreen = "booking_hub"
                                        },
                                        onNavigate = { target -> currentScreen = target }
                                    )
                                }
                                "polis_qr" -> PolisQrScreen(
                                    userFullName = activeUser.fullName,
                                    birthDate = activeUser.birthDate,
                                    polisNumber = activeUser.polisNumber,
                                    onBack = {
                                        currentScreen = when (bottomTab) {
                                            1 -> "medcard"
                                            3 -> "more"
                                            else -> "home"
                                        }
                                    }
                                )
                                "medcard" -> MedcardCategoriesScreen(
                                    userFullName = activeUser.fullName,
                                    categoriesCount = medCategories.size,
                                    getCategory = { idx -> medCategories.elementAt(idx) },
                                    getCategoryCount = { catTitle ->
                                        activeUser.medDocuments.count { it.categoryTitle == catTitle }
                                    },
                                    onOpenProfile = { currentScreen = "profile_data" },
                                    onOpenPolis = { currentScreen = "polis_qr" },
                                    onCategoryClick = { catTitle ->
                                        selectedMedCategory = catTitle
                                        currentScreen = "medcard_list"
                                    }
                                )
                                "medcard_list" -> {
                                    val docsInCategory = activeUser.medDocuments.filter { it.categoryTitle == selectedMedCategory }
                                    SimpleListScreen(
                                        title = selectedMedCategory,
                                        onBack = { currentScreen = "medcard" }
                                    ) {
                                        if (docsInCategory.isEmpty()) {
                                            InfoCardItem(
                                                title = "Записей в разделе «$selectedMedCategory» пока нет",
                                                subtitle = "Протоколы появятся здесь после посещения поликлиники"
                                            )
                                        } else {
                                            Text(
                                                text = "Всего документов: ${docsInCategory.size}",
                                                fontSize = 13.sp,
                                                color = palette.textSecondary,
                                                modifier = Modifier.padding(bottom = 12.dp)
                                            )
                                            for (i in 0 until docsInCategory.size) {
                                                val doc = docsInCategory.elementAt(i)
                                                Card(
                                                    shape = RoundedCornerShape(16.dp),
                                                    colors = CardDefaults.cardColors(containerColor = palette.card),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(bottom = 10.dp)
                                                        .clickable {
                                                            selectedMedDocId = doc.id
                                                            currentScreen = "medcard_protocol"
                                                        }
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        modifier = Modifier.padding(16.dp)
                                                    ) {
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(doc.date, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MedBlue)
                                                            Text(doc.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary, modifier = Modifier.padding(top = 4.dp))
                                                            Text(doc.doctorOrLab, fontSize = 13.sp, color = palette.textSecondary, modifier = Modifier.padding(top = 4.dp))
                                                        }
                                                        Text("›", fontSize = 24.sp, color = MedBlue)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                "medcard_protocol" -> {
                                    val doc = activeUser.medDocuments.firstOrNull { it.id == selectedMedDocId }
                                    if (doc != null) {
                                        MedProtocolDetailScreen(
                                            doc = doc,
                                            onBack = { currentScreen = "medcard_list" }
                                        )
                                    }
                                }
                                "booking_hub" -> BookingHubScreen(
                                    initialTab = bookingTopTab,
                                    referralsCount = activeUser.referrals.size,
                                    getReferral = { idx -> activeUser.referrals.elementAt(idx) },
                                    specialtiesCount = allSpecialties.size,
                                    getSpecialty = { idx -> allSpecialties.elementAt(idx) },
                                    onBack = { currentScreen = "home" },
                                    onPurposeChosen = { purpose ->
                                        selectedPurpose = purpose
                                        selectedSpecialty = when (purpose) {
                                            "Оформление документов", "Выписка рецептов" -> "Кабинет выдачи справок и направлений"
                                            "Диспансеризация" -> "Диспансеризация"
                                            "Запись к психологу" -> "Психолог"
                                            "Запись в Московский центр дерматовенерологии" -> "Дерматовенеролог"
                                            else -> "Участковый врач"
                                        }
                                        currentScreen = "select_doctor"
                                    },
                                    onSpecialtyChosen = { spec ->
                                        selectedSpecialty = spec
                                        currentScreen = "select_purpose"
                                    },
                                    onReferralChosen = { ref ->
                                        selectedSpecialty = ref.targetSpecialty
                                        selectedPurpose = "По направлению: ${ref.title}"
                                        currentScreen = "select_doctor"
                                    }
                                )
                                "select_purpose" -> SelectPurposeScreen(
                                    specialty = selectedSpecialty,
                                    onBack = { currentScreen = "booking_hub" },
                                    onPurposeSelected = { purpose ->
                                        selectedPurpose = purpose
                                        currentScreen = "select_doctor"
                                    }
                                )
                                "select_doctor" -> {
                                    val filteredDocs = allDoctors.filter { it.specialty == selectedSpecialty }
                                    SelectDoctorAndDateScreen(
                                        specialty = selectedSpecialty,
                                        purpose = selectedPurpose,
                                        doctorsCount = filteredDocs.size,
                                        getDoctor = { idx -> filteredDocs.elementAt(idx) },
                                        onBack = { currentScreen = "booking_hub" },
                                        onSlotSelected = { doc, date, time ->
                                            selectedDoctorId = doc.id
                                            selectedDate = date
                                            selectedTime = time
                                            currentScreen = "confirm_booking"
                                        }
                                    )
                                }
                                "confirm_booking" -> {
                                    val doc = allDoctors.firstOrNull { it.id == selectedDoctorId }
                                    if (doc != null) {
                                        ConfirmBookingScreen(
                                            doctor = doc,
                                            purpose = selectedPurpose,
                                            date = selectedDate,
                                            time = selectedTime,
                                            onBack = { currentScreen = "select_doctor" },
                                            onConfirm = {
                                                activeUser.appointments.add(
                                                    AppointmentRecord(
                                                        id = activeUser.appointments.size + 1,
                                                        doctorName = doc.name,
                                                        specialty = doc.specialty,
                                                        purpose = selectedPurpose,
                                                        date = selectedDate,
                                                        time = selectedTime,
                                                        cabinet = doc.cabinet,
                                                        address = doc.address
                                                    )
                                                )
                                                currentScreen = "my_appointments"
                                            }
                                        )
                                    }
                                }
                                "my_appointments" -> SimpleListScreen(
                                    title = "Мои записи",
                                    onBack = { currentScreen = "home" }
                                ) {
                                    if (activeUser.appointments.isEmpty()) {
                                        InfoCardItem("У вас пока нет активных записей", "Нажмите «Записаться» на главном экране, чтобы выбрать врача")
                                    } else {
                                        for (i in 0 until activeUser.appointments.size) {
                                            val app = activeUser.appointments.elementAt(i)
                                            Card(
                                                shape = RoundedCornerShape(16.dp),
                                                colors = CardDefaults.cardColors(containerColor = palette.card),
                                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                                            ) {
                                                Column(modifier = Modifier.padding(16.dp)) {
                                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                                        Text("${app.date} в ${app.time}", color = MedBlue, fontWeight = FontWeight.Bold)
                                                        Text(app.cabinet, color = palette.textSecondary, fontSize = 13.sp)
                                                    }
                                                    Text(app.doctorName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = palette.textPrimary, modifier = Modifier.padding(top = 6.dp))
                                                    Text("${app.specialty} • ${app.purpose}", color = palette.textSecondary, fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp))
                                                    Text(app.address, color = palette.textSecondary, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, bottom = 10.dp))
                                                    OutlinedButton(
                                                        onClick = { activeUser.appointments.remove(app) },
                                                        shape = RoundedCornerShape(10.dp),
                                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444)),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Text("Отменить запись")
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                "referrals" -> SimpleListScreen(title = "Направления", onBack = { currentScreen = "home" }) {
                                    if (activeUser.referrals.isEmpty()) {
                                        InfoCardItem("Активных направлений нет", "Направления от лечащего врача появятся здесь после приема")
                                    } else {
                                        activeUser.referrals.forEach { ref ->
                                            Card(
                                                shape = RoundedCornerShape(16.dp),
                                                colors = CardDefaults.cardColors(containerColor = palette.card),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(bottom = 12.dp)
                                                    .clickable {
                                                        selectedSpecialty = ref.targetSpecialty
                                                        selectedPurpose = "По направлению: ${ref.title}"
                                                        currentScreen = "select_doctor"
                                                    }
                                            ) {
                                                Column(modifier = Modifier.padding(16.dp)) {
                                                    Text(ref.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = palette.textPrimary)
                                                    Text("Выдал: ${ref.fromDoctor}", color = palette.textSecondary, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
                                                    Text("Действительно ${ref.validUntil} • Нажмите для записи", color = MedBlue, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 4.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                                "health_profile" -> SimpleListScreen(title = "Профиль здоровья", onBack = { currentScreen = "home" }) {
                                    InfoCardItem("Полис ОМС", "${activeUser.polisNumber} (Действителен • г. Москва)")
                                    InfoCardItem("Группа крови и резус", "A (II) Положительная Rh+")
                                    InfoCardItem("Рост / Вес", "178 см / 72 кг (ИМТ 22.7 — норма)")
                                    InfoCardItem("Аллергии", "Не выявлено")
                                }
                                "my_doctor" -> SimpleListScreen(title = "Мой участковый врач", onBack = { currentScreen = "home" }) {
                                    Card(
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = palette.card),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Text("Соколова Анна Михайловна", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = palette.textPrimary)
                                            Text("Врач-терапевт участковый • Участок №14", color = MedBlue, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
                                            HorizontalDivider(color = palette.bg, modifier = Modifier.padding(vertical = 12.dp))
                                            Text("Поликлиника: ГБУЗ ГП №209 ДЗМ", color = palette.textPrimary, fontSize = 14.sp)
                                            Text("Адрес: Москва, ул. Раменки, д. 29, каб. 312", color = palette.textSecondary, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
                                            Spacer(modifier = Modifier.height(16.dp))
                                            Button(
                                                onClick = {
                                                    selectedSpecialty = "Участковый врач"
                                                    selectedPurpose = "Плановый прием без жалоб"
                                                    currentScreen = "select_doctor"
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = MedBlue),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text("Записаться на прием", color = Color.White)
                                            }
                                        }
                                    }
                                }
                                "certificates" -> SimpleListScreen(title = "Заказ справок", onBack = { currentScreen = "home" }) {
                                    InfoCardItem("Справка 086/у (для учебы и работы)", "Заказать оформление у врача")
                                    InfoCardItem("Справка об отсутствии контактов", "Заказать онлайн за 1 рабочий день")
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = {
                                            selectedSpecialty = "Кабинет выдачи справок и направлений"
                                            selectedPurpose = "Оформление документов"
                                            currentScreen = "select_doctor"
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = MedBlue),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth().height(48.dp)
                                    ) {
                                        Text("Записаться за справкой", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                                "recipes" -> SimpleListScreen(title = "Рецепты", onBack = { currentScreen = "home" }) {
                                    InfoCardItem("Действующих электронных рецептов нет", "Для выписки рецепта запишитесь в кабинет выдачи справок и направлений")
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = {
                                            selectedSpecialty = "Кабинет выдачи справок и направлений"
                                            selectedPurpose = "Выписка рецептов"
                                            currentScreen = "select_doctor"
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = MedBlue),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth().height(48.dp)
                                    ) {
                                        Text("Записаться на выписку рецепта", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                                "chats" -> ChatsUnavailableScreen()
                                "more" -> MoreProfileScreen(
                                    userFullName = activeUser.fullName,
                                    polisNumber = activeUser.polisNumber,
                                    clinicPhone = "+7 (495) 539-30-00",
                                    currentTheme = selectedTheme,
                                    hasPin = activeUser.pinCode.isNotEmpty(),
                                    onOpenScreen = { target -> currentScreen = target },
                                    onThemeChange = { newTheme -> selectedTheme = newTheme },
                                    onLogoutClick = { showLogoutDialog = true }
                                )
                                "profile_data" -> SimpleListScreen(
                                    title = "Данные профиля",
                                    onBack = { currentScreen = if (bottomTab == 3) "more" else "home" }
                                ) {
                                    InfoCardItem("Фамилия и Имя", activeUser.fullName)
                                    InfoCardItem("Дата рождения", activeUser.birthDate)
                                    InfoCardItem("Контактный телефон", activeUser.phone)
                                    InfoCardItem("Электронная почта", activeUser.email)
                                    InfoCardItem("СНИЛС", activeUser.snils)
                                    InfoCardItem("Полис ОМС", activeUser.polisNumber)
                                }
                                "access_settings" -> InteractiveSwitchesScreen(
                                    title = "Доступ к записи и медкарте",
                                    firstLabel = "Доступ по полису ОМС",
                                    firstSub = "Разрешить запись и просмотр медкарты по номеру полиса",
                                    secondLabel = "Доступ для доверенных лиц",
                                    secondSub = "Просмотр талонов родственниками",
                                    onBack = { currentScreen = "more" }
                                )
                                "notifications_settings" -> InteractiveSwitchesScreen(
                                    title = "Уведомления",
                                    firstLabel = "Напоминания о приеме врача",
                                    firstSub = "За 24 часа и за 2 часа до начала приема",
                                    secondLabel = "Новые документы в медкарте",
                                    secondSub = "Сообщать о готовности анализов и протоколов",
                                    onBack = { currentScreen = "more" }
                                )
                                "login_settings" -> LoginSettingsScreen(
                                    currentPin = activeUser.pinCode,
                                    onSavePin = { newPin ->
                                        accounts[currentAccountIndex] = activeUser.copy(pinCode = newPin)
                                    },
                                    onBack = { currentScreen = "more" }
                                )
                                "data_sharing" -> InteractiveSwitchesScreen(
                                    title = "Настройки отправки данных",
                                    firstLabel = "Синхронизация показателей здоровья",
                                    firstSub = "Передача данных пульса и активности в карту",
                                    secondLabel = "Диагностика работы приложения",
                                    secondSub = "Отправка технических отчетов при сбоях",
                                    onBack = { currentScreen = "more" }
                                )
                                "support_chat" -> FeedbackFormScreen(
                                    title = "Написать в техподдержку",
                                    subtitle = "Опишите ваш вопрос. Единая справочная служба: +7 (495) 539-30-00",
                                    onBack = { currentScreen = "more" }
                                )
                                "suggest_idea" -> FeedbackFormScreen(
                                    title = "Предложить идею",
                                    subtitle = "Расскажите, какие функции стоит добавить в МедСфера",
                                    onBack = { currentScreen = "more" }
                                )
                                "about_app" -> SimpleListScreen(title = "О приложении", onBack = { currentScreen = "more" }) {
                                    InfoCardItem("МедСфера", "Версия 6.14.0")
                                    InfoCardItem("Назначение", "Единая медицинская информационно-аналитическая система")
                                    InfoCardItem("Служба поддержки", "+7 (495) 539-30-00")
                                }
                            }
                        }
                    }
                }
            }
        }
        if (showLogoutDialog) {
            AlertDialog(
                onDismissRequest = { showLogoutDialog = false },
                containerColor = palette.card,
                title = { Text("Выход из профиля", fontWeight = FontWeight.Bold, color = palette.textPrimary) },
                text = { Text("Вы действительно хотите выйти из учетной записи ${activeUser.fullName}? Весь прогресс профиля сохранится.", color = palette.textSecondary) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showLogoutDialog = false
                            isLoggedIn = false
                            isPinUnlocked = false
                        }
                    ) {
                        Text("Выйти", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showLogoutDialog = false }) {
                        Text("Отмена", color = MedBlue)
                    }
                }
            )
        }
    }
}
@Composable
fun AuthScreen(
    onLoginAttempt: (String, String) -> Boolean,
    onRegister: (String, String, String, String) -> Unit
) {
    val p = LocalAppPalette.current
    var isRegisterMode by remember { mutableStateOf(false) }

    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(p.bg)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MedBlue)
                .padding(horizontal = 24.dp, vertical = 32.dp)
        ) {
            Column {
                Text("МедСфера", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(
                    text = if (isRegisterMode) "Регистрация нового пациента" else "Вход в личный кабинет",
                    fontSize = 15.sp,
                    color = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = p.card),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (isRegisterMode) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Фамилия и Имя") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = birthDate,
                            onValueChange = { birthDate = it },
                            label = { Text("Дата рождения (ДД.ММ.ГГГГ)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Номер телефона") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Пароль") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (errorMsg.isNotEmpty()) {
                        Text(errorMsg, color = Color(0xFFEF4444), fontSize = 13.sp)
                    }

                    Button(
                        onClick = {
                            if (isRegisterMode) {
                                if (fullName.isBlank() || phone.isBlank() || password.isBlank()) {
                                    errorMsg = "Заполните все обязательные поля"
                                } else {
                                    errorMsg = ""
                                    onRegister(fullName, phone, password, birthDate)
                                }
                            } else {
                                val ok = onLoginAttempt(phone, password)
                                if (!ok) {
                                    errorMsg = "Неверный номер телефона или пароль"
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MedBlue),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text(
                            text = if (isRegisterMode) "Создать профиль" else "Войти",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    TextButton(
                        onClick = {
                            isRegisterMode = !isRegisterMode
                            errorMsg = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isRegisterMode) "Уже есть аккаунт? Войти" else "Нет аккаунта? Зарегистрироваться",
                            color = MedBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PinLockScreen(
    userName: String,
    expectedPin: String,
    onUnlocked: () -> Unit,
    onLogout: () -> Unit
) {
    val p = LocalAppPalette.current
    var enteredPin by remember { mutableStateOf("") }
    var wrongPin by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(p.bg)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(64.dp).clip(CircleShape).background(p.skyLight)
        ) {
            Icon(painter = painterResource(id = R.drawable.ic_person), contentDescription = null, tint = MedBlue, modifier = Modifier.size(32.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(userName, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = p.textPrimary)
        Text("Введите код-пароль для входа", fontSize = 14.sp, color = p.textSecondary, modifier = Modifier.padding(top = 4.dp, bottom = 20.dp))

        OutlinedTextField(
            value = enteredPin,
            onValueChange = {
                if (it.length <= 4) {
                    enteredPin = it
                    wrongPin = false
                    if (it == expectedPin) {
                        onUnlocked()
                    } else if (it.length == 4) {
                        wrongPin = true
                    }
                }
            },
            label = { Text("Код-пароль (4 цифры)") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        if (wrongPin) {
            Text("Неверный код-пароль", color = Color(0xFFEF4444), fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
        }

        Spacer(modifier = Modifier.height(20.dp))
        TextButton(onClick = onLogout) {
            Text("Выйти из профиля", color = MedBlue)
        }
    }
}

@Composable
fun ChatsUnavailableScreen() {
    val p = LocalAppPalette.current
    Column(modifier = Modifier.fillMaxSize().background(p.bg)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MedBlue)
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Text("Чаты", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = p.card),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(56.dp).clip(CircleShape).background(p.skyLight)
                    ) {
                        Icon(painter = painterResource(id = R.drawable.ic_heart), contentDescription = null, tint = MedBlue, modifier = Modifier.size(28.dp))
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Чаты пока недоступны",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = p.textPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Вы сможете пользоваться чатом, когда врач вам напишет",
                        fontSize = 14.sp,
                        color = p.textSecondary,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MoreProfileScreen(
    userFullName: String,
    polisNumber: String,
    clinicPhone: String,
    currentTheme: String,
    hasPin: Boolean,
    onOpenScreen: (String) -> Unit,
    onThemeChange: (String) -> Unit,
    onLogoutClick: () -> Unit
) {
    val p = LocalAppPalette.current
    var showThemeDialog by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MedBlue)
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Text("Еще", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = p.card),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenScreen("profile_data") }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(16.dp)
                ) {
                    val initials = userFullName.split(" ").take(2).joinToString("") { it.take(1).uppercase() }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(p.skyLight)
                    ) {
                        Text(
                            text = if (initials.isNotEmpty()) initials else "МС",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MedBlue
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(userFullName, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = p.textPrimary)
                        Text("Данные профиля", fontSize = 13.sp, color = MedBlue, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 2.dp))
                    }
                    Text("›", fontSize = 24.sp, color = p.textSecondary)
                }
            }
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = p.card),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    MenuRowItem(
                        iconRes = R.drawable.ic_doc,
                        title = "Полисы ОМС",
                        subtitle = polisNumber,
                        onClick = { onOpenScreen("polis_qr") }
                    )
                    HorizontalDivider(color = p.bg, modifier = Modifier.padding(horizontal = 16.dp))
                    MenuRowItem(
                        iconRes = R.drawable.ic_person,
                        title = "Доступ к записи и медкарте",
                        onClick = { onOpenScreen("access_settings") }
                    )
                }
            }
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = p.card),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    MenuRowItem(
                        iconRes = R.drawable.ic_calendar,
                        title = "Уведомления",
                        onClick = { onOpenScreen("notifications_settings") }
                    )
                    HorizontalDivider(color = p.bg, modifier = Modifier.padding(horizontal = 16.dp))
                    MenuRowItem(
                        iconRes = R.drawable.ic_qr,
                        title = "Настройки входа",
                        subtitle = if (hasPin) "Код-пароль включен" else "Без пароля",
                        onClick = { onOpenScreen("login_settings") }
                    )
                    HorizontalDivider(color = p.bg, modifier = Modifier.padding(horizontal = 16.dp))
                    MenuRowItem(
                        iconRes = R.drawable.ic_pulse,
                        title = "Настройки отправки данных",
                        onClick = { onOpenScreen("data_sharing") }
                    )
                    HorizontalDivider(color = p.bg, modifier = Modifier.padding(horizontal = 16.dp))
                    MenuRowItem(
                        iconRes = R.drawable.ic_stetho,
                        title = "Тема оформления",
                        subtitle = currentTheme,
                        onClick = { showThemeDialog = true }
                    )
                }
            }
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = p.card),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Телефон регистратуры поликлиники", fontSize = 12.sp, color = p.textSecondary)
                        Text(clinicPhone, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = p.textPrimary, modifier = Modifier.padding(top = 2.dp))
                    }
                    Surface(color = p.skyLight, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = "Справка 24/7",
                            color = MedBlue,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = p.card),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    MenuRowItem(
                        iconRes = R.drawable.ic_heart,
                        title = "Написать в техподдержку",
                        onClick = { onOpenScreen("support_chat") }
                    )
                    HorizontalDivider(color = p.bg, modifier = Modifier.padding(horizontal = 16.dp))
                    MenuRowItem(
                        iconRes = R.drawable.ic_cert,
                        title = "Предложить идею",
                        onClick = { onOpenScreen("suggest_idea") }
                    )
                    HorizontalDivider(color = p.bg, modifier = Modifier.padding(horizontal = 16.dp))
                    MenuRowItem(
                        iconRes = R.drawable.ic_doc,
                        title = "О приложении",
                        subtitle = "МедСфера • Версия 6.14.0",
                        onClick = { onOpenScreen("about_app") }
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onLogoutClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = p.card,
                    contentColor = Color(0xFFEF4444)
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text("Выйти из профиля", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
    if (showThemeDialog) {
        val themes = listOf("Светлая", "Темная", "Как в системе")
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            containerColor = p.card,
            title = { Text("Тема оформления", fontWeight = FontWeight.Bold, color = p.textPrimary) },
            text = {
                Column {
                    themes.forEach { themeOption ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onThemeChange(themeOption)
                                    showThemeDialog = false
                                }
                                .padding(vertical = 8.dp)
                        ) {
                            RadioButton(
                                selected = currentTheme == themeOption,
                                onClick = {
                                    onThemeChange(themeOption)
                                    showThemeDialog = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = MedBlue)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(themeOption, fontSize = 15.sp, color = p.textPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) {
                    Text("Закрыть", color = MedBlue)
                }
            }
        )
    }
}
@Composable
fun LoginSettingsScreen(
    currentPin: String,
    onSavePin: (String) -> Unit,
    onBack: () -> Unit
) {
    val p = LocalAppPalette.current
    var pinInput by remember { mutableStateOf(currentPin) }
    var savedNotice by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().background(p.bg)) {
        Box(modifier = Modifier.fillMaxWidth().background(MedBlue).padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "←",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.clickable { onBack() }.padding(end = 14.dp)
                )
                Text("Настройки входа", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = p.card),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Код-пароль для защиты входа", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = p.textPrimary)
                    Text("Если установить 4-значный код, приложение будет запрашивать его при каждом входе в профиль.", fontSize = 13.sp, color = p.textSecondary)
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 4) pinInput = it },
                        label = { Text("Новый PIN-код (4 цифры)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (pinInput.length == 4) {
                                onSavePin(pinInput)
                                savedNotice = "Код-пароль сохранен"
                            } else {
                                savedNotice = "Введите ровно 4 цифры"
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MedBlue),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Сохранить код-пароль", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    if (currentPin.isNotEmpty()) {
                        OutlinedButton(
                            onClick = {
                                pinInput = ""
                                onSavePin("")
                                savedNotice = "Код-пароль отключен"
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Отключить код-пароль", color = Color(0xFFEF4444))
                        }
                    }
                    if (savedNotice.isNotEmpty()) {
                        Text(savedNotice, color = Color(0xFF10B981), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}
@Composable
fun InteractiveSwitchesScreen(
    title: String,
    firstLabel: String,
    firstSub: String,
    secondLabel: String,
    secondSub: String,
    onBack: () -> Unit
) {
    val p = LocalAppPalette.current
    var switch1 by remember { mutableStateOf(true) }
    var switch2 by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxSize().background(p.bg)) {
        Box(modifier = Modifier.fillMaxWidth().background(MedBlue).padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "←",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.clickable { onBack() }.padding(end = 14.dp)
                )
                Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
        Column(modifier = Modifier.padding(16.dp)) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = p.card),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(firstLabel, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = p.textPrimary)
                            Text(firstSub, fontSize = 13.sp, color = p.textSecondary, modifier = Modifier.padding(top = 2.dp))
                        }
                        Switch(
                            checked = switch1,
                            onCheckedChange = { switch1 = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MedBlue)
                        )
                    }
                    HorizontalDivider(color = p.bg)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(secondLabel, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = p.textPrimary)
                            Text(secondSub, fontSize = 13.sp, color = p.textSecondary, modifier = Modifier.padding(top = 2.dp))
                        }
                        Switch(
                            checked = switch2,
                            onCheckedChange = { switch2 = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MedBlue)
                        )
                    }
                }
            }
        }
    }
}
@Composable
fun FeedbackFormScreen(
    title: String,
    subtitle: String,
    onBack: () -> Unit
) {
    val p = LocalAppPalette.current
    var text by remember { mutableStateOf("") }
    var sentMessage by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().background(p.bg)) {
        Box(modifier = Modifier.fillMaxWidth().background(MedBlue).padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "←",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.clickable { onBack() }.padding(end = 14.dp)
                )
                Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = p.card),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(subtitle, fontSize = 14.sp, color = p.textSecondary)
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        placeholder = { Text("Введите ваше сообщение...", color = p.textSecondary) },
                        modifier = Modifier.fillMaxWidth().height(130.dp),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Button(
                        onClick = {
                            if (text.isNotBlank()) {
                                sentMessage = text
                                text = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MedBlue),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Отправить", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
            if (sentMessage.isNotEmpty()) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = p.skyLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Сообщение отправлено", fontWeight = FontWeight.Bold, color = EmiasBlue, fontSize = 15.sp)
                        Text(
                            text = "Ваш текст: «$sentMessage». Ответ поступит в раздел уведомлений.",
                            color = p.textPrimary,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PolisQrScreen(
    userFullName: String,
    birthDate: String,
    polisNumber: String,
    onBack: () -> Unit
) {
    val p = LocalAppPalette.current
    Column(modifier = Modifier.fillMaxSize().background(p.bg)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(EmiasBlue)
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "←",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.clickable { onBack() }.padding(end = 14.dp)
                )
                Text("Мой полис ОМС", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = p.card),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "Единый полис ОМС",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = EmiasBlue
                    )
                    Text(
                        text = userFullName,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = p.textPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                    Text(
                        text = "Дата рождения: $birthDate",
                        fontSize = 13.sp,
                        color = p.textSecondary,
                        modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
                    )

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(210.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .padding(12.dp)
                    ) {
                        FakeQrCodeCanvas(modifier = Modifier.fillMaxSize())
                    }

                    Text(
                        text = "Покажите QR-код в инфомате поликлиники",
                        fontSize = 12.sp,
                        color = p.textSecondary,
                        modifier = Modifier.padding(top = 12.dp, bottom = 20.dp)
                    )

                    HorizontalDivider(color = p.bg)

                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DetailRow("Номер полиса ОМС", polisNumber)
                        DetailRow("Страховая медицинская организация", "АО «Страховая компания «СОГАЗ-Мед»")
                        DetailRow("Регион страхования", "г. Москва (Действителен бессрочно)")
                    }
                }
            }
        }
    }
}

@Composable
fun FakeQrCodeCanvas(modifier: Modifier = Modifier) {
    val matrix = listOf(
        "11111110101101111111",
        "10000010011001000001",
        "10111010110101011101",
        "10111010001101011101",
        "10111010101001011101",
        "10000010110101000001",
        "11111110101011111111",
        "00000000110100000000",
        "11011011011011010110",
        "01101001100101101001",
        "10110110101110110110",
        "01001101011001001101",
        "11101011100110111010",
        "00000000110101001011",
        "11111110101011010110",
        "10000010011100111001",
        "10111010110011001110",
        "10111010101101110011",
        "10000010010110011010",
        "11111110111010101101"
    )

    Canvas(modifier = modifier) {
        val rows = matrix.size
        val cellSize = size.width / rows
        for (r in 0 until rows) {
            val rowStr = matrix.elementAt(r)
            for (c in 0 until rowStr.length) {
                if (rowStr.elementAt(c) == '1') {
                    drawRect(
                        color = Color(0xFF111827),
                        topLeft = Offset(c * cellSize, r * cellSize),
                        size = Size(cellSize, cellSize)
                    )
                }
            }
        }
    }
}

@Composable
fun MedProtocolDetailScreen(
    doc: MedDocumentItem,
    onBack: () -> Unit
) {
    val p = LocalAppPalette.current
    Column(modifier = Modifier.fillMaxSize().background(p.bg)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(EmiasBlue)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "←",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.clickable { onBack() }.padding(end = 14.dp)
                )
                Column {
                    Text("Протокол документа", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(doc.date, fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f))
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = p.card),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Surface(color = p.skyLight, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = doc.categoryTitle,
                            color = EmiasBlue,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = doc.title,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = p.textPrimary,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                    Text(
                        text = "Специалист / Учреждение: ${doc.doctorOrLab}",
                        fontSize = 13.sp,
                        color = p.textSecondary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Text(
                        text = "Дата осмотра: ${doc.date}",
                        fontSize = 13.sp,
                        color = p.textSecondary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = p.card),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ProtocolFieldBlock("Жалобы", doc.complaints)
                    HorizontalDivider(color = p.bg)

                    ProtocolFieldBlock("Анамнез (по результатам анкетирования)", doc.anamnesis)
                    HorizontalDivider(color = p.bg)

                    ProtocolFieldBlock("Объективный статус и показатели", doc.objectiveData)
                    HorizontalDivider(color = p.bg)

                    ProtocolFieldBlock("Диагноз (МКБ-10)", doc.diagnosis, highlight = true)
                    HorizontalDivider(color = p.bg)

                    ProtocolFieldBlock("Группа здоровья и оценка рисков", doc.healthGroup)
                    HorizontalDivider(color = p.bg)
                    ProtocolFieldBlock("Рекомендации и назначения", doc.recommendations)
                }
            }
        }
    }
}
@Composable
fun ProtocolFieldBlock(label: String, content: String, highlight: Boolean = false) {
    val p = LocalAppPalette.current
    Column {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (highlight) EmiasBlue else p.textSecondary
        )
        Text(
            text = content,
            fontSize = 14.sp,
            fontWeight = if (highlight) FontWeight.SemiBold else FontWeight.Normal,
            color = p.textPrimary,
            lineHeight = 20.sp,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}
@Composable
fun MedcardCategoriesScreen(
    userFullName: String,
    categoriesCount: Int,
    getCategory: (Int) -> MedDocCategoryInfo,
    getCategoryCount: (String) -> Int,
    onOpenProfile: () -> Unit,
    onOpenPolis: () -> Unit,
    onCategoryClick: (String) -> Unit
) {
    val p = LocalAppPalette.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(EmiasBlue)
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onOpenProfile() }
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_person),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("$userFullName  ›", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Icon(
                    painter = painterResource(id = R.drawable.ic_qr),
                    contentDescription = "QR полиса",
                    tint = Color.White,
                    modifier = Modifier
                        .size(26.dp)
                        .clickable { onOpenPolis() }
                )
            }
        }
        Text(
            text = "Документы",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = p.textPrimary,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 12.dp)
        )
        for (i in 0 until categoriesCount) {
            val cat = getCategory(i)
            if (cat.isTopSingleCard) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = p.card),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    MedcardCategoryRow(
                        title = cat.title,
                        iconRes = cat.iconRes,
                        count = getCategoryCount(cat.title),
                        onClick = { onCategoryClick(cat.title) }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = p.card),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column {
                for (i in 0 until categoriesCount) {
                    val cat = getCategory(i)
                    if (!cat.isTopSingleCard) {
                        MedcardCategoryRow(
                            title = cat.title,
                            iconRes = cat.iconRes,
                            count = getCategoryCount(cat.title),
                            onClick = { onCategoryClick(cat.title) }
                        )
                        if (i < categoriesCount - 1) {
                            HorizontalDivider(
                                color = p.bg,
                                modifier = Modifier.padding(start = 56.dp, end = 16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun MedcardCategoryRow(
    title: String,
    iconRes: Int,
    count: Int,
    onClick: () -> Unit
) {
    val p = LocalAppPalette.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = title,
            tint = EmiasBlue,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = p.textPrimary,
            modifier = Modifier.weight(1f)
        )
        if (count > 0) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .defaultMinSize(minWidth = 26.dp, minHeight = 24.dp)
                    .clip(CircleShape)
                    .background(p.bg)
                    .padding(horizontal = 6.dp)
            ) {
                Text(
                    text = "$count",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = p.textSecondary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text("›", fontSize = 22.sp, color = p.textSecondary)
    }
}
@Composable
fun HomeScreen(
    userFullName: String,
    nearestDateSubtitle: String,
    appointmentsCount: Int,
    referralsCount: Int,
    onOpenProfile: () -> Unit,
    onPurposeClick: (String) -> Unit,
    onBookButtonClick: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val p = LocalAppPalette.current
    val quickPurposes = listOf(
        QuickPurposeItem("Вакцинация", R.drawable.ic_vaccine),
        QuickPurposeItem("Боль, плохое самочувствие", R.drawable.ic_heart),
        QuickPurposeItem("Плановый прием без жалоб", R.drawable.ic_person),
        QuickPurposeItem("Оформление документов", R.drawable.ic_cert),
        QuickPurposeItem("Выписка рецептов", R.drawable.ic_recipe),
        QuickPurposeItem("Диспансеризация", R.drawable.ic_calendar)
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(EmiasBlue)
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onOpenProfile() }
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_person),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("$userFullName  ›", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Icon(
                    painter = painterResource(id = R.drawable.ic_qr),
                    contentDescription = "QR полиса",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp).clickable { onNavigate("polis_qr") }
                )
            }
        }
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            ) {
                Text("Запись", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = p.textPrimary)
                Text(
                    text = "Все цели",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = EmiasBlue,
                    modifier = Modifier.clickable { onBookButtonClick() }
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 16.dp)
            ) {
                quickPurposes.forEach { item ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = p.card),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier
                            .width(124.dp)
                            .height(114.dp)
                            .clickable { onPurposeClick(item.title) }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize().padding(10.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(p.skyLight)
                            ) {
                                Icon(
                                    painter = painterResource(id = item.iconRes),
                                    contentDescription = null,
                                    tint = EmiasBlue,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = item.title,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = p.textPrimary,
                                textAlign = TextAlign.Center,
                                lineHeight = 15.sp,
                                maxLines = 3
                            )
                        }
                    }
                }
            }
            Button(
                onClick = onBookButtonClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmiasBlue),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Записаться", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = p.card),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Column {
                MenuRowItem(
                    iconRes = R.drawable.ic_calendar,
                    title = "Записи",
                    subtitle = nearestDateSubtitle,
                    badgeCount = appointmentsCount,
                    onClick = { onNavigate("my_appointments") }
                )
                HorizontalDivider(color = p.bg, modifier = Modifier.padding(horizontal = 16.dp))
                MenuRowItem(
                    iconRes = R.drawable.ic_doc,
                    title = "Направления",
                    badgeCount = referralsCount,
                    onClick = { onNavigate("referrals") }
                )
                HorizontalDivider(color = p.bg, modifier = Modifier.padding(horizontal = 16.dp))
                MenuRowItem(
                    iconRes = R.drawable.ic_heart,
                    title = "Профиль здоровья",
                    onClick = { onNavigate("health_profile") }
                )
                HorizontalDivider(color = p.bg, modifier = Modifier.padding(horizontal = 16.dp))
                MenuRowItem(
                    iconRes = R.drawable.ic_person,
                    title = "Мой участковый врач",
                    subtitle = "Соколова Анна Михайловна",
                    onClick = { onNavigate("my_doctor") }
                )
            }
        }
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
            Text("Документы и лекарства", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = p.textPrimary, modifier = Modifier.padding(bottom = 10.dp))
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = p.card),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    MenuRowItem(
                        iconRes = R.drawable.ic_cert,
                        title = "Заказ справок",
                        onClick = { onNavigate("certificates") }
                    )
                    HorizontalDivider(color = p.bg, modifier = Modifier.padding(horizontal = 16.dp))
                    MenuRowItem(
                        iconRes = R.drawable.ic_recipe,
                        title = "Рецепты",
                        onClick = { onNavigate("recipes") }
                    )
                }
            }
        }
    }
}
@Composable
fun MenuRowItem(
    iconRes: Int,
    title: String,
    subtitle: String? = null,
    badgeCount: Int? = null,
    onClick: () -> Unit
) {
    val p = LocalAppPalette.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(p.skyLight)
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = EmiasBlue,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary)
            if (subtitle != null) {
                Text(subtitle, fontSize = 13.sp, color = p.textSecondary)
            }
        }
        if (badgeCount != null && badgeCount > 0) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(p.bg)
            ) {
                Text("$badgeCount", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = p.textPrimary)
            }
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text("›", fontSize = 22.sp, color = p.textSecondary)
    }
}
@Composable
fun BookingHubScreen(
    initialTab: Int,
    referralsCount: Int,
    getReferral: (Int) -> ReferralRecord,
    specialtiesCount: Int,
    getSpecialty: (Int) -> String,
    onBack: () -> Unit,
    onPurposeChosen: (String) -> Unit,
    onSpecialtyChosen: (String) -> Unit,
    onReferralChosen: (ReferralRecord) -> Unit
) {
    val p = LocalAppPalette.current
    var topTab by remember { mutableIntStateOf(initialTab) }
    val tabs = listOf("Цель", "Направления", "Врач")
    val allPurposes = listOf(
        QuickPurposeItem("Вакцинация", R.drawable.ic_vaccine),
        QuickPurposeItem("Боль, плохое самочувствие", R.drawable.ic_heart),
        QuickPurposeItem("Плановый прием без жалоб", R.drawable.ic_person),
        QuickPurposeItem("Оформление документов", R.drawable.ic_cert),
        QuickPurposeItem("Выписка рецептов", R.drawable.ic_recipe),
        QuickPurposeItem("Диспансеризация", R.drawable.ic_calendar),
        QuickPurposeItem("Запись к психологу", R.drawable.ic_group),
        QuickPurposeItem("Запись в Московский центр дерматовенерологии", R.drawable.ic_hospital)
    )
    Column(modifier = Modifier.fillMaxSize().background(p.bg)) {
        Column(modifier = Modifier.fillMaxWidth().background(EmiasBlue)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text(
                    text = "←",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.clickable { onBack() }.padding(end = 14.dp)
                )
                Text("Запись на прием", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            TabRow(
                selectedTabIndex = topTab,
                containerColor = EmiasBlue,
                contentColor = Color.White,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions.elementAt(topTab)),
                        color = Color.White
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = topTab == index,
                        onClick = { topTab = index },
                        text = {
                            Text(
                                title,
                                fontWeight = if (topTab == index) FontWeight.Bold else FontWeight.Medium,
                                color = if (topTab == index) Color.White else Color.White.copy(alpha = 0.7f)
                            )
                        }
                    )
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (topTab) {
                0 -> {
                    Text("Цели обращения", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = p.textPrimary)
                    Text(
                        "Запись в поликлинику",
                        fontSize = 13.sp,
                        color = p.textSecondary,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    allPurposes.forEach { item ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = p.card),
                            modifier = Modifier.fillMaxWidth().clickable { onPurposeChosen(item.title) }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(p.skyLight)
                                ) {
                                    Icon(
                                        painter = painterResource(id = item.iconRes),
                                        contentDescription = null,
                                        tint = EmiasBlue,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(item.title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = p.textPrimary, modifier = Modifier.weight(1f))
                                Text("›", fontSize = 22.sp, color = EmiasBlue)
                            }
                        }
                    }
                }
                1 -> {
                    Text("Направления от врачей", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = p.textPrimary, modifier = Modifier.padding(bottom = 8.dp))
                    if (referralsCount == 0) {
                        InfoCardItem("Направлений пока нет", "Активные направления от лечащего врача появятся в этом разделе")
                    } else {
                        for (i in 0 until referralsCount) {
                            val ref = getReferral(i)
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = p.card),
                                modifier = Modifier.fillMaxWidth().clickable { onReferralChosen(ref) }
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(ref.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = p.textPrimary)
                                    Text("Направил: ${ref.fromDoctor}", fontSize = 13.sp, color = p.textSecondary, modifier = Modifier.padding(top = 4.dp))
                                    Text("Срок действия: ${ref.validUntil}", fontSize = 13.sp, color = EmiasBlue, modifier = Modifier.padding(top = 4.dp))
                                }
                            }
                        }
                    }
                }
                2 -> {
                    Text("Специальности", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = p.textPrimary, modifier = Modifier.padding(bottom = 8.dp))
                    for (i in 0 until specialtiesCount) {
                        val spec = getSpecialty(i)
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = p.card),
                            modifier = Modifier.fillMaxWidth().clickable { onSpecialtyChosen(spec) }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.size(36.dp).clip(CircleShape).background(p.skyLight)
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_person),
                                        contentDescription = null,
                                        tint = EmiasBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(spec, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = p.textPrimary, modifier = Modifier.weight(1f))
                                Text("›", fontSize = 22.sp, color = p.textSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun SelectPurposeScreen(
    specialty: String,
    onBack: () -> Unit,
    onPurposeSelected: (String) -> Unit
) {
    val p = LocalAppPalette.current
    val purposes = if (specialty == "Кабинет выдачи справок и направлений") {
        listOf(
            QuickPurposeItem("Оформление документов", R.drawable.ic_cert),
            QuickPurposeItem("Выписка рецептов", R.drawable.ic_recipe)
        )
    } else {
        listOf(
            QuickPurposeItem("Плохое самочувствие или боль", R.drawable.ic_heart),
            QuickPurposeItem("Плановый диспансерный прием без жалоб", R.drawable.ic_person),
            QuickPurposeItem("Оформление документов", R.drawable.ic_cert)
        )
    }
    Column(modifier = Modifier.fillMaxSize().background(p.bg)) {
        Box(modifier = Modifier.fillMaxWidth().background(EmiasBlue).padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "←",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.clickable { onBack() }.padding(end = 14.dp)
                )
                Column {
                    Text("Укажите цель приема", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(specialty, fontSize = 13.sp, color = Color.White.copy(alpha = 0.85f))
                }
            }
        }
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            purposes.forEach { item ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = p.card),
                    modifier = Modifier.fillMaxWidth().clickable { onPurposeSelected(item.title) }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(16.dp)) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(p.skyLight)
                        ) {
                            Icon(
                                painter = painterResource(id = item.iconRes),
                                contentDescription = null,
                                tint = EmiasBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(item.title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = p.textPrimary, modifier = Modifier.weight(1f))
                        Text("›", fontSize = 22.sp, color = EmiasBlue)
                    }
                }
            }
        }
    }
}
@Composable
fun SelectDoctorAndDateScreen(
    specialty: String,
    purpose: String,
    doctorsCount: Int,
    getDoctor: (Int) -> DoctorInfo,
    onBack: () -> Unit,
    onSlotSelected: (DoctorInfo, String, String) -> Unit
) {
    val p = LocalAppPalette.current
    var modeTab by remember { mutableIntStateOf(0) }
    var activeDate by remember { mutableStateOf("30 ноя") }
    val calendarDays = listOf(
        Pair("30 ноя", true),
        Pair("1 дек", true),
        Pair("2 дек", true),
        Pair("3 дек", true),
        Pair("4 дек", true),
        Pair("5 дек", true),
        Pair("6 дек", false),
        Pair("7 дек", false)
    )
    val timeSlots = listOf("09:00", "10:30", "12:15", "14:00", "16:30", "18:00")
    Column(modifier = Modifier.fillMaxSize().background(p.bg)) {
        Column(modifier = Modifier.fillMaxWidth().background(EmiasBlue)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text(
                    text = "←",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.clickable { onBack() }.padding(end = 14.dp)
                )
                Column {
                    Text(specialty, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(purpose, fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f))
                }
            }
            TabRow(
                selectedTabIndex = modeTab,
                containerColor = EmiasBlue,
                contentColor = Color.White,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions.elementAt(modeTab)),
                        color = Color.White
                    )
                }
            ) {
                Tab(
                    selected = modeTab == 0,
                    onClick = { modeTab = 0 },
                    text = {
                        Text(
                            "По ФИО",
                            fontWeight = FontWeight.Bold,
                            color = if (modeTab == 0) Color.White else Color.White.copy(alpha = 0.7f)
                        )
                    }
                )
                Tab(
                    selected = modeTab == 1,
                    onClick = { modeTab = 1 },
                    text = {
                        Text(
                            "По дате",
                            fontWeight = FontWeight.Bold,
                            color = if (modeTab == 1) Color.White else Color.White.copy(alpha = 0.7f)
                        )
                    }
                )
            }
        }
        if (modeTab == 1) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                calendarDays.forEach { dayPair ->
                    val day = dayPair.first
                    val isAvailable = dayPair.second
                    val isSelected = day == activeDate && isAvailable
                    val bgColor = when {
                        isSelected -> EmiasBlue
                        isAvailable -> p.card
                        else -> if (p.isDark) Color(0xFF334155) else Color(0xFFE5E7EB)
                    }
                    val txtColor = when {
                        isSelected -> Color.White
                        isAvailable -> p.textPrimary
                        else -> Color(0xFF9CA3AF)
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = bgColor,
                        modifier = Modifier.clickable(enabled = isAvailable) { activeDate = day }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(day, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = txtColor)
                            Text(
                                text = if (isAvailable) "Есть талоны" else "Нет записи",
                                fontSize = 10.sp,
                                color = if (isSelected) Color.White else txtColor
                            )
                        }
                    }
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            for (i in 0 until doctorsCount) {
                val doc = getDoctor(i)
                val docDates = doc.datesCsv.split(",")
                if (modeTab == 0 || docDates.contains(activeDate)) {
                    val displayDate = if (modeTab == 1) activeDate else docDates.first()
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = p.card),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(doc.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = p.textPrimary)
                            Text("${doc.address} • ${doc.cabinet}", fontSize = 13.sp, color = p.textSecondary, modifier = Modifier.padding(top = 2.dp))
                            Text("Дата приема: $displayDate", fontSize = 13.sp, color = EmiasBlue, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 6.dp, bottom = 10.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                            ) {
                                timeSlots.forEach { time ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = p.skyLight,
                                        modifier = Modifier.clickable { onSlotSelected(doc, displayDate, time) }
                                    ) {
                                        Text(
                                            text = time,
                                            color = if (p.isDark) Color.White else EmiasBlueDark,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun ConfirmBookingScreen(
    doctor: DoctorInfo,
    purpose: String,
    date: String,
    time: String,
    onBack: () -> Unit,
    onConfirm: () -> Unit
) {
    val p = LocalAppPalette.current
    Column(modifier = Modifier.fillMaxSize().background(p.bg)) {
        Box(modifier = Modifier.fillMaxWidth().background(EmiasBlue).padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "←",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.clickable { onBack() }.padding(end = 14.dp)
                )
                Text("Подтверждение записи", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
        Column(modifier = Modifier.padding(16.dp).weight(1f)) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = p.card),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Проверьте данные талона", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = p.textPrimary)
                    HorizontalDivider(color = p.bg)
                    DetailRow("Врач", doctor.name)
                    DetailRow("Специальность", doctor.specialty)
                    DetailRow("Цель обращения", purpose)
                    DetailRow("Дата и время", "$date в $time")
                    DetailRow("Кабинет", doctor.cabinet)
                    DetailRow("Поликлиника", doctor.address)
                }
            }
        }
        Button(
            onClick = onConfirm,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EmiasBlue),
            modifier = Modifier.fillMaxWidth().padding(16.dp).height(52.dp)
        ) {
            Text("Подтвердить запись", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}
@Composable
fun DetailRow(label: String, value: String) {
    val p = LocalAppPalette.current
    Column {
        Text(label, fontSize = 12.sp, color = p.textSecondary)
        Text(value, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = p.textPrimary, modifier = Modifier.padding(top = 2.dp))
    }
}
@Composable
fun SimpleListScreen(
    title: String,
    onBack: (() -> Unit)?,
    content: @Composable ColumnScope.() -> Unit
) {
    val p = LocalAppPalette.current
    Column(modifier = Modifier.fillMaxSize().background(p.bg)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(EmiasBlue)
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onBack != null) {
                    Text(
                        text = "←",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.clickable { onBack() }.padding(end = 14.dp)
                    )
                }
                Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            content = content
        )
    }
}
@Composable
fun InfoCardItem(title: String, subtitle: String) {
    val p = LocalAppPalette.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = p.card),
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = p.textPrimary)
            Text(subtitle, fontSize = 13.sp, color = p.textSecondary, modifier = Modifier.padding(top = 4.dp))
        }
    }
}
