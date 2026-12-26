package design.tyncherov.uxtrainer.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import design.tyncherov.uxtrainer.core.data.TelegramSyncService
import design.tyncherov.uxtrainer.core.model.ProfessionCatalogItem
import design.tyncherov.uxtrainer.core.model.ProfessionId
import design.tyncherov.uxtrainer.ui.components.MoltiMascot
import design.tyncherov.uxtrainer.ui.components.MoltiMood
import design.tyncherov.uxtrainer.ui.components.WireframeSvgView
import design.tyncherov.uxtrainer.ui.state.AppUiState
import design.tyncherov.uxtrainer.ui.state.AppViewModel
import kotlinx.coroutines.delay

@Composable
fun ProfessionGrid(
    items: List<ProfessionCatalogItem>,
    selected: ProfessionId,
    lang: String,
    compact: Boolean = false,
    onSelect: (ProfessionId) -> Unit,
) {
    var soonNotice by remember { mutableStateOf<String?>(null) }
    val isEn = lang == "en"
    fun tr(ru: String, en: String) = if (isEn) en else ru

    LaunchedEffect(soonNotice) {
        if (soonNotice != null) {
            delay(2400L)
            soonNotice = null
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                row.forEach { item ->
                    val active = item.available && selected.code == item.id
                    Surface(
                        shape = RoundedCornerShape(if (compact) 14.dp else 16.dp),
                        color = if (active) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                        border = BorderStroke(
                            width = if (active) 2.dp else 1.dp,
                            color = if (active) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (item.available) 0.55f else 0.35f)
                            },
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .alpha(if (item.available) 1f else 0.65f)
                            .clip(RoundedCornerShape(if (compact) 14.dp else 16.dp))
                            .clickable {
                                if (item.available) {
                                    onSelect(ProfessionId.fromCode(item.id))
                                } else {
                                    val name = item.title(lang)
                                    soonNotice = tr(
                                        "«$name» скоро откроем! Сейчас доступны UX/UI и QA.",
                                        "\"$name\" is coming soon! UX/UI and QA are open now.",
                                    )
                                }
                            },
                    ) {
                        Column(
                            modifier = Modifier.padding(if (compact) 10.dp else 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(item.emoji, style = MaterialTheme.typography.titleMedium)
                                if (item.available) {
                                    if (active) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                } else {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    ) {
                                        Text(
                                            text = tr("Скоро", "Soon"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                            }
                            Text(
                                text = item.title(lang),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = item.subtitle(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        soonNotice?.let { msg ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }
    }
}

private enum class OnboardingLevel { BEGINNER, PRO }

@Composable
fun OnboardingScreen(
    ui: AppUiState,
    vm: AppViewModel,
) {
    var step by remember { mutableIntStateOf(0) }
    var selectedProfession by remember { mutableStateOf(ProfessionId.fromCode(ui.progress.profession)) }
    var level by remember { mutableStateOf(OnboardingLevel.BEGINNER) }

    // Beginner 10-sec scenario
    var microOpt by remember { mutableStateOf<Int?>(null) }

    // Pro 3-question trial
    var trialIndex by remember { mutableIntStateOf(0) }
    var trialPicked by remember { mutableStateOf<Int?>(null) }
    var trialCorrect by remember { mutableIntStateOf(0) }
    var trialDone by remember { mutableStateOf(false) }

    // Auth step
    var showTelegramField by remember { mutableStateOf(false) }
    var syncCode by remember { mutableStateOf("") }
    var authNotice by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val catalogItems = ui.fullContent?.professions?.takeIf { it.isNotEmpty() } ?: ProfessionCatalogItem.FALLBACK
    val trialIds = if (selectedProfession == ProfessionId.QA) {
        listOf("qaf-029", "qat-024", "qab-040")
    } else {
        listOf("h-003", "h-004", "l-001")
    }
    val trialQuestions = remember(ui.fullContent, selectedProfession) {
        val byId = ui.fullContent?.questions?.associateBy { it.id }.orEmpty()
        trialIds.mapNotNull { byId[it] }.filter { (it.options?.size ?: 0) >= 2 }
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .padding(horizontal = 18.dp, vertical = 12.dp),
        ) {
            // Top bar with dead-center progress dots
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (step > 0) {
                        IconButton(
                            onClick = {
                                if (step == 2) {
                                    microOpt = null
                                    trialPicked = null
                                    trialIndex = 0
                                    trialDone = false
                                }
                                step -= 1
                            },
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = ui.tr("Назад", "Back"))
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(4) { i ->
                        Box(
                            modifier = Modifier
                                .width(if (i == step) 24.dp else 8.dp)
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(
                                    if (i <= step) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceContainerHighest,
                                ),
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                    if (step == 0) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { step = 3 },
                        ) {
                            Text(
                                text = ui.tr("Войти", "Sign in"),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    } else if (step == 2) {
                        TextButton(onClick = { step = 3 }) {
                            Text(ui.tr("Пропустить", "Skip"))
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            when (step) {
                0 -> {
                    // Step 1: Profession choice
                    Column(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            MoltiMascot(mood = MoltiMood.HAPPY, size = 92.dp, interactive = true)
                            Text(
                                text = ui.tr("Привет! Я Мольти.\nЧто будем качать?", "Hi! I'm Molti.\nWhat will you master?"),
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = ui.tr(
                                    "Подстроим уроки, тесты и радар навыков. Сменить направление можно в профиле.",
                                    "We tailor lessons, quizzes, and your skill radar. Switch anytime in your profile.",
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                            ProfessionGrid(
                                items = catalogItems,
                                selected = selectedProfession,
                                lang = ui.lang,
                                onSelect = { selectedProfession = it },
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                        Button(
                            onClick = { step = 1 },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Text(ui.tr("Дальше", "Continue"))
                        }
                    }
                }

                1 -> {
                    // Step 2: Experience level + live Molti speech bubble
                    Column(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            MoltiMascot(
                                mood = if (level == OnboardingLevel.PRO) MoltiMood.FIRE else MoltiMood.IDLE,
                                size = 92.dp,
                                interactive = true,
                            )
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)),
                            ) {
                                Text(
                                    text = if (level == OnboardingLevel.BEGINNER) {
                                        ui.tr(
                                            "Без стресса! Покажу одну жизненную задачку без сложных слов.",
                                            "No stress! I'll show one everyday puzzle with zero jargon.",
                                        )
                                    } else {
                                        ui.tr(
                                            "Класс! Проверим глаз на 3 коротких рабочих кейсах.",
                                            "Nice! Let's test your eye on 3 short real-world cases.",
                                        )
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                )
                            }
                            Text(
                                text = ui.tr("С чего удобнее начать?", "Where should we start?"),
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = ui.tr(
                                    "Выбери темп: подстроим старт и маршрут под твой опыт.",
                                    "Pick your pace: we tailor the intro and route to your experience.",
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )

                            LevelPreviewCard(
                                active = level == OnboardingLevel.BEGINNER,
                                emoji = "🌱",
                                title = ui.tr("Начинаю с нуля", "Starting from scratch"),
                                tag = ui.tr("Для старта", "For starters"),
                                desc = ui.tr(
                                    "Разберём базу без сложных терминов: от первых схем до уверенной практики.",
                                    "Learn the fundamentals without jargon: from first diagrams to confident practice.",
                                ),
                                chips = if (ui.isEn) {
                                    listOf("🖼 Visual diagrams", "💡 Real-life examples", "🌱 Gentle start")
                                } else {
                                    listOf("🖼 Наглядные схемы", "💡 Примеры из жизни", "🌱 Мягкий старт")
                                },
                                onClick = { level = OnboardingLevel.BEGINNER },
                            )

                            LevelPreviewCard(
                                active = level == OnboardingLevel.PRO,
                                emoji = "🔥",
                                title = ui.tr("Уже в теме", "Already in the field"),
                                tag = ui.tr("Для практики", "For practice"),
                                desc = ui.tr(
                                    "Подсветим слепые зоны на радаре и потренируемся на рабочих кейсах.",
                                    "Spot blind spots on your radar and sharpen up on real workplace cases.",
                                ),
                                chips = if (ui.isEn) {
                                    listOf("⚡ 3 real cases", "🕸️ Skill radar", "🎯 Gap focus")
                                } else {
                                    listOf("⚡ 3 рабочих кейса", "🕸️ Радар навыков", "🎯 Фокус на пробелах")
                                },
                                onClick = { level = OnboardingLevel.PRO },
                            )
                        }
                        Button(
                            onClick = {
                                microOpt = null
                                trialIndex = 0
                                trialPicked = null
                                trialCorrect = 0
                                trialDone = false
                                step = 2
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Text(
                                if (level == OnboardingLevel.BEGINNER) {
                                    ui.tr("Попробовать за 10 секунд", "Try a 10-sec puzzle")
                                } else {
                                    ui.tr("Попробовать 3 вопроса", "Try 3 quick questions")
                                },
                            )
                        }
                    }
                }

                2 -> {
                    if (level == OnboardingLevel.BEGINNER) {
                        val isQA = selectedProfession == ProfessionId.QA
                        val title = if (isQA) {
                            ui.tr("Как лучше ответить коллеге?", "How would you reply first?")
                        } else {
                            ui.tr("Что сделает обычный человек?", "What does a regular person do?")
                        }
                        val options = if (isQA) {
                            listOf(
                                ui.tr("На каком экране и после какого клика это случилось?", "Which screen was it, and what did you tap before it broke?"),
                                ui.tr("Попробуй перезагрузить роутер и зайти позже", "Try rebooting your router and check again later"),
                            )
                        } else {
                            listOf(
                                ui.tr("Подумает, что зависло, и нажмёт ещё раз", "Thinks it froze and taps again"),
                                ui.tr("Спокойно подождёт пару минут без кликов", "Calmly waits a couple minutes without tapping"),
                            )
                        }
                        val answered = microOpt != null
                        val isRight = microOpt == 0

                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                MoltiMascot(
                                    mood = if (answered) MoltiMood.CELEBRATE else MoltiMood.HAPPY,
                                    size = 86.dp,
                                    interactive = true,
                                )
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                    textAlign = TextAlign.Center,
                                )
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.6f))
                                                .padding(horizontal = 14.dp, vertical = 9.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                if (isQA) ui.tr("Рабочий чат", "Team chat") else ui.tr("Заказ · 490 ₽", "Order · \$19"),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Text(
                                                if (isQA) "14:02" else ui.tr("Оплата", "Checkout"),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        if (isQA) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                verticalAlignment = Alignment.Bottom,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .clip(CircleShape)
                                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Text(
                                                        ui.tr("А", "A"),
                                                        color = MaterialTheme.colorScheme.primary,
                                                        fontWeight = FontWeight.Bold,
                                                    )
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(16.dp, 16.dp, 16.dp, 5.dp),
                                                    color = MaterialTheme.colorScheme.background,
                                                    modifier = Modifier.weight(1f),
                                                ) {
                                                    Column(modifier = Modifier.padding(12.dp)) {
                                                        Text(
                                                            ui.tr("Артём", "Alex"),
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                            color = MaterialTheme.colorScheme.primary,
                                                        )
                                                        Spacer(Modifier.height(2.dp))
                                                        Text(
                                                            ui.tr("Слушай, у меня сайт вообще не работает!!", "Hey, the site is completely broken for me!!"),
                                                            style = MaterialTheme.typography.bodyMedium,
                                                        )
                                                    }
                                                }
                                            }
                                        } else {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(18.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                                    modifier = Modifier.fillMaxWidth(),
                                                ) {
                                                    Text(
                                                        text = ui.tr("Оплатить", "Pay now"),
                                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier
                                                            .padding(vertical = 12.dp)
                                                            .alpha(0.7f),
                                                    )
                                                }
                                                Surface(
                                                    shape = CircleShape,
                                                    color = MaterialTheme.colorScheme.background,
                                                ) {
                                                    Text(
                                                        ui.tr("Нажато 5 сек назад · экран замер", "Tapped 5 sec ago · screen froze"),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                options.forEachIndexed { idx, opt ->
                                    val picked = microOpt == idx
                                    val right = idx == 0
                                    val badge = if (answered) {
                                        when {
                                            right -> "✓"
                                            picked -> "✕"
                                            else -> if (idx == 0) "A" else "B"
                                        }
                                    } else {
                                        if (idx == 0) "A" else "B"
                                    }
                                    val borderCol = when {
                                        answered && right -> Color(0xFF16A34A)
                                        answered && picked -> MaterialTheme.colorScheme.error
                                        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (answered && right) {
                                            Color(0xFF16A34A).copy(alpha = 0.12f)
                                        } else if (answered && picked) {
                                            MaterialTheme.colorScheme.error.copy(alpha = 0.10f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainer
                                        },
                                        border = BorderStroke(1.5.dp, borderCol),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .alpha(if (answered && !right && !picked) 0.45f else 1f)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable(enabled = !answered) { microOpt = idx },
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        when {
                                                            answered && right -> Color(0xFF16A34A)
                                                            answered && picked -> MaterialTheme.colorScheme.error
                                                            else -> MaterialTheme.colorScheme.surfaceContainerHighest
                                                        },
                                                    ),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    badge,
                                                    color = if (answered && (right || picked)) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                )
                                            }
                                            Text(opt, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                        }
                                    }
                                }

                                if (answered) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isRight) {
                                            Color(0xFF16A34A).copy(alpha = 0.12f)
                                        } else {
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(13.dp),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.Top,
                                        ) {
                                            Text(if (isRight) "✨" else "💡")
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(
                                                    text = if (isRight) {
                                                        if (isQA) ui.tr("Ты уже думаешь как QA-инженер!", "You already think like a QA engineer!")
                                                        else ui.tr("Ты уже думаешь как UX-дизайнер!", "You already think like a UX designer!")
                                                    } else {
                                                        if (isQA) ui.tr("Иногда спасает, но баг так не найти!", "Sometimes it helps, but it won't find the bug!")
                                                        else ui.tr("В жизни мало кто ждёт в тишине!", "Few people wait in silence!")
                                                    },
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                )
                                                Text(
                                                    text = if (isRight) {
                                                        if (isQA) ui.tr("Тестирование начинается не со сложных программ, а с умения спокойно уточнить факты.", "Testing starts not with complex tools, but with calmly gathering the facts.")
                                                        else ui.tr("Хороший интерфейс всегда подаёт сигнал, что всё идёт по плану.", "A good interface always signals that things are working.")
                                                    } else {
                                                        if (isQA) ui.tr("QA всегда начинает с простого: где нажали и что произошло.", "QA always starts simple: what was tapped and what happened.")
                                                        else ui.tr("Обычно люди жмут повторно и рискуют оплатить дважды. Хороший UX убирает эту тревогу.", "Most people tap again and risk paying twice. Good UX removes that anxiety.")
                                                    },
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }
                                    }
                                    Button(
                                        onClick = { step = 3 },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp),
                                        shape = RoundedCornerShape(14.dp),
                                    ) {
                                        Text(ui.tr("Сохранить прогресс", "Save my progress"))
                                    }
                                } else {
                                    Text(
                                        text = ui.tr("Выбери один из вариантов", "Pick one of the options"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                    )
                                }
                            }
                        }
                    } else {
                        // Pro 3-question warm-up
                        if (trialDone || trialIndex >= trialQuestions.size) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Spacer(Modifier.height(12.dp))
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    MoltiMascot(mood = MoltiMood.CELEBRATE, size = 112.dp, interactive = true)
                                    Text(
                                        ui.tr("Отлично! $trialCorrect из ${trialQuestions.size.coerceAtLeast(1)}", "Awesome! $trialCorrect of ${trialQuestions.size.coerceAtLeast(1)}"),
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                    )
                                    Text(
                                        ui.tr(
                                            "Короткие разборы, визуальные схемы и живая практика по 5 минут в день.",
                                            "Crisp explanations, visual diagrams, and 5 minutes of practice a day.",
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                                Button(
                                    onClick = { step = 3 },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    shape = RoundedCornerShape(14.dp),
                                ) {
                                    Text(ui.tr("Сохранить прогресс", "Save my progress"))
                                }
                            }
                        } else {
                            val q = trialQuestions[trialIndex]
                            val opts = q.options.orEmpty()
                            val answered = trialPicked != null
                            val right = trialPicked == q.correctIndex

                            Column(modifier = Modifier.fillMaxSize()) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                        ) {
                                            Text(
                                                ui.tr("Проба ${trialIndex + 1} из ${trialQuestions.size}", "Warm-up ${trialIndex + 1} of ${trialQuestions.size}"),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            )
                                        }
                                        MoltiMascot(
                                            mood = if (answered) (if (right) MoltiMood.HAPPY else MoltiMood.OOPS) else MoltiMood.IDLE,
                                            size = 54.dp,
                                        )
                                    }
                                    q.image?.let { key ->
                                        ui.illustrations[key]?.let { WireframeSvgView(asset = it) }
                                    }
                                    Text(q.text, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                    opts.forEachIndexed { idx, opt ->
                                        val isRightOpt = idx == q.correctIndex
                                        val isPicked = trialPicked == idx
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = when {
                                                answered && isRightOpt -> Color(0xFF16A34A).copy(alpha = 0.14f)
                                                answered && isPicked -> MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
                                                else -> MaterialTheme.colorScheme.surfaceContainer
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable(enabled = !answered) {
                                                    trialPicked = idx
                                                    if (isRightOpt) trialCorrect += 1
                                                },
                                        ) {
                                            Text(opt, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(14.dp))
                                        }
                                    }
                                    if (answered) {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (right) Color(0xFF16A34A).copy(alpha = 0.12f) else MaterialTheme.colorScheme.error.copy(alpha = 0.10f),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Text(
                                                    if (right) ui.tr("Верно!", "Nice!") else ui.tr("Хорошая попытка!", "Good try!"),
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                )
                                                Spacer(Modifier.height(2.dp))
                                                Text(q.summary, style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                    }
                                }
                                if (answered) {
                                    Button(
                                        onClick = {
                                            if (trialIndex + 1 < trialQuestions.size) {
                                                trialIndex += 1
                                                trialPicked = null
                                            } else {
                                                trialDone = true
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp),
                                        shape = RoundedCornerShape(14.dp),
                                    ) {
                                        Text(
                                            if (trialIndex + 1 < trialQuestions.size) ui.tr("Следующий вопрос", "Next question")
                                            else ui.tr("Посмотреть итог", "See result"),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    // Step 4: Save progress / Auth (Google + Telegram + Guest)
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            MoltiMascot(mood = MoltiMood.CELEBRATE, size = 92.dp, interactive = true)
                            Text(
                                text = ui.tr("Сохрани свой прогресс", "Save your progress"),
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            )
                            Text(
                                text = ui.tr(
                                    "Вход занимает 5 секунд. Никакого спама и лишних паролей.",
                                    "Sign in takes 5 seconds. No spam, no extra passwords.",
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    PerkRow("🔥", ui.tr("Серия дней и заморозки не сгорят", "Keep your streak and freezes safe"))
                                    PerkRow("🕸️", ui.tr("Радар навыков и пройденные уроки", "Skill radar and completed lessons"))
                                    PerkRow("📱", ui.tr("Перенос прогресса из Telegram и обратно", "Sync progress with Telegram anytime"))
                                }
                            }

                            if (showTelegramField && !ui.isTelegramLinked) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        TextButton(
                                            onClick = {
                                                runCatching {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(TelegramSyncService.BOT_LINK_URL)))
                                                }
                                            },
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(ui.tr("Получить код в боте", "Get code in bot"))
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            OutlinedTextField(
                                                value = syncCode,
                                                onValueChange = { v -> syncCode = v.filter { it.isDigit() }.take(6) },
                                                placeholder = { Text(ui.tr("6-значный код", "6-digit code")) },
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                modifier = Modifier.weight(1f),
                                            )
                                            Button(
                                                onClick = { vm.linkWithTelegram(syncCode) },
                                                enabled = syncCode.length == 6 && !ui.isSyncing,
                                            ) {
                                                Text(if (ui.isSyncing) "..." else ui.tr("Связать", "Link"))
                                            }
                                        }
                                        ui.syncError?.let {
                                            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }

                            if (ui.isTelegramLinked) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF16A34A))
                                    Text(ui.tr("Telegram подключён!", "Telegram linked!"), color = Color(0xFF16A34A), fontWeight = FontWeight.SemiBold)
                                }
                            }

                            authNotice?.let {
                                Text(
                                    it,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    authNotice = ui.tr(
                                        "Вход через Google подключится после настройки OAuth Client ID.",
                                        "Google Sign-In activates once OAuth Client IDs are configured.",
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF1F1F1F),
                                ),
                                border = BorderStroke(1.dp, Color(0x22000000)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                            ) {
                                Text("G", fontWeight = FontWeight.Black)
                                Spacer(Modifier.width(10.dp))
                                Text(ui.tr("Войти через Google", "Continue with Google"), fontWeight = FontWeight.SemiBold)
                            }

                            Button(
                                onClick = { showTelegramField = !showTelegramField },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF2AABEE),
                                    contentColor = Color.White,
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(10.dp))
                                Text(ui.tr("Войти через Telegram", "Continue with Telegram"), fontWeight = FontWeight.SemiBold)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                HorizontalDivider(modifier = Modifier.weight(1f))
                                Text(
                                    ui.tr("или", "or"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                HorizontalDivider(modifier = Modifier.weight(1f))
                            }

                            OutlinedButton(
                                onClick = {
                                    vm.completeOnboarding(
                                        name = "",
                                        avatarPreset = ui.progress.avatarPreset,
                                        customAvatarUri = ui.progress.customAvatarUri,
                                        dailyGoal = 5,
                                        profession = selectedProfession,
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                            ) {
                                Text(
                                    if (ui.isTelegramLinked) ui.tr("Перейти к тренировкам", "Start practicing")
                                    else ui.tr("Продолжить как Гость", "Continue as Guest"),
                                )
                            }

                            Text(
                                text = ui.tr(
                                    "В гостевом режиме прогресс хранится только на этом устройстве. Войти можно позже в профиле.",
                                    "Guest progress is saved on this device only. You can sign in later in your profile.",
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LevelPreviewCard(
    active: Boolean,
    emoji: String,
    title: String,
    tag: String,
    desc: String,
    chips: List<String>,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (active) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.09f)
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        border = BorderStroke(
            width = if (active) 2.dp else 1.dp,
            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = if (active) 0.18f else 0.10f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(emoji, style = MaterialTheme.typography.titleMedium)
                }
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    shape = CircleShape,
                    color = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainerHighest,
                ) {
                    Text(
                        tag,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                if (active) {
                    Icon(
                        Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Text(
                desc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                chips.forEach { chip ->
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.85f),
                    ) {
                        Text(
                            chip,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PerkRow(emoji: String, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(emoji, style = MaterialTheme.typography.bodySmall)
        }
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}
