# Build-এর আগে চলে: root-এ পড়ে থাকা ফাইল জায়গামতো বসায়, আইকন আর speed ঠিক করে।
import os, shutil

def put(src, dst):
    if not os.path.exists(src):
        raise SystemExit("root-e file nei: " + src)
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    shutil.copyfile(src, dst)

def patch(path, old, new):
    s = open(path, encoding="utf-8", newline="").read()
    if new in s:
        return
    if old not in s:
        raise SystemExit("patch hoyni: " + path + " -> " + old)
    open(path, "w", encoding="utf-8", newline="").write(s.replace(old, new, 1))

put("AiActivity.kt", "app/src/main/java/com/codepotro/borno/ai/AiActivity.kt")
put("AndroidManifest.xml", "app/src/main/AndroidManifest.xml")
put("PredefinedLayouts.kt", "core/data/src/main/java/com/codepotro/borno/data/layout/PredefinedLayouts.kt")

F = "feature/ime/src/main/java/com/codepotro/borno/feature/ime/ui/FlickCards.kt"
patch(F, "BasicText(label, style", "val icon = items[dir]?.token?.takeIf { dir != FlickDir.CENTER }\n                if (icon == null || !DialIcon(icon, if (active) background else foreground)) BasicText(label, style")

s = open(F, encoding="utf-8").read()
if "fun DialIcon" not in s:
    s = s.replace("import androidx.compose.ui.unit.sp\n", """import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardReturn
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Mood
import androidx.compose.material.icons.outlined.SelectAll
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource
import com.codepotro.borno.feature.ime.R
""", 1)
    s += """
/** Draws the original icon for an action item; false = not an action. */
@Composable
private fun DialIcon(token: String, tint: Color): Boolean {
    val name = token.uppercase().removePrefix("ACTION_").removePrefix("ACTION:")
    val vector = when (name) {
        "COPY" -> Icons.Outlined.ContentCopy
        "CUT" -> Icons.Outlined.ContentCut
        "PASTE" -> Icons.Outlined.ContentPaste
        "SELECT_ALL" -> Icons.Outlined.SelectAll
        "EMOJI" -> Icons.Outlined.Mood
        "SETTINGS" -> Icons.Filled.Settings
        "NEW_LINE", "NEWLINE" -> Icons.AutoMirrored.Outlined.KeyboardReturn
        else -> null
    }
    val drawable = when (name) {
        "UNDO" -> R.drawable.ic_undo
        "REDO" -> R.drawable.ic_redo
        "ONE_HANDED" -> R.drawable.ic_one_handed
        else -> null
    }
    val modifier = Modifier.size(22.dp)
    if (vector != null) Icon(vector, name, modifier, tint)
    else if (drawable != null) Icon(painterResource(drawable), name, modifier, tint)
    else return false
    return true
}
"""
    open(F, "w", encoding="utf-8").write(s)

G = "app/build.gradle.kts"
s = open(G, encoding="utf-8").read().replace("\r\n", "\n")
open(G, "w", encoding="utf-8").write(s)
patch(G, "debug {\n        }", "debug {\n            isDebuggable = false\n        }")
print("fix.py: sob thik ache")
