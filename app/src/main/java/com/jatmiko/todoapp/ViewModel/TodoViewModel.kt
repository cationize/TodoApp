package com.jatmiko.todoapp.ViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jatmiko.todoapp.model.Todo
import com.jatmiko.todoapp.repository.TodoRepository
import kotlinx.coroutines.flow.*

class TodoViewModel : ViewModel() {
    private val repo = TodoRepository()

    val todos: StateFlow<List<Todo>> = repo.getTodos()
        .catch { emit(emptyList()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    private val _opState = MutableStateFlow<String?>(null)
    val opState: StateFlow<String?> = _opState.asStateFlow()

    fun createTodo(title: String, priority: String) {
        if (title.isBlank()) {
            _opState.value = "Judul todo tidak boleh kosong"
            return
        }
        if (title.length > 200) {
            _opState.value = "Judul terlalu panjang (maksimal 200 karakter)"
            return
        }
        repo.createTodo(title, priority)
    }

    fun toggleDone(todoId: String, done: Boolean) = repo.toggleDone(todoId, done)

    fun updateTitle(todoId: String, title: String) = repo.updateTitle(todoId, title)

    fun deleteTodo(todoId: String) = repo.deleteTodo(todoId)

    fun clearOpState() {
        _opState.value = null
    }
}