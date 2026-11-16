package es.resuacode.todo.ui.screens.main

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.ViewModel
import es.resuacode.todo.data.TodoItem
import es.resuacode.todo.data.todoIniciales
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update


data class UiState(
    val todoList : List<TodoItem> = listOf<TodoItem>(),
    val totalMarcados : Int = 0,
    val showDeleteDialog: Boolean = false,
    val messageBorrado: String = "",
    val itemToDelete: TodoItem? = null,
    val isDeleteAll: Boolean = false
)

class MainScreenViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(UiState())
    val uiState = _uiState.asStateFlow()

    init {
        _uiState.value = _uiState.value.copy(todoList = todoIniciales)
        totalMarcadas()
    }

    /*
    fun updateNewItemText(newText: String) {
        _uiState.update { _uiState.value.copy(newItemText = newText) }
    }
    */


    // Versión con un único uiState y machacando la lista
    /*
    fun addItem(context: Context) {
        if (_uiState.value.newItemText.isBlank()) {
            Toast.makeText(context, "No puedes añadir tareas vacías", Toast.LENGTH_SHORT).show()
        } else {
            _uiState.update {
                _uiState.value.copy(
                    todoList = _uiState.value.todoList + TodoItem(_uiState.value.newItemText),
                    newItemText = ""
                )
            }
        }
    }

     */

    fun addItem(tarea: String) {
        _uiState.value = _uiState.value.copy(todoList = _uiState.value.todoList + TodoItem(tarea, false))
    }

    fun detele(item: TodoItem) {
        _uiState.value = _uiState.value.copy(todoList = _uiState.value.todoList.toMutableStateList().apply { remove(item) })
        totalMarcadas()
    }

    fun cambiarCompletado(item: TodoItem) {
        _uiState.value = _uiState.value.copy(
                todoList = _uiState.value.todoList.map {
                    if (it.tarea == item.tarea) {
                        it.copy( completado = !it.completado)
                    } else {
                        it
                    }
                }
            )
        totalMarcadas()
    }

    fun mostrarDialogoBorrado(message: String, mostrar: Boolean, item: TodoItem? = null, deleteAll: Boolean = false) {
        _uiState.value = _uiState.value.copy(
            messageBorrado = message,
            showDeleteDialog = mostrar,
            itemToDelete = item,
            isDeleteAll = deleteAll
        )
    }

    fun aceptarBorrado() {
        if (_uiState.value.isDeleteAll) {
            borrarMarcados()
        } else {
            _uiState.value.itemToDelete?.let {
                detele(it)
            }
        }
        mostrarDialogoBorrado("", false)
    }

    fun cancelarBorrado() {
        mostrarDialogoBorrado("", false)
    }

    fun totalMarcadas() {
        _uiState.value = _uiState.value.copy(totalMarcados = _uiState.value.todoList.count { it.completado })
    }

    fun borrarMarcados() {
        _uiState.value = _uiState.value.copy(
            todoList = _uiState.value.todoList.filter { !it.completado }
        )
        totalMarcadas()
    }
}