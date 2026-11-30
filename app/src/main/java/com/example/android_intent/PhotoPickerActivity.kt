package com.example.android_intent

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.android_intent.ui.LabTopBar
import com.example.android_intent.ui.theme.Android_IntentTheme
import com.example.android_intent.ui.theme.PageBackground
import com.example.android_intent.ui.theme.PreviewBoxBackground
import com.example.android_intent.ui.theme.TealPrimary
import com.example.android_intent.ui.theme.TextMuted
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 实验一：Photo Picker 图片选择与预览
 *
 * 通过 Activity Result API 启动系统照片选择器（内部使用隐式 Intent），
 * 拿到返回的 content:// URI 后在原页面预览图片，重新选择时更新预览。
 */
class PhotoPickerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Android_IntentTheme {
                PhotoPickerScreen()
            }
        }
    }
}

@Composable
private fun PhotoPickerScreen() {
    val context = LocalContext.current

    // 保存选中图片的 URI 字符串，屏幕旋转后仍能恢复预览
    var imageUri by rememberSaveable { mutableStateOf<String?>(null) }

    // Activity Result API：注册系统照片选择器，回调中拿到选中图片的 URI
    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        // 用户取消选择时 uri 为 null，此时保留原有预览
        if (uri != null) {
            imageUri = uri.toString()
        }
    }

    // 根据 URI 在后台线程解码图片，避免阻塞主线程
    val bitmap by produceState<ImageBitmap?>(initialValue = null, imageUri) {
        value = imageUri?.let { uriString ->
            withContext(Dispatchers.IO) {
                runCatching { decodeImage(context, Uri.parse(uriString)) }
                    .getOrNull()
                    ?.asImageBitmap()
            }
        }
    }

    Scaffold(
        containerColor = PageBackground,
        topBar = { LabTopBar("图片选择") }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(28.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(28.dp))
                    .background(PreviewBoxBackground),
                contentAlignment = Alignment.Center
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap!!,
                        contentDescription = "已选图片",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(
                        text = "暂无图片",
                        fontSize = 18.sp,
                        color = TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    // 启动系统照片选择器，仅选择图片（不需要存储权限）
                    pickImageLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TealPrimary,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = if (imageUri == null) "选择图片" else "重新选择",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

/**
 * 通过 ContentResolver 读取图片并做缩放采样，避免大图导致内存溢出。
 */
private fun decodeImage(context: Context, uri: Uri, maxSize: Int = 1080): Bitmap? {
    val resolver = context.contentResolver

    // 第一次只读取尺寸信息
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, bounds)
    }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    // 计算采样率
    var sampleSize = 1
    while (bounds.outWidth / (sampleSize * 2) >= maxSize &&
        bounds.outHeight / (sampleSize * 2) >= maxSize
    ) {
        sampleSize *= 2
    }

    // 第二次真正解码
    val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    return resolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, options)
    }
}
