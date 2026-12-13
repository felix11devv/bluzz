package dev.bluzz.launcher

import android.app.ActivityOptions
import android.content.ComponentName
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class LauncherApp(val label: String, val packageName: String, val activityName: String, val info: ResolveInfo)
private enum class Screen { HOME, DRAWER, SETTINGS }
private enum class DrawerMode { VERTICAL, PAGES }
private val Bg = Color(0xFF101018)
private val Txt = Color(0xFFF8F6FF)
private val Muted = Color(0xFFB7B2C7)
private val Accent = Color(0xFFC1AEFF)

class MainActivity : ComponentActivity() {
    private val prefs: SharedPreferences by lazy { getSharedPreferences("bluzz_preferences", MODE_PRIVATE) }
    private var installed by mutableStateOf<List<LauncherApp>>(emptyList())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        refreshApps()
        setContent { BluzzTheme { BluzzApp(installed, prefs, ::refreshApps, ::launchApp) } }
    }
    override fun onResume() { super.onResume(); refreshApps() }

    @Suppress("DEPRECATION")
    private fun refreshApps() {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val list = if (Build.VERSION.SDK_INT >= 33) {
            packageManager.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong()))
        } else packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        installed = list.filter { it.activityInfo != null && it.activityInfo.packageName != packageName }
            .map { LauncherApp(it.loadLabel(packageManager)?.toString().orEmpty().ifBlank { it.activityInfo.packageName }, it.activityInfo.packageName, it.activityInfo.name, it) }
            .distinctBy { it.packageName }.sortedBy { it.label.lowercase(Locale.ROOT) }
    }

    private fun launchApp(app: LauncherApp, source: View?) {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).apply {
            component = ComponentName(app.packageName, app.activityName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            val opts = if (source != null && source.isAttachedToWindow && source.width > 0 && source.height > 0)
                ActivityOptions.makeClipRevealAnimation(source, source.width / 2, source.height / 2, 1, 1)
            else ActivityOptions.makeBasic()
            startActivity(intent, opts.toBundle())
        } catch (_: Exception) {
            try { startActivity(intent) } catch (_: Exception) { refreshApps() }
        }
    }
}

@Composable
private fun BluzzTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = darkColorScheme(primary = Accent, secondary = Color(0xFFFFB8D2), background = Bg, surface = Color(0xFF242133), onBackground = Txt, onSurface = Txt), content = content)
}

@Composable
private fun BluzzApp(apps: List<LauncherApp>, prefs: SharedPreferences, refresh: () -> Unit, launch: (LauncherApp, View?) -> Unit) {
    var screen by remember { mutableStateOf(Screen.HOME) }
    var mode by remember { mutableStateOf(runCatching { DrawerMode.valueOf(prefs.getString("drawer_mode", "VERTICAL") ?: "VERTICAL") }.getOrDefault(DrawerMode.VERTICAL)) }
    var columns by remember { mutableIntStateOf(prefs.getInt("columns", 4)) }
    var glass by remember { mutableStateOf(prefs.getBoolean("glass", true)) }
    var pinned by remember { mutableStateOf(prefs.getStringSet("pinned", emptySet())?.toSet().orEmpty()) }
    val defaults = remember(apps) { apps.take(12).map { it.packageName }.toSet() }
    val home = apps.filter { it.packageName in (pinned.ifEmpty { defaults }) }
    fun savePins(value: Set<String>) { pinned = value; prefs.edit().putStringSet("pinned", value).apply() }

    Box(Modifier.fillMaxSize().background(Bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
        Box(Modifier.size(300.dp).align(Alignment.TopEnd).blur(65.dp).background(Brush.radialGradient(listOf(Color(0xFF6955B1), Color.Transparent)), CircleShape))
        Box(Modifier.size(250.dp).align(Alignment.BottomStart).blur(70.dp).background(Brush.radialGradient(listOf(Color(0xFF9D527F), Color.Transparent)), CircleShape))
        AnimatedContent(screen, label = "screen", transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(140)) }) { current ->
            when (current) {
                Screen.HOME -> HomeScreen(home, columns, glass, { screen = Screen.DRAWER }, { screen = Screen.SETTINGS }, launch, { pkg -> savePins(home.map { it.packageName }.filter { it != pkg }.toSet()) })
                Screen.DRAWER -> DrawerScreen(apps, mode, glass, { screen = Screen.HOME }, { app -> savePins((pinned.ifEmpty { defaults }) + app.packageName) }, launch)
                Screen.SETTINGS -> SettingsScreen(mode, columns, glass, { screen = Screen.HOME },
                    { mode = it; prefs.edit().putString("drawer_mode", it.name).apply() },
                    { columns = it; prefs.edit().putInt("columns", it).apply() },
                    { glass = it; prefs.edit().putBoolean("glass", it).apply() }, refresh)
            }
        }
    }
}

