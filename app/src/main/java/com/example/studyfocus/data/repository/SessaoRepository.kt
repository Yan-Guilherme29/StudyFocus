package com.example.studyfocus.data.repository

import com.example.studyfocus.data.model.SessaoEstudo
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class SessaoRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    // Caminho: usuarios/{uid do usuário logado}/sessoes
    private fun colecao() = db.collection("usuarios")
        .document(auth.currentUser?.uid ?: throw IllegalStateException("Usuário não está logado"))
        .collection("sessoes")

    // Id vazio: o Firestore cria uma ficha nova. Id preenchido: atualiza a ficha.
    suspend fun salvar(sessao: SessaoEstudo) {
        val doc = if (sessao.id.isBlank()) {
            colecao().document()
        } else {
            colecao().document(sessao.id)
        }
        doc.set(sessao.copy(id = doc.id)).await()
    }

    // Sem ordenar: a ordem fica para a etapa das estatísticas.
    suspend fun listar(): List<SessaoEstudo> {
        val resultado = colecao().get().await()
        return resultado.documents.mapNotNull { doc ->
            doc.toObject(SessaoEstudo::class.java)?.copy(id = doc.id)
        }
    }
}
