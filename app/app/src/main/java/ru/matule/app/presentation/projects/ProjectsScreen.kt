package ru.matule.app.presentation.projects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.matule.app.domain.model.Project
import ru.matule.app.domain.repository.ProjectRepository
import ru.matule.app.presentation.common.BaseViewModel
import ru.matule.app.presentation.common.EmptyText
import ru.matule.app.presentation.common.Formatters
import ru.matule.app.presentation.common.Loading
import ru.matule.app.presentation.common.MessageBus
import ru.matule.app.presentation.common.matuleViewModel
import ru.matule.uikit.components.HeaderStyle
import ru.matule.uikit.components.MatuleHeader
import ru.matule.uikit.components.ProjectCard
import ru.matule.uikit.icons.MatuleIcons
import ru.matule.uikit.theme.MatuleDimens

/** «Список проектов». */
class ProjectsViewModel(private val repository: ProjectRepository, messages: MessageBus) : BaseViewModel(messages) {
    private val _projects = MutableStateFlow<List<Project>?>(null)
    val projects: StateFlow<List<Project>?> = _projects.asStateFlow()

    fun load() = launch {
        repository.getProjects().dataOrReport()?.let { _projects.value = it } ?: run { if (_projects.value == null) _projects.value = emptyList() }
    }
}

@Composable
fun ProjectsScreen(onCreate: () -> Unit, onOpen: (String) -> Unit) {
    val vm = matuleViewModel { ProjectsViewModel(it.projectRepository, it.messages) }
    val projects by vm.projects.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.load() }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        MatuleHeader("Проекты", style = HeaderStyle.Compact, actionIcon = MatuleIcons.Plus, onAction = onCreate)
        LazyColumn(contentPadding = PaddingValues(MatuleDimens.screenPadding), verticalArrangement = Arrangement.spacedBy(MatuleDimens.l)) {
            when {
                projects == null -> item { Loading() }
                projects!!.isEmpty() -> item { EmptyText("У вас пока нет проектов. Нажмите «+», чтобы создать первый") }
                else -> items(projects!!, key = { it.id }) { project ->
                    ProjectCard(project.title, Formatters.since(project.created), onOpen = { onOpen(project.id) })
                }
            }
        }
    }
}
