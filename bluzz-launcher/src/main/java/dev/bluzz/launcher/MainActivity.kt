package dev.bluzz.launcher

import android.app.ActivityOptions
import android.content.Intent
import android.content.pm.ResolveInfo
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private data class LauncherApp(
    val label: String,
    val packageName: String,
    val activityName: String,
    val resolveInfo: ResolveInfo
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val apps = loadLaunchableApps()
        setContent {
            BluzzTheme {
                BluzzHome(apps = apps) { app, anchor -> launchApp(app, anchor) }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun loadLaunchableApps(): List<LauncherApp> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val results = if (Build.VERSION.SDK_INT >= 33) {
            packageManager.queryIntentActivities(
                intent,
                android.content.pm.PackageManager.ResolveInfoFlags.of(0)
            )
        } else {
            packageManager.queryIntentActivities(intent, 0)
        }
        return results
            .filter { it.activityInfo.packageName != packageName }
            .map {
                LauncherApp(
                    label = it.loadLabel(packageManager).toString(),
                    packageName = it.activityInfo.packageName,
                    activityName = it.activityInfo.name,
                    resolveInfo = it
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    private fun launchApp(app: LauncherApp, anchor: View?) {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            setClassName(app.packageName, app.activityName)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        val options = if (anchor != null && anchor.isAttachedToWindow) {
            ActivityOptions.makeClipRevealAnimation(
                anchor, 0, 0,
                anchor.width.coerceAtLeast(1),
                anchor.height.coerceAtLeast(1)
            )
        } else {
            ActivityOptions.makeBasic()
        }
        startActivity(intent, options.toBundle())
    }
}

@Composable
private fun BluzzTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = androidx.compose.material3.darkColorScheme(
            background = Color(0xFF101116),
            surface = Color(0xFF1A1C24),
            primary = Color(0xFFB7A7FF),
            onBackground = Color(0xFFF4F1FA),
            onSurface = Color(0xFFF4F1FA)
        ),
        content = content
    )
}

@Composable
private fun BluzzHome(
    apps: List<LauncherApp>,
    onLaunch: (LauncherApp, View?) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filteredApps = remember(apps, query) {
        if (query.isBlank()) apps else apps.filter { it.label.contains(query, ignoreCase = true) }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF242333), Color(0xFF12141B), Color(0xFF0E1015))
                )
            )
            .padding(horizontal = 20.dp, vertical = 28.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Text(
                "bluzz",
                fontSize = 34.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFF6F2FF),
                letterSpacing = (-1.5).sp
            )
            Text("Seu espaço. Seu ritmo.", color = Color(0xFFAAA7B8), fontSize = 13.sp)
            Spacer(Modifier.height(24.dp))
            TextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Pesquisar aplicativos", color = Color(0xFF9D9AA9)) },
                shape = RoundedCornerShape(22.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0x553C3A4B),
                    unfocusedContainerColor = Color(0x443C3A4B),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = Color(0xFFB7A7FF)
                )
            )
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Aplicativos", fontSize = 18.sp, fontWeight = FontWeight.Medium)
                Text("${filteredApps.size}", color = Color(0xFFAAA7B8), fontSize = 12.sp)
            }
            Spacer(Modifier.height(12.dp))
            if (filteredApps.isEmpty()) {
                Text(
                    "Nenhum aplicativo encontrado.",
                    color = Color(0xFFAAA7B8),
                    modifier = Modifier.padding(top = 20.dp)
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    items(filteredApps, key = { it.packageName }) { app ->
                        AppTile(app = app) { view -> onLaunch(app, view) }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppTile(app: LauncherApp, onClick: (View?) -> Unit) {
    val context = LocalContext.current
    var iconView by remember { mutableStateOf<View?>(null) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(iconView) },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .background(Color(0x332E2B3B), RoundedCornerShape(17.dp)),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                factory = { viewContext ->
                    ImageView(viewContext).apply {
                        scaleType = ImageView.ScaleType.FIT_CENTER
                        setImageDrawable(app.resolveInfo.loadIcon(context.packageManager))
                        iconView = this
                    }
                },
                update = { iconView = it },
                modifier = Modifier.size(42.dp)
            )
        }
        Spacer(Modifier.height(7.dp))
        Text(
            text = app.label,
            color = Color(0xFFECEAF2),
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