@Composable
private fun HomeScreen(apps: List<LauncherApp>, columns: Int, glass: Boolean, openDrawer: () -> Unit, openSettings: () -> Unit, launch: (LauncherApp, View?) -> Unit, remove: (String) -> Unit) {
    var menuApp by remember { mutableStateOf<LauncherApp?>(null) }
    val date = remember { LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale("pt", "BR"))) }
    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 28.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("bluzz", fontSize = 36.sp, fontWeight = FontWeight.Bold, letterSpacing = (-2).sp)
                Text("Seu espaço. Seu ritmo.", color = Muted, fontSize = 13.sp)
            }
            Surface(onClick = openSettings, shape = CircleShape, color = Color(0x44FFFFFF), modifier = Modifier.size(46.dp)) {
                Box(contentAlignment = Alignment.Center) { Text("•••", fontSize = 20.sp) }
            }
        }
        Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = if (glass) Color(0x4DFFFFFF) else Color(0xFF242133)), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0x665E4C9B), Color(0x335B385F), Color(0x223D6580)))).padding(20.dp)) {
                Text(date.replaceFirstChar { it.uppercase(Locale("pt", "BR")) }, color = Muted, fontSize = 12.sp)
                Text("Tudo no seu ritmo.", fontSize = 23.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
                Text("Uma tela inicial mais sua.", color = Muted, fontSize = 13.sp)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Favoritos", fontSize = 19.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            TextButton(onClick = openDrawer) { Text("Ver todos ↗") }
        }
        if (apps.isEmpty()) EmptyState("Sua tela inicial está vazia", "Adicione aplicativos pela biblioteca.")
        else LazyVerticalGrid(columns = GridCells.Fixed(columns), modifier = Modifier.weight(1f), contentPadding = PaddingValues(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(apps, key = { it.packageName }) { app -> AppTile(app, glass, { view -> launch(app, view) }, { menuApp = app }) }
        }
        val dock = apps.take(4)
        if (dock.isNotEmpty()) Surface(shape = RoundedCornerShape(30.dp), color = if (glass) Color(0x55FFFFFF) else Color(0xFF252333), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                dock.forEach { app -> AppIcon(app, Modifier.size(46.dp)) { view -> launch(app, view) } }
                Surface(onClick = openDrawer, shape = RoundedCornerShape(18.dp), color = Color(0x44FFFFFF), modifier = Modifier.size(46.dp)) {
                    Box(contentAlignment = Alignment.Center) { Text("⌕", fontSize = 29.sp) }
                }
            }
        }
    }
    menuApp?.let { app -> AlertDialog(onDismissRequest = { menuApp = null }, title = { Text(app.label) }, text = { Text("Remover este aplicativo dos favoritos?") },
        confirmButton = { TextButton(onClick = { remove(app.packageName); menuApp = null }) { Text("Remover") } },
        dismissButton = { TextButton(onClick = { menuApp = null }) { Text("Cancelar") } }) }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerScreen(apps: List<LauncherApp>, mode: DrawerMode, glass: Boolean, back: () -> Unit, pin: (LauncherApp) -> Unit, launch: (LauncherApp, View?) -> Unit) {
    var query by remember { mutableStateOf("") }
    var pinApp by remember { mutableStateOf<LauncherApp?>(null) }
    val filtered = remember(apps, query) { if (query.isBlank()) apps else apps.filter { it.label.contains(query, true) } }
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 26.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = back) { Text("‹ Início", color = Accent) }
            Spacer(Modifier.weight(1f))
            Text("APLICATIVOS", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp)
        }
        Text("Sua biblioteca", fontSize = 30.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp, bottom = 14.dp))
        OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text("Pesquisar aplicativos…") }, shape = RoundedCornerShape(22.dp))
        Text(filtered.size.toString() + " aplicativos", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(vertical = 12.dp))
        if (filtered.isEmpty()) EmptyState("Nada por aqui", "Tente pesquisar por outro nome.")
        else if (mode == DrawerMode.VERTICAL) LazyVerticalGrid(columns = GridCells.Fixed(4), modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 28.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            items(filtered, key = { it.packageName }) { app -> AppTile(app, glass, { view -> launch(app, view) }, { pinApp = app }) }
        } else {
            val pageSize = 20
            val count = ((filtered.size + pageSize - 1) / pageSize).coerceAtLeast(1)
            val pager = rememberPagerState(pageCount = { count })
            Column(Modifier.fillMaxSize()) {
                HorizontalPager(state = pager, modifier = Modifier.weight(1f), pageSpacing = 12.dp) { page ->
                    val pageApps = filtered.drop(page * pageSize).take(pageSize)
                    LazyVerticalGrid(columns = GridCells.Fixed(4), modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(18.dp), userScrollEnabled = false) {
                        items(pageApps, key = { it.packageName }) { app -> AppTile(app, glass, { view -> launch(app, view) }, { pinApp = app }) }
                    }
                }
                Text((pager.currentPage + 1).toString() + " / " + count, color = Muted, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(10.dp))
            }
        }
    }
    pinApp?.let { app -> AlertDialog(onDismissRequest = { pinApp = null }, title = { Text(app.label) }, text = { Text("Adicionar este aplicativo à tela inicial?") },
        confirmButton = { TextButton(onClick = { pin(app); pinApp = null }) { Text("Adicionar") } },
        dismissButton = { TextButton(onClick = { pinApp = null }) { Text("Agora não") } }) }
}

