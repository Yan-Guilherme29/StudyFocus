package com.example.studyfocus.data.repository

import com.example.studyfocus.data.model.Disciplina
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await


class DisciplinaRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {


    private fun colecao() = db.collection("usuarios")
        .document(auth.currentUser?.uid ?: throw IllegalStateException("Usuário não está logado"))
        .collection("disciplinas")


    suspend fun listar(): List<Disciplina> {
        val resultado = colecao().orderBy("nome").get().await()
        return resultado.documents.mapNotNull { doc ->
            doc.toObject(Disciplina::class.java)?.copy(id = doc.id)
        }
    }


    suspend fun salvar(disciplina: Disciplina) {
        val doc = if (disciplina.id.isBlank()) {
            colecao().document()
        } else {
            colecao().document(disciplina.id)
        }
        doc.set(disciplina.copy(id = doc.id)).await()
    }

    suspend fun excluir(id: String) {
        colecao().document(id).delete().await()
    }
}