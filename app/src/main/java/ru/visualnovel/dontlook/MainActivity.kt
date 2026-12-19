package ru.visualnovel.dontlook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BabyNovelApp() }
    }
}

private data class BabyState(
    val scene: String = "start",
    val health: Int = 3,
    val fear: Int = 1,
    val beaconActive: Boolean = false,
    val tabletBroken: Boolean = false,
    val policeCalled: Boolean = false,
    val evidence: Int = 0,
    val route: String = ""
)
private data class Option(val label: String, val target: String)
private data class StoryScene(val chapter: String, val title: String, val speaker: String, val text: String, val options: List<Option>)
private fun o(label: String, target: String) = Option(label, target)

private fun story(s: BabyState): StoryScene = when (s.scene) {
    "start" -> StoryScene("ПРОЛОГ · ВЕЧЕР СВАДЬБЫ", "Деточка, ты где?", "АНЯ", "Мне восемнадцать. На комоде ещё стоят свадебные цветы, а на фотографии мы с мужем улыбаемся так, будто впереди только счастье.\n\nЯ ищу ключи и случайно замечаю в кармане его чёрного пиджака металлический ствол. За спиной тихо щёлкает дверь.", listOf(o("Сделать вид, что ничего не заметила", "pretend"), o("Спросить, зачем ему оружие", "confront")))
    "pretend" -> StoryScene("КВАРТИРА · ПЕРВЫЕ СЕКУНДЫ", "Улыбка не доходит до глаз", "АНЯ", "— Деточка, ты где? — ласково зовёт он из комнаты. Я отступаю к прихожей. Его голос звучит почти обычно, и от этого становится ещё страшнее.", listOf(o("Рвануть к окну", "window"), o("Открыть дверь и бежать на лестницу", "corridor")))
    "confront" -> StoryScene("КВАРТИРА · ПЕРВЫЕ СЕКУНДЫ", "Он понял", "МУЖ", "Он посмотрел на мою руку у кармана пиджака. Улыбка исчезла. Хлопок оглушил меня — пуля ударила в дверной замок, и входная дверь распахнулась.", listOf(o("Бежать к окну", "window"), o("Выскочить в подъезд", "corridor")))
    "window" -> StoryScene("ПОГОНЯ · ОКНО", "Слишком высоко", "АНЯ", "За окном узкий козырёк и несколько этажей до земли. Позади раздаётся спокойный шаг, потом выстрел вверх: штукатурка сыплется на пол.\n\nЯ могу рискнуть высотой или уйти через лестницу.", listOf(o("Перелезть на пожарную лестницу", "window_escape"), o("Отступить к входной двери", "corridor")))
    "window_escape" -> StoryScene("ПОГОНЯ · ПОЖАРНАЯ ЛЕСТНИЦА", "Холодный воздух", "АНЯ", "Я неловко соскальзываю на металлическую лестницу и больно ударяюсь о перила. Но остаюсь на ногах. Снизу видна дверь во двор, сверху — путь обратно к подъезду.", listOf(o("Спуститься во двор и обогнуть дом", "chip"), o("Вернуться на лестничную площадку", "corridor")))
    "corridor" -> StoryScene("ПОГОНЯ · ПОДЪЕЗД", "За каждой дверью — тишина", "АНЯ", "Я вылетаю в подъезд. Он идёт следом, не торопясь, и стреляет в потолок. Лампочка мигает.\n\n— Деточка, ты где? — его голос мягкий, будто мы играем в прятки.", listOf(o("Стучать в соседние квартиры", "neighbors"), o("Бежать вниз по лестнице", "chip")))
    "neighbors" -> StoryScene("ПОГОНЯ · СОСЕДИ", "Кто-нибудь, откройте", "АНЯ", "За одной дверью слышны шаги. За другой — ни звука. У меня есть пара секунд, пока он далеко.", listOf(o("Громко попросить вызвать полицию", "neighbor_help"), o("Не задерживаться и бежать вниз", "chip")))
    "neighbor_help" -> StoryScene("ПОГОНЯ · СОСЕДИ", "Дверь приоткрылась", "СОСЕДКА", "— Заходи, быстро! — соседка впускает меня и уже набирает номер полиции. Сверху раздаётся выстрел в потолок. Она слышала всё.", listOf(o("Спрятаться и дождаться полицейских", "police"), o("Выбежать через чёрный ход", "chip")))
    "chip" -> StoryScene("ПОГОНЯ · ЛЕСТНИЦА", "Маленький шрам", "АНЯ", "Он догоняет меня на лестнице. Резкая боль пронзает руку. Под кожей остаётся маленький металлический маячок.\n\nПланшет в его руке загорается. Он может видеть, где я, и коротко включать разряд. Я прижимаю рану и бегу дальше.", listOf(o("Спрятаться в нише у труб", "hide"), o("Продолжать бежать, несмотря на боль", "plumber")))
    "hide" -> StoryScene("ПОГОНЯ · НИША У ТРУБ", "Не дышать", "АНЯ", "Я замираю за трубами. Планшет пищит где-то совсем рядом. Разряд короткий, но пальцы немеют. Надо выбраться, пока он смотрит на экран.", listOf(o("Выскочить и бежать вниз", "plumber"), o("Позвать на помощь сантехника наверху", "plumber")))
    "plumber" -> StoryScene("ПЕРЕЛОМНЫЙ МОМЕНТ · 5-Й ЭТАЖ", "Миша и газовый ключ", "МИША · САНТЕХНИК", "Сверху грохочет металл. Тяжёлый газовый ключ вылетает из рук сантехника Миши и летит вниз — прямо в планшет преследователя. Экран разлетается. Сигнал и кнопка разряда гаснут.\n\n— Мужик, ты там живой? Я ключ уронил! — кричит Миша с пятого этажа.", listOf(o("Убежать, пока он отвлёкся", "escape"), o("Крикнуть Мише, чтобы вызвал полицию", "police")))
    "escape" -> StoryScene("ПОБЕГ · ДВОР", "Свободна?", "АНЯ", "Я выбегаю на улицу. Планшет разбит, чип молчит, а позади слышны ругань и голос Миши, который уже звонит кому-то.\n\nЯ могу уйти сейчас — или остаться и дать показания.", listOf(o("Скрыться у подруги и всё рассказать позже", "false_happy"), o("Вернуться и дождаться полиции", "police")))
    "police" -> StoryScene("ПОЛИЦИЯ · НОЧЬ", "Он в участке", "АНЯ", "Полиция приезжает. Соседка и Миша подтверждают, что слышали угрозы и выстрелы. Мужа забирают. Я наконец могу сесть и перевести дыхание.\n\nПланшет разбит — главная улика потеряна. Под кожей всё ещё маленький шрам.", listOf(o("Дать показания и попробовать начать заново", "false_happy")))
    "false_happy" -> StoryScene("ЛОЖНЫЙ ХЭППИ-ЭНД", "Дело закрыто?", "АНЯ", "Я меняю город. Мне говорят, что всё под контролем: он задержан, потом его отпускают под обещание не приближаться. Адвокат называет маячок выдумкой — планшет разбит, доказательств мало.\n\nЯ стараюсь поверить, что это конец.", listOf(o("Проходит время…", "final")))
    "final" -> StoryScene("ФИНАЛ ПЕРВОЙ ЧАСТИ", "Он думал иначе", "АНЯ · ДЕСЯТЬ ЛЕТ СПУСТЯ", "Мне двадцать восемь. Я смотрю на крошечный шрам на руке. Он вдруг начинает покалывать.\n\nВ другом городе мужчина в чёрном пиджаке достаёт из ящика старый передатчик и улыбается.\n\n«Она думала, что всё закончилось. Он думал иначе. Продолжение — через 10 лет».", listOf(o("Начать историю заново", "restart")))
    else -> story(s.copy(scene = "start"))
}

