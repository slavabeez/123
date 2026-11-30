package ru.matule.app.presentation.projects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.matule.app.domain.model.Project
import ru.matule.app.domain.repository.ProjectRepository
import ru.matule.app.domain.repository.SettingsRepository
import ru.matule.app.domain.service.ReminderScheduler
import ru.matule.app.presentation.common.BaseViewModel
import ru.matule.app.presentation.common.Formatters
import ru.matule.app.presentation.common.Loading
import ru.matule.app.presentation.common.MessageBus
import ru.matule.app.presentation.common.matuleViewModel
import ru.matule.uikit.components.HeaderStyle
import ru.matule.uikit.components.MatuleCard
import ru.matule.uikit.components.MatuleHeader
import ru.matule.uikit.theme.MatuleDimens
import ru.matule.uikit.theme.MatuleTheme

/**
 * Открытый проект. Любое действие на экране перезапускает трёхминутный таймер:
 * если пользователь бездействует в проекте 3 минуты, приходит локальное уведомление.
 */
class ProjectDetailsViewModel(
    private val id: String,
    private val repository: ProjectRepository,
    private val settings: SettingsRepository,
    private val reminders: ReminderScheduler,
    messages: MessageBus,
) : BaseViewModel(messages) {
    private val _project = MutableStateFlow<Project?>(null)
    val project: StateFlow<Project?> = _project.asStateFlow()
    private var lastActivity = 0L

    init {
        launch {
            repository.getProject(id).dataOrReport()?.let {
                _project.value = it
                settings.saveLastOpenedProject(it.id, it.title)
                onActivity()
            }
        }
    }

    /** Действие пользователя в проекте; перепланирование не чаще раза в 5 секунд. */
    fun onActivity() {
        val project = _project.value ?: return
        val now = System.currentTimeMillis()
        if (now - lastActivity < 5_000) return
        lastActivity = now
        reminders.scheduleProjectInactivity(project.id, project.title)
    }
}

@Composable
fun ProjectDetailsScreen(id: String, onBack: () -> Unit) {
    val vm = matuleViewModel(key = "project_$id") {
        ProjectDetailsViewModel(id, it.projectRepository, it.settingsRepository, it.reminders, it.messages)
    }
    val project by vm.project.collectAsStateWithLifecycle()

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent(PointerEventPass.Initial)
                        vm.onActivity()
                    }
                }
            },
    ) {
        MatuleHeader(project?.title ?: "Проект", style = HeaderStyle.Compact, onBack = onBack)
        val p = project ?: return@Column Loading()
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(MatuleDimens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(MatuleDimens.l),
        ) {
            if (p.imageUrl != null) {
                AsyncImage(
                    p.imageUrl, p.title,
                    Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(MatuleDimens.cardRadius)),
                    contentScale = ContentScale.Crop,
                )
            }
            MatuleCard {
                Field("Тип", p.type)
                Field("Дата начала", p.dateStart?.let(Formatters::longDate).orEmpty())
                Field("Дата окончания", p.dateEnd?.let(Formatters::longDate).orEmpty())
                Field("Кому", p.recipient)
                Field("Категория", p.category)
                Field("Источник описания", p.descriptionSource)
                Text(Formatters.since(p.created), style = MatuleTheme.typography.captionSemibold, color = MatuleTheme.colors.placeholder)
            }
        }
    }
}

@Composable
private fun Field(label: String, value: String) {
    Text(label, style = MatuleTheme.typography.caption2Regular, color = MatuleTheme.colors.description)
    Text(value, style = MatuleTheme.typography.headlineMedium, color = MatuleTheme.colors.black)
    Spacer(Modifier.height(MatuleDimens.m))
}
