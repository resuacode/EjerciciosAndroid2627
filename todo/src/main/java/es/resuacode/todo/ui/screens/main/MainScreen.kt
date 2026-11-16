package es.resuacode.todo.ui.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import es.resuacode.todo.R
import es.resuacode.todo.data.TodoItem
import es.resuacode.todo.ui.utils.AlertBorrado
import es.resuacode.todo.ui.utils.TodoTopAppBar


@Composable
fun MainScreen(
    nuevaTarea: String?,
    tareaConsumida: () -> Unit,
    onGoToAdd: () -> Unit,
    viewModel: MainScreenViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TodoTopAppBar() },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onGoToAdd
            ) {
                Icon(
                    painterResource(R.drawable.add_24px),
                    contentDescription = "add icon"
                )
            }
        },
        bottomBar = {
            MainScreenBottomBar(
                marcadas = uiState.totalMarcados,
                mostrarDialogo = { txt, bool, item, all -> viewModel.mostrarDialogoBorrado(txt, bool, item, all) }
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        MainScreenContent(
            nuevaTarea = nuevaTarea,
            tareaConsumida = tareaConsumida,
            paddingValues = innerPadding,
            uiState = uiState,
            viewModel = viewModel
        )

        if (uiState.showDeleteDialog) {
            AlertBorrado(
                message = uiState.messageBorrado,
                onAccept = {
                    viewModel.aceptarBorrado()
                },
                onDismissRequest = {
                    viewModel.cancelarBorrado()
                }
            )
        }
    }
}

@Composable
fun MainScreenBottomBar(
    marcadas: Int,
    mostrarDialogo: (String, Boolean, TodoItem?, Boolean) -> Unit,
) {
    BottomAppBar(
        contentColor = MaterialTheme.colorScheme.onPrimary,
        containerColor = MaterialTheme.colorScheme.primary,
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            Text("Tareas completadas: $marcadas")
            Button(
                onClick = { mostrarDialogo("¿Borrar las tareas completadas?", true, null, true) },
                enabled = marcadas > 0,
                colors = ButtonColors(
                    contentColor = MaterialTheme.colorScheme.onTertiary,
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    disabledContainerColor = MaterialTheme.colorScheme.inverseSurface,
                    disabledContentColor = MaterialTheme.colorScheme.inverseOnSurface,
                )
            ) {
                Text("Borrar todo")
            }
        }
    }
}

@Composable
fun MainScreenContent(
    nuevaTarea: String?,
    tareaConsumida: () -> Unit,
    paddingValues: PaddingValues,
    uiState: UiState,
    viewModel: MainScreenViewModel,
) {
    val context = LocalContext.current

    // Reaccionar en caso de que llegue una nueva tarea
    LaunchedEffect(nuevaTarea) {
        if (!nuevaTarea.isNullOrBlank()) {
            viewModel.addItem(nuevaTarea)
            tareaConsumida()
        }
    }

    Column(
        modifier = Modifier.padding(paddingValues),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Lista de tareas",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.size(16.dp))
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            items(uiState.todoList) { item ->
                ItemRow(
                    todo = item.tarea,
                    checked = item.completado,
                    cambiarCompletado = {
                        viewModel.cambiarCompletado(item = item)
                    },
                    item = item,
                    mostrarDialogo = { txt, bool, itemTarget, all -> viewModel.mostrarDialogoBorrado(txt, bool, itemTarget, all) }
                )
            }
        }
    }
}

@Composable
fun ItemRow(
    todo: String,
    checked: Boolean,
    cambiarCompletado: (Boolean) -> Unit,
    item: TodoItem,
    mostrarDialogo: (String, Boolean, TodoItem?, Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp)
            .background(MaterialTheme.colorScheme.tertiary)
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            todo,
            modifier = Modifier
                .padding(4.dp)
                .weight(0.6f),
            color = MaterialTheme.colorScheme.onTertiary,
            textDecoration =
                if (checked) TextDecoration.LineThrough
                else TextDecoration.None,
        )
        Row(
            modifier = Modifier.weight(0.4f)
        ) {
            IconButton(
                onClick = {} // TODO
            ) {
                Icon(
                    painterResource(R.drawable.edit),
                    contentDescription = "edit icon",
                    tint = MaterialTheme.colorScheme.onTertiary
                )
            }
            Checkbox(
                checked = checked,
                onCheckedChange = cambiarCompletado
            )
            IconButton(
                onClick = { mostrarDialogo("¿Borrar la tarea \"$todo\"?", true, item, false) }
            ) {
                Icon(
                    painterResource(R.drawable.delete),
                    contentDescription = "delete icon",
                    tint = MaterialTheme.colorScheme.onTertiary
                    )
            }
        }
    }
}
