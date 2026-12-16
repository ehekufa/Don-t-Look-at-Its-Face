package ru.visualnovel.dontlook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { NovelApp() } }
}

private data class GameState(
    val scene: String = "start", val health: Int = 3, val light: Int = 3,
    val knife: Boolean = false, val trust: Int = 3, val time: Int = 5,
    val calledIlya: Boolean = false, val batteries: Boolean = false, val catInYard: Boolean = true
)
private data class Choice(val label: String, val result: String, val effect: String = "")
private data class Scene(val chapter: String, val title: String, val speaker: String, val text: String, val choices: List<Choice>, val mood: Int = 0)
private fun c(label: String, result: String, effect: String = "") = Choice(label, result, effect)

private fun scene(s: GameState): Scene {
    val ritualPossible = s.light > 0 && s.knife
    if (s.health <= 0) return Scene("КОНЦОВКА · ОБМОРОК", "Темнота", "КРИСТИНА", "Силы оставили меня. Последнее, что я услышала, — как Барсик отчаянно мяукнул в коридоре. Когда Илья добрался до дома, дверь была распахнута. Дом снова замолчал.", listOf(c("Начать сначала", "restart")), 3)
    if (s.time <= 0 && s.scene == "yard") return Scene("КОНЦОВКА · ТЕНЬ", "Выход закрыт", "КРИСТИНА", "Я слишком долго медлила. Слендермен уже стоял у ворот. Тень накрыла двор, и мой голос растворился в ночи. Илья опоздал.", listOf(c("Начать сначала", "restart")), 3)
    return when (s.scene) {
        "start" -> Scene("ПРОЛОГ · 03:00", "Кот знает больше", "КРИСТИНА", "Я проснулась от шипения Барсика. Кот стоял у двери спальни, шерсть дыбом. В коридоре мигал свет, а на стене вытягивалась слишком длинная тень. Я нащупала телефон.", listOf(c("Позвонить Илье", "kitchen", "Илья приедет через двадцать минут"), c("Выйти в коридор и проверить дом", "hall", "Здоровье −1")))
        "hall" -> Scene("ПРОЛОГ · КОРИДОР", "Не смотри", "КРИСТИНА", "В конце коридора стоял высокий силуэт. Я не подняла взгляд к его лицу — только отступила. Тень исчезла. Барсик мяукнул и потянул меня на кухню.", listOf(c("Идти за Барсиком", "kitchen", "Здоровье −1")), 1)
        "kitchen" -> Scene("ГЛАВА 1 · КУХНЯ", "Свет и железо", "КРИСТИНА", "В углу кухни стоял Слендермен. Он не двигался. На столе лежал фонарик, рядом — кухонный нож. Барсик замер и зашипел. Нельзя смотреть ему в лицо.", listOf(c("Включить свет и забрать фонарик с ножом", "living", "Всё найдено · кот спокоен"), c("В темноте схватить нож", "living", "Здоровье −1 · заряд фонарика −1"), c("Крикнуть на Барсика, чтобы отвлёк его", "living", "Кот потеряет доверие")), 2)
        "living" -> Scene("ГЛАВА 2 · ГОСТИНАЯ", "Помехи", "ИЛЬЯ · ПО ТЕЛЕФОНУ", "— Не смотри ему в лицо. Свет отпугивает, железо причиняет боль. Я уже еду.\n\nТелевизор включился сам. В помехах медленно проступила высокая фигура.", listOf(c("Посветить фонариком в телевизор", "mirror", "Заряд −1"), c("Пройти мимо, не обращая внимания", "mirror", "Здоровье −1"), c("Позвать Барсика и идти за ним", "mirror", "Время −1 · безопасный путь")), 2)
        "mirror" -> Scene("ГЛАВА 2 · КОРИДОР", "Отражение", "КРИСТИНА", "В зеркале за моей спиной стоял Слендермен. В настоящем коридоре никого не было. Я отвела взгляд и сжала нож. Стекло тихо звякнуло, будто кто-то провёл по нему ногтем.", listOf(c("Разбить зеркало ножом", "basement", "Шум · время −1"), c("Закрыть зеркало тканью", "basement", "Он приближается · время −1"), c("Не смотреть и быстро пройти", "basement", "Здоровье −1")), 1)
        "basement" -> Scene("ГЛАВА 3 · ПОДВАЛ", "Последний шанс", "ИЛЬЯ · ПО ТЕЛЕФОНУ", "— Я почти у ворот. В подвале могут быть батарейки, но там он сильнее. Решай сама.\n\nИз темноты тянет сыростью. Барсик нервно переминается у лестницы.", listOf(c("Спуститься за батарейками", "basement_encounter", "Риск · возможен дополнительный заряд"), c("Не задерживаться и бежать во двор", "yard", "Илья уже ждёт у машины")))
        "basement_encounter" -> Scene("ГЛАВА 3 · ПОДВАЛ", "За полками", "КРИСТИНА", "Между полками возник Слендермен. Барсик метнулся наверх. На нижней полке блеснул пакет батареек. До него — несколько шагов.", listOf(c("Бежать наверх", "yard", "Без батареек · Барсик наверху"), c("Посветить и крикнуть", "yard", "Фонарик разрядится · Барсик наверху"), c("Бросить нож в тень", "yard", "Нож потерян · Барсик наверху")), 3)
        "yard" -> {
            val choices = mutableListOf<Choice>()
            if (s.light > 0 && s.knife && s.trust >= 3 && !s.batteries) choices += c("Провести ритуал вместе с Ильёй", "secret", "Секретный путь")
            if (ritualPossible) {
                choices += c("Провести ритуал: трижды посветить и воткнуть нож в землю", "ritual", "Нужны фонарик и нож")
                choices += c("Сесть в машину и таранить ворота", "escape", "Побег")
            } else if (s.light == 0 && s.knife) {
                choices += c("Бежать к Илье", "ilya_hurt", "Илья может пострадать")
                choices += c("Бросить нож в Слендермена и бежать", "shadow", "Нож будет потерян")
            } else if (s.light == 0 && !s.knife) {
                choices += c("Позвать Барсика", if (s.trust > 0) "cat" else "shadow", "Помощь зависит от доверия кота")
                choices += c("Сдаться", "shadow", "Плохая концовка")
            } else {
                choices += c("Бежать к Илье", "ilya_hurt", "Последняя надежда")
                choices += c("Позвать Барсика", if (s.trust > 0) "cat" else "shadow", "Помощь зависит от доверия кота")
            }
            Scene("ГЛАВА 4 · ДВОР", "У ворот", "КРИСТИНА", "Машина стоит у ворот. Илья сигналит из своей машины. Перед закрытым выездом возвышается Слендермен. Барсик ${if (s.catInYard) "прижался к моим ногам" else "где-то остался в доме"}.\n\n${if (s.light > 0) "Фонарик ещё светит: ${s.light} заряд(а)." else "Фонарик погас."} ${if (s.knife) "Нож у меня." else "Ножа больше нет."}", choices, 3)
        }
        "ritual" -> Scene("ХОРОШАЯ КОНЦОВКА · РИТУАЛ", "Я тебя не вижу", "КРИСТИНА", "Трижды я направила свет в сторону сущности. «Я тебя не вижу». Нож вошёл в землю. Слендермен вздрогнул и растворился в темноте.\n\nИлья вышел из машины. Барсик мурлыкал у меня на руках. Дом снова выглядел обычным.", listOf(c("Начать сначала", "restart")), 0)
        "escape" -> Scene("НЕЙТРАЛЬНАЯ КОНЦОВКА · ПОБЕГ", "Дорога прочь", "КРИСТИНА", "Я прыгнула в машину и вдавила педаль газа. Барсик бросился на тень, и мы проскочили ворота. Илья ехал следом.\n\nМы живы. Но этот дом теперь принадлежит ему.", listOf(c("Начать сначала", "restart")), 0)
        "ilya_hurt" -> Scene("ПЛОХАЯ КОНЦОВКА · ИЛЬЯ РАНЕН", "На одну секунду позже", "КРИСТИНА", "Я бросилась к Илье. Он встретил меня с фонарём, но Слендермен успел ударить его. Мы спаслись, однако Илья оказался в больнице. Я не могу перестать думать, что могла сделать иначе.", listOf(c("Начать сначала", "restart")), 0)
        "shadow" -> Scene("ПЛОХАЯ КОНЦОВКА · ТЕНЬ", "Дом забрал своё", "КРИСТИНА", "Я попыталась бежать, но Слендермен схватил меня. Барсик оцарапал его и вырвался наружу. Когда Илья приехал, он увидел только открытую дверь.\n\nВ коридоре появилась новая тень.", listOf(c("Начать сначала", "restart")), 0)
        "cat" -> Scene("ШУТЛИВАЯ КОНЦОВКА · БАРСИК", "Древний защитник", "ИЛЬЯ", "Барсик шагнул вперёд и грозно мяукнул. Слендермен исчез. Илья достал из машины медаль и повесил её коту на ошейник.\n\nПотом мы пили чай на кухне. Барсик получил добавку.", listOf(c("Начать сначала", "restart")), 0)
        "secret" -> Scene("СЕКРЕТНАЯ КОНЦОВКА · ЧАСТОТА ИЛЬИ", "Я же говорил", "ИЛЬЯ", "Илья подключил ноутбук и включил запись странной частоты. Слендермен задрожал и растворился. Барсик получил медаль «За спасение хозяйки».\n\n— Я же говорил, что разбираюсь в сущностях, — сказал Илья. Потом мы пили чай.", listOf(c("Начать сначала", "restart")), 0)
        else -> scene(GameState())
    }
}