@Composable private fun BabyNovelApp() {
    var game by remember { mutableStateOf(BabyState()) }
    var showStats by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    val current = story(game)
    val ending = game.scene == "final"
    val background = when (game.scene) {
        "start", "pretend", "confront" -> R.drawable.baby_apartment
        "window", "window_escape", "corridor", "neighbors", "neighbor_help", "chip", "hide" -> R.drawable.baby_corridor
        "plumber" -> R.drawable.baby_stairwell
        "escape" -> R.drawable.baby_neighbor
        "police", "false_happy" -> R.drawable.baby_police
        "final" -> R.drawable.baby_final
        else -> R.drawable.baby_apartment
    }
    val ink = Color(0xFFFFFFFF)
    val dialogue = Color(0xCC45464A)
    val nameplate = Color(0xFF77777B)
    MaterialTheme(colorScheme = lightColorScheme(primary = nameplate, background = Color.White, surface = dialogue)) {
        BoxWithConstraints(Modifier.fillMaxSize().background(Color.White)) {
            val wide = maxWidth > 700.dp
            Box(Modifier.fillMaxSize()) {
                Image(painterResource(background), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x18000000), Color.Transparent, Color(0x35000000)))))
                Text(current.chapter, Modifier.align(Alignment.TopStart).padding(start = 18.dp, top = 16.dp), color = Color.White.copy(alpha = .76f), fontSize = 10.sp, letterSpacing = 1.6.sp)
                TextButton(onClick = { showMenu = true }, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)) { Text("•••", color = Color.White, fontSize = 18.sp) }
                Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth(if (wide) .62f else .95f).widthIn(max = 740.dp).padding(bottom = if (wide) 16.dp else 10.dp)) {
                    Box {
                        Surface(color = dialogue, shape = RoundedCornerShape(7.dp), modifier = Modifier.fillMaxWidth().padding(top = 18.dp)) {
                            Column(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 17.dp, bottom = 10.dp)) {
                                Text(current.title.uppercase(), color = ink.copy(alpha = .7f), fontSize = 10.sp, letterSpacing = 1.1.sp)
                                Spacer(Modifier.height(5.dp))
                                Text(current.text, color = ink, fontSize = if (wide) 15.sp else 13.sp, lineHeight = if (wide) 22.sp else 19.sp, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic)
                                Spacer(Modifier.height(9.dp))
                                current.options.forEachIndexed { index, option ->
                                    Surface(onClick = {
                                        if (option.target == "restart") game = BabyState()
                                        else {
                                            val next = when (option.target) {
                                                "window" -> game.copy(scene = "window", route = "window")
                                                "corridor" -> game.copy(scene = "corridor", route = "stairs")
                                                "window_escape" -> game.copy(scene = "window_escape", health = (game.health - 1).coerceAtLeast(0))
                                                "chip" -> game.copy(scene = "chip", beaconActive = true, health = (game.health - if (game.scene == "window_escape") 0 else 1).coerceAtLeast(0))
                                                "neighbors" -> game.copy(scene = "neighbors")
                                                "neighbor_help" -> game.copy(scene = "neighbor_help", policeCalled = true, evidence = game.evidence + 1)
                                                "hide" -> game.copy(scene = "hide", fear = (game.fear + 1).coerceAtMost(3))
                                                "plumber" -> game.copy(scene = "plumber")
                                                "escape" -> game.copy(scene = "escape", tabletBroken = true, beaconActive = false)
                                                "police" -> game.copy(scene = "police", tabletBroken = true, beaconActive = false, policeCalled = true, evidence = game.evidence + 1)
                                                "false_happy" -> game.copy(scene = "false_happy", tabletBroken = true, beaconActive = false)
                                                "final" -> game.copy(scene = "final")
                                                else -> game.copy(scene = option.target)
                                            }
                                            game = next
                                        }
                                    }, color = if (index == 0) Color(0xFF707176) else Color(0xFF626368), shape = RoundedCornerShape(5.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                                        Text(option.label, Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 10.dp), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                        Surface(color = nameplate, shape = RoundedCornerShape(6.dp), modifier = Modifier.padding(start = 16.dp)) {
                            Text(current.speaker, Modifier.padding(horizontal = 15.dp, vertical = 8.dp), color = Color.White, fontSize = 13.sp, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (!ending) TextButton(onClick = { showStats = true }, modifier = Modifier.align(Alignment.End), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)) {
                        Text("◉  Состояние", color = Color.White.copy(alpha = .9f), fontSize = 11.sp)
                    }
                }
            }
            if (showStats) AlertDialog(onDismissRequest = { showStats = false }, containerColor = Color(0xFFF0F0F0), title = { Text("Состояние Ани", color = Color(0xFF303036)) }, text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatRow("Здоровье", "${"♥".repeat(game.health.coerceIn(0, 3))}${"♡".repeat((3 - game.health).coerceIn(0, 3))}  ${game.health}/3")
                    StatRow("Тревога", "${game.fear}/3")
                    StatRow("Маячок", if (game.beaconActive) "Сигнал активен" else if (game.tabletBroken) "Связь потеряна" else "Не установлен")
                    StatRow("Планшет", if (game.tabletBroken) "Разбит" else "Цел")
                    StatRow("Полиция", if (game.policeCalled) "Вызвана" else "Не вызвана")
                    StatRow("Свидетельства", "${game.evidence}")
                    Text("Осколок планшета не стирает маячок — сигнал может вернуться.", color = Color(0xFF666666), fontSize = 12.sp, lineHeight = 17.sp)
                }
            }, confirmButton = { TextButton(onClick = { showStats = false }) { Text("Закрыть") } })
            if (showMenu) AlertDialog(onDismissRequest = { showMenu = false }, containerColor = Color(0xFFF0F0F0), title = { Text("Пауза", color = Color(0xFF303036)) }, text = { Text("Психологический триллер · «Деточка, ты где?»", color = Color(0xFF55555A)) }, confirmButton = { TextButton(onClick = { game = BabyState(); showMenu = false }) { Text("Сначала") } }, dismissButton = { TextButton(onClick = { showMenu = false }) { Text("Продолжить") } })
        }
    }
}
