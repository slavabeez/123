package ru.matule.app.presentation.projects

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.matule.app.domain.model.NewProject
import ru.matule.app.domain.model.PickedImage
import ru.matule.app.domain.repository.ProjectRepository
import ru.matule.app.domain.service.Analytics
import ru.matule.app.presentation.common.BaseViewModel
import ru.matule.app.presentation.common.DateField
import ru.matule.app.presentation.common.MessageBus
import ru.matule.app.presentation.common.ScrollScreen
import ru.matule.app.presentation.common.matuleViewModel
import ru.matule.uikit.components.MatuleBottomSheet
import ru.matule.uikit.components.MatuleButton
import ru.matule.uikit.components.MatuleInput
import ru.matule.uikit.components.MatuleSelect
import ru.matule.uikit.components.SelectOption
import ru.matule.uikit.icons.MatuleIcon
import ru.matule.uikit.icons.MatuleIcons
import ru.matule.uikit.theme.MatuleDimens
import ru.matule.uikit.theme.MatuleTheme
import java.io.File
import java.time.LocalDate

private val typeOptions = listOf(
    SelectOption("knitting", "Вязание спицами", "🧶"),
    SelectOption("crochet", "Вязание крючком", "🪡"),
    SelectOption("machine", "Машинное вязание", "⚙️"),
)
private val recipientOptions = listOf(
    SelectOption("self", "Себе", "🙋"),
    SelectOption("kids", "Детям", "🧒"),
    SelectOption("partner", "Партнёру", "💞"),
    SelectOption("friends", "Друзьям", "🎁"),
    SelectOption("sale", "На продажу", "💰"),
)
private val categoryOptions = listOf(
    SelectOption("women", "Женщинам", "👗"),
    SelectOption("men", "Мужчинам", "👔"),
    SelectOption("kids", "Детям", "🧸"),
    SelectOption("accessories", "Аксессуары", "🧣"),
)

/** Состояние формы «Создание проекта». */
data class ProjectForm(
    val type: SelectOption? = null,
    val title: String = "",
    val dateStart: LocalDate? = null,
    val dateEnd: LocalDate? = null,
    val recipient: SelectOption? = null,
    val source: String = "",
    val category: SelectOption? = null,
    val image: PickedImage? = null,
    val imagePreview: String? = null,
    val saving: Boolean = false,
) {
    val isComplete
        get() = type != null && title.isNotBlank() && dateStart != null && dateEnd != null &&
            recipient != null && source.isNotBlank() && category != null && image != null
}

/**
 * «Создание проекта». Каждое поле и отправка отправляют событие в Яндекс-метрику
 * (`project_field_*`, `project_submit`).
 */
class CreateProjectViewModel(
    private val repository: ProjectRepository,
    private val analytics: Analytics,
    messages: MessageBus,
) : BaseViewModel(messages) {
    private val _form = MutableStateFlow(ProjectForm())
    val form: StateFlow<ProjectForm> = _form.asStateFlow()

    /** Событие метрики о заполнении поля. */
    fun track(field: String) = analytics.event("project_field_$field")

    private fun set(field: String, transform: ProjectForm.() -> ProjectForm) {
        _form.update(transform)
        track(field)
    }

    fun onType(v: SelectOption) = set("type") { copy(type = v) }
    fun onTitle(v: String) = _form.update { it.copy(title = v) }
    fun onDateStart(v: LocalDate) = set("date_start") { copy(dateStart = v) }
    fun onDateEnd(v: LocalDate) = set("date_end") { copy(dateEnd = v) }
    fun onRecipient(v: SelectOption) = set("recipient") { copy(recipient = v) }
    fun onSource(v: String) = _form.update { it.copy(source = v) }
    fun onCategory(v: SelectOption) = set("category") { copy(category = v) }
    fun onImage(image: PickedImage, preview: String, source: String) = set("image_$source") { copy(image = image, imagePreview = preview) }

    fun submit(onCreated: () -> Unit) {
        val f = _form.value
        analytics.event("project_submit", mapOf("complete" to f.isComplete))
        if (!f.isComplete) {
            messages.error("Заполните все поля и добавьте фото")
            return
        }
        if (f.dateEnd!!.isBefore(f.dateStart)) {
            messages.error("Дата окончания не может быть раньше даты начала")
            return
        }
        _form.update { it.copy(saving = true) }
        launch {
            val result = repository.createProject(
                NewProject(f.title.trim(), f.type!!.title, f.dateStart!!, f.dateEnd, f.recipient!!.title, f.source.trim(), f.category!!.title, f.image),
            )
            _form.update { it.copy(saving = false) }
            if (result.dataOrReport() != null) {
                analytics.event("project_created")
                onCreated()
            }
        }
    }
}

