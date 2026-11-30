package com.example.android_intent

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.android_intent.ui.LabTopBar
import com.example.android_intent.ui.theme.Android_IntentTheme
import com.example.android_intent.ui.theme.PageBackground
import com.example.android_intent.ui.theme.TealPrimary

/**
 * 实验二：使用隐式 Intent 调用系统应用
 *
 * 每个按钮构造一个只声明 Action/Data/MIME Type 的隐式 Intent，
 * 由系统匹配能够处理该请求的应用；若设备上没有可处理的应用，
 * startActivity 会抛出 ActivityNotFoundException，这里捕获后给出提示。
 */
class IntentToolboxActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Android_IntentTheme {
                IntentToolboxScreen(onItemClick = ::startToolIntent)
            }
        }
    }

    private fun startToolIntent(item: ToolItem) {
        val intent: Intent = when (item) {
            // 打开网页：ACTION_VIEW + http(s) 协议的 Data
            ToolItem.WEB -> Intent(Intent.ACTION_VIEW, Uri.parse("https://www.fjnu.edu.cn"))

            // 打开拨号界面：ACTION_DIAL 只跳转拨号盘并填入号码，不会直接拨打
            ToolItem.DIAL -> Intent(Intent.ACTION_DIAL, Uri.parse("tel:10086"))

            // 编辑短信：ACTION_SENDTO + smsto: 只进入编辑界面并预填收件人和内容
            ToolItem.SMS -> Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:10086")).apply {
                putExtra("sms_body", "你好，这是实验四的测试短信。")
            }

            // 打开地图：geo: Data 中通过 q 参数搜索地址
            ToolItem.MAP -> Intent(
                Intent.ACTION_VIEW,
                Uri.parse("geo:0,0?q=" + Uri.encode("福建师范大学旗山校区"))
            )

            // 编辑邮件：ACTION_SENDTO + mailto: 只允许邮件应用处理，并预填主题与正文
            ToolItem.MAIL -> Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:test@example.com")).apply {
                putExtra(Intent.EXTRA_SUBJECT, "实验四 Android Intent")
                putExtra(Intent.EXTRA_TEXT, "这是一封由隐式 Intent 预填的测试邮件。")
            }

            // 分享文本：ACTION_SEND + MIME Type，用选择器让用户挑选分享目标
            ToolItem.SHARE -> Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "我正在完成 Android Intent 实验，这段文字通过 ACTION_SEND 分享。")
                },
                "分享文本"
            )

            // 打开系统设置：系统预定义的 ACTION_SETTINGS
            ToolItem.SETTINGS -> Intent(Settings.ACTION_SETTINGS)
        }

        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            // 目标应用缺失时的异常处理
            Toast.makeText(this, "未找到可处理「${item.label}」的应用", Toast.LENGTH_SHORT).show()
        }
    }
}

enum class ToolItem(val label: String) {
    WEB("打开网页"),
    DIAL("打开拨号界面"),
    SMS("编辑短信"),
    MAP("打开地图"),
    MAIL("编辑邮件"),
    SHARE("分享文本"),
    SETTINGS("打开系统设置")
}

@Composable
private fun IntentToolboxScreen(onItemClick: (ToolItem) -> Unit) {
    Scaffold(
        containerColor = PageBackground,
        topBar = { LabTopBar("Intent 工具箱") }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ToolItem.entries.forEach { item ->
                Button(
                    onClick = { onItemClick(item) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TealPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = item.label,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
