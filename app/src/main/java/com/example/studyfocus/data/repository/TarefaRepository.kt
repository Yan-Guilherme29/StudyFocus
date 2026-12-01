package com.example.studyfocus.data.repository

import com.example.studyfocus.data.model.Tarefa
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class TarefaRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private fun colecao() = db.collection("usuarios")
        .document(auth.currentUser?.uid ?: throw IllegalStateException("Usuário não está logado"))
        .collection("tarefas")

    suspend fun listar(): List<Tarefa> {
        val resultado = colecao().orderBy("prazo").get().await()
        return resultado.documents.mapNotNull { doc ->
            doc.toObject(Tarefa::class.java)?.copy(id = doc.id)
        }
    }

    suspend fun salvar(tarefa: Tarefa) {
        val doc = if (tarefa.id.isBlank()) {
            colecao().document()
        } else {
            colecao().document(tarefa.id)
        }
        doc.set(tarefa.copy(id = doc.id)).await()
    }

    suspend fun excluir(id: String) {
        colecao().document(id).delete().await()
    }
}