@Composable
private fun SettingsScreen(mode: DrawerMode, columns: Int, glass: Boolean, back: () -> Unit, changeMode: (DrawerMode) -> Unit, changeColumns: (Int) -> Unit, changeGlass: (Boolean) -> Unit, refresh: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 26.dp), verticalArrangement = Arrangement.spacedBy(17.dp)) {
        TextButton(onClick = back) { Text("‹ Voltar", color = Accent) }
        Text("Personalização", fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Text("Ajuste o Bluzz ao seu jeito.", color = Muted)
        SettingsCard("Gaveta de aplicativos", "Escolha como navegar pela biblioteca.") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { changeMode(DrawerMode.VERTICAL) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = if (mode == DrawerMode.VERTICAL) Color(0xFF66558F) else Color(0x44333344))) { Text("Vertical") }
                Button(onClick = { changeMode(DrawerMode.PAGES) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = if (mode == DrawerMode.PAGES) Color(0xFF66558F) else Color(0x44333344))) { Text("Páginas") }
            }
        }
        SettingsCard("Tela inicial", "Quantidade de colunas nos favoritos.") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(columns.toString() + " colunas", modifier = Modifier.weight(1f))
                Slider(value = columns.toFloat(), onValueChange = { changeColumns(it.toInt().coerceIn(3, 5)) }, valueRange = 3f..5f, steps = 1, modifier = Modifier.width(180.dp))
            }
        }
        SettingsCard("Efeito de vidro", "Superfícies translúcidas e gradientes.") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Glass / translucidez", modifier = Modifier.weight(1f))
                Switch(checked = glass, onCheckedChange = changeGlass)
            }
        }
        SettingsCard("Sistema", "Atualize a lista após instalar ou remover apps.") {
            Button(onClick = refresh, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF514276))) { Text("Atualizar aplicativos") }
        }
        Spacer(Modifier.weight(1f))
        Text("Bluzz 0.2.0 • Android", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun SettingsCard(title: String, subtitle: String, content: @Composable () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0x4DFFFFFF)), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Text(subtitle, color = Muted, fontSize = 12.sp)
            content()
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppTile(app: LauncherApp, glass: Boolean, click: (View?) -> Unit, longClick: () -> Unit) {
    var anchor by remember { mutableStateOf<View?>(null) }
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).combinedClickable(onClick = { click(anchor) }, onLongClick = longClick).padding(vertical = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(62.dp).background(if (glass) Color(0x35FFFFFF) else Color(0xFF292638), RoundedCornerShape(20.dp)), contentAlignment = Alignment.Center) {
            AppIcon(app, Modifier.size(48.dp)) { anchor = it }
        }
        Spacer(Modifier.height(7.dp))
        Text(app.label, color = Txt, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun AppIcon(app: LauncherApp, modifier: Modifier = Modifier, onReady: (View?) -> Unit = {}) {
    val context = LocalContext.current
    AndroidView(factory = { ctx ->
        ImageView(ctx).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = app.label
            runCatching { setImageDrawable(app.info.loadIcon(context.packageManager)) }
        }
    }, update = { view ->
        onReady(view)
        runCatching { view.setImageDrawable(app.info.loadIcon(context.packageManager)) }
    }, modifier = modifier)
}

@Composable
private fun EmptyState(title: String, message: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 34.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("✦", color = Accent, fontSize = 32.sp)
        Text(title, color = Txt, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        Text(message, color = Muted, fontSize = 12.sp)
    }
}