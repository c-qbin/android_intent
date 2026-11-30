package com.example.android_intent

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.android_intent.ui.LabTopBar
import com.example.android_intent.ui.theme.Android_IntentTheme
import com.example.android_intent.ui.theme.PageBackground
import com.example.android_intent.ui.theme.TextMuted
import com.example.android_intent.ui.theme.TextPrimary
import com.example.android_intent.ui.theme.TealPrimary

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Android_IntentTheme {
                HomeScreen(
                    onPhotoPickerClick = {
                        // 显式 Intent：明确指定目标组件，启动实验一页面
                        startActivity(Intent(this, PhotoPickerActivity::class.java))
                    },
                    onToolboxClick = {
                        startActivity(Intent(this, IntentToolboxActivity::class.java))
                    }
                )
            }
        }
    }
}

@Composable
private fun HomeScreen(
    onPhotoPickerClick: () -> Unit,
    onToolboxClick: () -> Unit
) {
    Scaffold(
        containerColor = PageBackground,
        topBar = { LabTopBar("Android Intent 实验") }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ExperimentEntry(
                index = "实验一",
                title = "图片选择与预览",
                subtitle = "Photo Picker图片选择与预览",
                onClick = onPhotoPickerClick
            )
            ExperimentEntry(
                index = "实验二",
                title = "Intent 工具箱",
                subtitle = "使用隐式Intent调用系统应用",
                onClick = onToolboxClick
            )
        }
    }
}

@Composable
private fun ExperimentEntry(
    index: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = index,
                    fontSize = 12.sp,
                    color = TealPrimary,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = title,
                    fontSize = 17.sp,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = TextMuted
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "›",
                fontSize = 24.sp,
                color = TextMuted
            )
        }
    }
}
