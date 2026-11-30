package ru.matule.app.presentation.documents

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ru.matule.app.presentation.common.Loading
import ru.matule.uikit.components.HeaderStyle
import ru.matule.uikit.components.MatuleHeader
import ru.matule.uikit.theme.MatuleDimens
import ru.matule.uikit.theme.MatuleTheme
import java.io.File

/** Политика конфиденциальности: PDF из assets, отрисованный встроенным PdfRenderer. */
@Composable
fun PolicyScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var pages by remember { mutableStateOf<List<Bitmap>?>(null) }
    LaunchedEffect(Unit) { pages = renderPdf(context, "privacy_policy.pdf") }

    DocumentFrame("Политика конфиденциальности", onBack) {
        val list = pages
        if (list == null) {
            Loading()
        } else {
            LazyColumn(contentPadding = PaddingValues(MatuleDimens.l), verticalArrangement = Arrangement.spacedBy(MatuleDimens.l)) {
                items(list) { page ->
                    Image(page.asImageBitmap(), "Страница документа", Modifier.fillMaxWidth(), contentScale = ContentScale.FillWidth)
                }
            }
        }
    }
}

/** Пользовательское соглашение: текст из assets. */
@Composable
fun AgreementScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var text by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        text = withContext(Dispatchers.IO) { context.assets.open("user_agreement.txt").bufferedReader().use { it.readText() } }
    }
    DocumentFrame("Пользовательское соглашение", onBack) {
        val body = text ?: return@DocumentFrame Loading()
        LazyColumn(contentPadding = PaddingValues(MatuleDimens.screenPadding)) {
            items(body.split("\n\n")) { paragraph ->
                Text(paragraph, style = MatuleTheme.typography.textRegular, color = MatuleTheme.colors.black)
                Text("")
            }
        }
    }
}

@Composable
private fun DocumentFrame(title: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        MatuleHeader(title, style = HeaderStyle.Compact, onBack = onBack)
        content()
    }
}

/** Отрисовка всех страниц PDF из assets в картинки шириной 1080 px. */
private suspend fun renderPdf(context: Context, asset: String): List<Bitmap> = withContext(Dispatchers.IO) {
    val file = File(context.cacheDir, asset)
    if (!file.exists()) context.assets.open(asset).use { input -> file.outputStream().use { input.copyTo(it) } }
    ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
        PdfRenderer(fd).use { renderer ->
            (0 until renderer.pageCount).map { index ->
                renderer.openPage(index).use { page ->
                    val width = 1080
                    val height = width * page.height / page.width
                    Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also { bitmap ->
                        bitmap.eraseColor(Color.WHITE)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    }
                }
            }
        }
    }
}
