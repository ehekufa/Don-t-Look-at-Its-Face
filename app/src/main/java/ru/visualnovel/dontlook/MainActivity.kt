package ru.visualnovel.dontlook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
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
    var showStats by remember { mutableStateOf(false) }
    val current = scene(game)
    val ending = game.scene in setOf("ritual", "escape", "ilya_hurt", "shadow", "cat", "secret") || game.health <= 0
    val backgroundRes = when (game.scene) {
        "start", "hall" -> R.drawable.scene_bedroom
        "kitchen" -> R.drawable.scene_kitchen
        "living" -> R.drawable.scene_livingroom
        "mirror" -> R.drawable.scene_hallway
        "basement", "basement_encounter" -> R.drawable.scene_basement
        else -> R.drawable.scene_yard
    }
    val canvas = Color(0xFFFFFFFF)
    // Semi-transparent charcoal like the reference: keep the background art visible beneath the dialogue.
    val dialogue = Color(0xCC555555)
    val nameplate = Color(0xFF777777)
    MaterialTheme(colorScheme = lightColorScheme(primary = nameplate, background = canvas, surface = dialogue)) {
        BoxWithConstraints(Modifier.fillMaxSize().background(canvas)) {
            val wide = maxWidth > 700.dp
            // Recreates the supplied reference: an empty white stage and a compact dialogue box anchored at the bottom.
            Box(Modifier.fillMaxSize().background(canvas)) {
                Image(painter = painterResource(backgroundRes), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x08000000), Color.Transparent, Color(0x22000000)))))
                Text(current.chapter, Modifier.align(Alignment.TopStart).padding(start = 18.dp, top = 16.dp), color = Color(0xFF999999), fontSize = 10.sp, letterSpacing = 1.5.sp)
                TextButton(onClick = { showMenu = true }, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)) {
                    Text("•••", color = Color(0xFF777777), fontSize = 18.sp)
                }
                Column(
                    Modifier.align(Alignment.BottomCenter)
                        .fillMaxWidth(if (wide) 0.52f else 0.94f)
                        .widthIn(max = 560.dp)
                        .padding(bottom = if (wide) 18.dp else 12.dp)
                ) {
                    Box {
                        Surface(color = dialogue, shape = RoundedCornerShape(6.dp), modifier = Modifier.fillMaxWidth().padding(top = 18.dp)) {
                            Column(Modifier.fillMaxWidth().padding(start = 10.dp, end = 12.dp, top = 16.dp, bottom = 12.dp)) {
                                Text(current.title.uppercase(), color = Color.White.copy(alpha = .62f), fontSize = 10.sp, letterSpacing = 1.sp)
                                Spacer(Modifier.height(5.dp))
                                Text(current.text, color = Color.White, fontSize = if (wide) 14.sp else 13.sp, lineHeight = 19.sp, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic)
                                if (current.choices.size > 1 || !ending) {
                                    Spacer(Modifier.height(9.dp))
                                    current.choices.forEachIndexed { i, choice ->
                                        Surface(
                                            onClick = {
                                                if (choice.result == "restart") game = GameState()
                                                else {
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
                                                    game = next
                                                }
                                            },
                                            color = if (i == 0) Color(0xFF696969) else Color(0xFF606060),
                                            shape = RoundedCornerShape(4.dp),
                                            modifier = Modifier.fillMaxWidth().padding(bottom = 5.dp)
                                        ) {
                                            Text(choice.label, Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 7.dp), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                        }
                                    }
                                }
                            }
                        }
                        Surface(color = nameplate, shape = RoundedCornerShape(6.dp), modifier = Modifier.padding(start = 16.dp)) {
                            Text(current.speaker, Modifier.padding(horizontal = 15.dp, vertical = 8.dp), color = Color.White, fontSize = 13.sp, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Bold, letterSpacing = .5.sp)
                        }
                    }
                    if (!ending) {
                        TextButton(onClick = { showStats = true }, modifier = Modifier.align(Alignment.End), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 3.dp)) {
                            Text("◉  Показатели", color = Color.White.copy(alpha = .88f), fontSize = 11.sp)
                        }
                    }
                }
            }
            if (showStats) AlertDialog(
                onDismissRequest = { showStats = false },
                containerColor = Color(0xFFEEEEEE),
                title = { Text("Показатели Кристины", color = Color(0xFF333333)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatRow("Здоровье", "${"♥".repeat(game.health.coerceAtLeast(0))}${"♡".repeat((3 - game.health).coerceAtLeast(0))}  ${game.health}/3")
                        StatRow("Фонарик", "${game.light} / 3 заряда")
                        StatRow("Нож", if (game.knife) "С собой" else "Нет")
                        StatRow("Доверие Барсика", "${game.trust} / 3")
                        StatRow("Время до приезда Ильи", "${game.time} / 5")
                        Spacer(Modifier.height(2.dp))
                        Text("Свет и нож нужны для ритуала. Барсик поможет, если доверие не потеряно.", color = Color(0xFF666666), fontSize = 12.sp, lineHeight = 17.sp)
                    }
                },
                confirmButton = { TextButton(onClick = { showStats = false }) { Text("Закрыть") } }
            )
            if (showMenu) AlertDialog(
                onDismissRequest = { showMenu = false }, containerColor = Color(0xFFEEEEEE),
                title = { Text("Пауза", color = Color(0xFF333333)) },
                text = { Text("Показатели: здоровье ${game.health}/3, фонарик ${game.light}, нож ${if (game.knife) "есть" else "нет"}, доверие Барсика ${game.trust}/3, время ${game.time}/5.", color = Color(0xFF444444)) },
                confirmButton = { TextButton(onClick = { game = GameState(); showMenu = false }) { Text("Сначала") } },
                dismissButton = { TextButton(onClick = { showMenu = false }) { Text("Продолжить") } }
            )
        }
    }
}