@Composable
fun CreateProjectScreen(onCreated: () -> Unit) {
    val vm = matuleViewModel { CreateProjectViewModel(it.projectRepository, it.analytics, it.messages) }
    val form by vm.form.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var photoSheet by rememberSaveable { mutableStateOf(false) }
    var cameraUri by rememberSaveable { mutableStateOf<String?>(null) }

    fun accept(uri: Uri, source: String) = scope.launch {
        readImage(context, uri)?.let { vm.onImage(it, uri.toString(), source) }
    }

    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { accept(it, "gallery") }
    }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        if (saved) cameraUri?.let { accept(Uri.parse(it), "camera") }
    }

    ScrollScreen {
        Text(
            "Создать проект",
            style = MatuleTheme.typography.title2Semibold,
            color = MatuleTheme.colors.black,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = MatuleDimens.l),
        )
        androidx.compose.foundation.layout.Column(verticalArrangement = Arrangement.spacedBy(MatuleDimens.l)) {
            MatuleSelect(typeOptions, form.type, vm::onType, label = "Тип", placeholder = "Выберите тип")
            MatuleInput(
                form.title, vm::onTitle,
                label = "Название проекта", placeholder = "Введите имя",
                modifier = Modifier.trackOnBlur { vm.track("title") },
            )
            DateField(form.dateStart, vm::onDateStart, label = "Дата начала", placeholder = "--.--.----")
            DateField(form.dateEnd, vm::onDateEnd, label = "Дата Окончания", placeholder = "--.--.----")
            MatuleSelect(recipientOptions, form.recipient, vm::onRecipient, label = "Кому", placeholder = "Выберите кому")
            MatuleInput(
                form.source, vm::onSource,
                label = "Источник описания", placeholder = "example.com",
                keyboardType = KeyboardType.Uri,
                modifier = Modifier.trackOnBlur { vm.track("source") },
            )
            MatuleSelect(categoryOptions, form.category, vm::onCategory, label = "Категория", placeholder = "Выберите категорию")
        }
        Spacer(Modifier.height(MatuleDimens.xl))
        Box(
            Modifier
                .align(Alignment.CenterHorizontally)
                .size(width = 228.dp, height = 216.dp)
                .clip(RoundedCornerShape(MatuleDimens.cardRadius))
                .background(MatuleTheme.colors.inputBackground)
                .clickable { photoSheet = true },
            contentAlignment = Alignment.Center,
        ) {
            if (form.imagePreview != null) {
                AsyncImage(form.imagePreview, "Фото проекта", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else {
                MatuleIcon(MatuleIcons.Plus, size = 56.dp, tint = MatuleTheme.colors.description)
            }
        }
        Spacer(Modifier.height(MatuleDimens.xl))
        MatuleButton("Подтвердить", { vm.submit(onCreated) }, Modifier.fillMaxWidth(), enabled = !form.saving)
        Spacer(Modifier.height(MatuleDimens.l))
    }

    if (photoSheet) {
        MatuleBottomSheet(onDismiss = { photoSheet = false }, title = "Добавить фото") {
            PhotoOption(MatuleIcons.Camera, "Сделать фото") {
                photoSheet = false
                val uri = newCameraUri(context)
                cameraUri = uri.toString()
                camera.launch(uri)
            }
            PhotoOption(MatuleIcons.Gallery, "Выбрать из галереи") {
                photoSheet = false
                gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
        }
    }
}

@Composable
private fun PhotoOption(icon: MatuleIcons, title: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MatuleDimens.l),
    ) {
        MatuleIcon(icon, size = 24.dp, tint = MatuleTheme.colors.accent)
        Text(title, style = MatuleTheme.typography.headlineRegular, color = MatuleTheme.colors.black)
    }
}

/** Событие при потере фокуса полем (пользователь закончил ввод). */
@Composable
private fun Modifier.trackOnBlur(onBlur: () -> Unit): Modifier {
    val focused = remember { mutableStateOf(false) }
    return onFocusChanged { state ->
        if (focused.value && !state.hasFocus) onBlur()
        focused.value = state.hasFocus
    }
}

/** Файл для снимка камеры в кэше приложения, доступный камере через FileProvider. */
private fun newCameraUri(context: Context): Uri {
    val dir = File(context.cacheDir, "camera").apply { mkdirs() }
    val file = File(dir, "project_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.files", file)
}

private suspend fun readImage(context: Context, uri: Uri): PickedImage? = withContext(Dispatchers.IO) {
    val resolver = context.contentResolver
    val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return@withContext null
    val mime = resolver.getType(uri) ?: "image/jpeg"
    val ext = if (mime.endsWith("png")) "png" else "jpg"
    PickedImage("project.$ext", mime, bytes)
}
