package com.jatmiko.todoapp.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener
import com.jatmiko.todoapp.model.Todo
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class TodoRepository {
    private val db = FirebaseDatabase.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private fun userTodosRef(): DatabaseReference {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User tidak login, tidak dapat mengakses database")
        return db.getReference("todos").child(uid)
    }

    fun createTodo(title: String, priority: String = "medium") {
        val ref = userTodosRef().push()
        val todo = Todo(
            id = ref.key ?: "",
            title = title.trim(),
            priority = priority
        )
        ref.setValue(todo)
    }

    fun toggleDone(todoId: String, currentDone: Boolean) {
        userTodosRef().child(todoId).apply {
            child("done").setValue(!currentDone)
            child("updatedAt").setValue(ServerValue.TIMESTAMP)
        }
    }

    fun updateTitle(todoId: String, newTitle: String) {
        val updates = mapOf(
            "title" to newTitle.trim(),
            "updatedAt" to ServerValue.TIMESTAMP
        )
        userTodosRef().child(todoId).updateChildren(updates)
    }

    fun deleteTodo(todoId: String) {
        userTodosRef().child(todoId).removeValue()
    }

    fun getTodos(): Flow<List<Todo>> = callbackFlow {
        val ref = userTodosRef()
        val listener = ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val todos = snapshot.children.mapNotNull { child ->
                    child.getValue(Todo::class.java)?.copy(id = child.key ?: "")
                }.sortedByDescending { it.createdAt }

                trySend(todos)
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        })

        awaitClose {
            ref.removeEventListener(listener)
        }
    }
}