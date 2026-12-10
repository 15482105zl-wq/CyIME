package com.kingzcheung.xime.ui.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.kingzcheung.xime.ui.i18n.ProvideUiTranslations
import com.kingzcheung.xime.ui.theme.XimeTheme

/**
 * 通用扫码（2026-12-10 精简改版第三轮）：工具栏“扫码”打开。复用配对扫码的完整相机链路
 * （[WindowsPairingScanner]，CameraX + zxing），不新做扫码器；配对扫码随剪贴板同步一起砍，
 * 这里只走通用处理。自己单独一个任务（taskAffinity 为空），扫完处理完就关，不回输入框。
 */
class QrScanActivity : ComponentActivity() {
    companion object {
        fun open(context: Context) {
            context.startActivity(Intent(context, QrScanActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ProvideUiTranslations {
                XimeTheme {
                    WindowsPairingScanner(
                        onDismiss = { finish() },
                        onCode = { text -> handleScannedText(this, text); finish() },
                        onOtherCode = { text -> handleScannedText(this, text); finish() },
                        title = "扫码",
                        hint = "对准二维码，识别后自动处理",
                    )
                }
            }
        }
    }
}

/**
 * 通用扫码结果处理（2026-12-10 精简改版第三轮）：链接用浏览器打开，其余复制到剪贴板。
 * 扫码时键盘已收起，扫到的文本没法直接上屏，复制是最稳妥的通用处理。
 */
fun handleScannedText(context: Context, text: String) {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return
    if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(trimmed))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.onFailure {
            copyScannedText(context, trimmed)
        }
    } else {
        copyScannedText(context, trimmed)
    }
}

private fun copyScannedText(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("扫码结果", text))
    Toast.makeText(context, "已复制到剪贴板", Toast.LENGTH_SHORT).show()
}