private val ink = Color(0xFFEDE8E2)
private val muted = Color(0xFFAAA39F)
private val red = Color(0xFFBB6C62)

@Composable private fun NovelApp() {
    var game by remember { mutableStateOf(GameState()) }
    var showMenu by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var history by remember { mutableStateOf(listOf<String>()) }
    val current = scene(game)
    val ending = game.scene in setOf("ritual", "escape", "ilya_hurt", "shadow", "cat", "secret") || game.health <= 0
    MaterialTheme(colorScheme = darkColorScheme(primary = red, background = Color(0xFF111112), surface = Color(0xFF1B1A1B))) {
        BoxWithConstraints(Modifier.fillMaxSize().background(Color(0xFF111112))) {
            val wide = maxWidth > 700.dp
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxWidth().height(maxHeight * if (wide) 0.46f else 0.35f).background(Brush.verticalGradient(listOf(Color(0xFF333236), Color(0xFF1B1A1D), Color(0xFF111112))))) {
                    Box(Modifier.fillMaxSize().background(Brush.radialGradient(listOf(Color(0x224B4544), Color.Transparent), radius = 650f)))
                    Row(Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(horizontal = if (wide) 40.dp else 18.dp, vertical = 15.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("НЕ СМОТРИТЕ ЕМУ В ЛИЦО", color = ink.copy(alpha = .8f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        TextButton(onClick = { showMenu = true }) { Icon(Icons.Rounded.Menu, null, tint = ink); Spacer(Modifier.width(5.dp)); Text("Меню", color = ink) }
                    }
                    Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (game.scene == "start" || game.scene == "hall") "🐈" else if (current.mood >= 2) "⋰" else "", fontSize = if (current.mood >= 2) 92.sp else 56.sp, color = Color(0x44FFFFFF))
                        Spacer(Modifier.height(8.dp)); Text(if (ending) "ИСТОРИЯ · ФИНАЛ" else "ДОМ КРИСТИНЫ · НОЧЬ", color = muted.copy(alpha = .8f), fontSize = 10.sp, letterSpacing = 3.sp)
                    }
                    Text("●  ●  ●  ●", Modifier.align(Alignment.BottomCenter).padding(bottom = 13.dp), color = red.copy(alpha = .8f), fontSize = 9.sp, letterSpacing = 4.sp)
                }
                Column(Modifier.fillMaxWidth().weight(1f).background(Color(0xFF171718)).verticalScroll(rememberScrollState()).padding(horizontal = if (wide) 32.dp else 18.dp).padding(top = 13.dp, bottom = 12.dp).widthIn(max = 820.dp).align(Alignment.CenterHorizontally)) {
                    if (!ending) StatusBar(game)
                    Spacer(Modifier.height(12.dp))
                    Text(current.chapter, color = red, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Spacer(Modifier.height(4.dp)); Text(current.title, color = ink, fontSize = if (wide) 23.sp else 20.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(11.dp))
                    Surface(color = Color(0xFF292829), shape = RoundedCornerShape(topStart = 4.dp, topEnd = 12.dp, bottomEnd = 12.dp, bottomStart = 12.dp)) {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 13.dp)) {
                            Text(current.speaker, color = if (current.speaker.contains("ИЛЬЯ")) Color(0xFF8EA2B0) else red, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                            Spacer(Modifier.height(7.dp)); Text(current.text, color = ink.copy(alpha = .94f), fontSize = if (wide) 15.sp else 13.sp, lineHeight = 21.sp)
                        }
                    }
                    Spacer(Modifier.height(11.dp))
                    current.choices.forEachIndexed { i, choice ->
                        Surface(onClick = {
                            if (choice.result == "restart") { game = GameState(); history = emptyList() }
                            else {
                                history = history + "${current.speaker}: ${current.text}"
                                val next = when (game.scene) {
                                    "start" -> if (i == 0) game.copy(scene = "kitchen", calledIlya = true) else game.copy(scene = "hall", health = game.health - 1)
                                    "hall" -> game.copy(scene = "kitchen")
                                    "kitchen" -> when (i) {
                                        0 -> game.copy(scene = "living", knife = true)
                                        1 -> game.copy(scene = "living", knife = true, health = game.health - 1, light = (game.light - 1).coerceAtLeast(0))
                                        else -> game.copy(scene = "living", knife = true, trust = (game.trust - 1).coerceAtLeast(0))
                                    }
                                    "living" -> when (i) {
                                        0 -> game.copy(scene = "mirror", light = (game.light - 1).coerceAtLeast(0))
                                        1 -> game.copy(scene = "mirror", health = game.health - 1)
                                        else -> game.copy(scene = "mirror", time = (game.time - 1).coerceAtLeast(0))
                                    }
                                    "mirror" -> when (i) {
                                        0, 1 -> game.copy(scene = "basement", time = (game.time - 1).coerceAtLeast(0))
                                        else -> game.copy(scene = "basement", health = game.health - 1)
                                    }
                                    "basement" -> if (i == 0) game.copy(scene = "basement_encounter") else game.copy(scene = "yard")
                                    "basement_encounter" -> when (i) {
                                        0 -> game.copy(scene = "yard", catInYard = false)
                                        1 -> game.copy(scene = "yard", light = 0, catInYard = false)
                                        else -> game.copy(scene = "yard", knife = false, catInYard = false)
                                    }
                                    "yard" -> game.copy(scene = choice.result)
                                    else -> game.copy(scene = choice.result)
                                }
                                game = if (next.scene == "yard" && next.batteries) next.copy(light = (next.light + 2).coerceAtMost(5)) else next
                            }
                        }, color = if (i == 0) Color(0xFF302C2D) else Color(0xFF222122), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 7.dp).border(1.dp, if (i == 0) Color(0x44BB6C62) else Color(0x22FFFFFF), RoundedCornerShape(8.dp))) {
                            Row(Modifier.padding(horizontal = 13.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(if (i == 0) "✦" else "›", color = red, fontSize = 16.sp, modifier = Modifier.width(24.dp))
                                Text(choice.label, Modifier.weight(1f), color = ink, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text("›", color = muted, fontSize = 18.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    TextButton(onClick = { showHistory = !showHistory }, contentPadding = PaddingValues(0.dp)) { Text(if (showHistory) "Скрыть историю" else "История диалогов", color = muted, fontSize = 11.sp) }
                    if (showHistory) Text(history.takeLast(5).joinToString("\n\n"), color = muted, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
            if (showMenu) AlertDialog(onDismissRequest = { showMenu = false }, containerColor = Color(0xFF252426), title = { Text("Пауза", color = ink) }, text = { Column {
                Text("Не смотри ему в лицо.", color = muted, fontStyle = FontStyle.Italic)
                Spacer(Modifier.height(12.dp)); Text("Выборы влияют на здоровье, свет, нож, доверие Барсика и время до приезда Ильи.", color = ink, fontSize = 13.sp)
            } }, confirmButton = { TextButton(onClick = { game = GameState(); history = emptyList(); showMenu = false }) { Text("Сначала", color = red) } }, dismissButton = { TextButton(onClick = { showMenu = false }) { Text("Продолжить", color = ink) } })
        }
    }
}

@Composable private fun StatusBar(game: GameState) {
    Surface(color = Color(0xFF222122), shape = RoundedCornerShape(8.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Stat("ЗДОРОВЬЕ", "${game.health}/3")
            Stat("ФОНАРИК", "${game.light}")
            Stat("НОЖ", if (game.knife) "ЕСТЬ" else "—")
            Stat("БАРСИК", "${game.trust}/3")
            Stat("ВРЕМЯ", "${game.time}/5")
        }
    }
}
@Composable private fun Stat(label: String, value: String) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(label, color = muted, fontSize = 8.sp, letterSpacing = .5.sp); Text(value, color = ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) } }
