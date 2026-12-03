package com.example.studyfocus.ui.sessao

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyfocus.data.model.SessaoEstudo
import com.example.studyfocus.data.repository.SessaoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.ceil

// Os dados escolhidos na tela Nova Sessão, que a tela Foco Ativo vai usar.
data class SessaoAtual(
    val disciplinaId: String = "",
    val nomeDisciplina: String = "",
    val tarefaId: String? = null,
    val tituloTarefa: String? = null,
    val duracaoMin: Int = 50
)

data class SessaoUiState(
    val sessaoAtual: SessaoAtual? = null,
    val carregando: Boolean = false,
    val erro: String? = null,
    val sessoes: List<SessaoEstudo> = emptyList()
)

class SessaoViewModel(
    private val repository: SessaoRepository = SessaoRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(SessaoUiState())
    val estado: StateFlow<SessaoUiState> = _estado.asStateFlow()

    // Chamado quando o usuário toca em Iniciar na tela Nova Sessão.
    // Também libera o botão Concluir para a sessão nova.
    fun iniciar(sessao: SessaoAtual) {
        _estado.update { it.copy(sessaoAtual = sessao, carregando = false, erro = null) }
    }

    // Chamado quando o usuário toca em Concluir na tela Foco Ativo.
    fun concluir(segundosEstudados: Int, inicioMs: Long, onSucesso: () -> Unit) {
        // Toque repetido enquanto grava (ou depois de gravar): ignora.
        if (_estado.value.carregando) return
        _estado.update { it.copy(carregando = true, erro = null) }

        val atual = _estado.value.sessaoAtual
        viewModelScope.launch {
            try {
                // Só grava se houve sessão em andamento e pelo menos 1 segundo estudado.
                if (atual != null && segundosEstudados > 0) {
                    val sessao = SessaoEstudo(
                        disciplinaId = atual.disciplinaId,
                        tarefaId = atual.tarefaId,
                        inicio = inicioMs,
                        // O model guarda minutos (Int). Arredonda para cima:
                        // 20 segundos viram 1 minuto e 50 minutos continuam 50.
                        duracaoMin = ceil(segundosEstudados / 60f).toInt()
                    )
                    repository.salvar(sessao)
                }

                // O carregando continua true de propósito: a volta ao Home tem
                // animação e, sem isso, dava para tocar no Concluir de novo e
                // gravar a sessão duas vezes. O iniciar() libera na próxima sessão.
                onSucesso()
            } catch (e: Exception) {
                _estado.update {
                    it.copy(carregando = false, erro = "Não foi possível salvar a sessão.")
                }
            }
        }
    }
    fun carregar() {
        viewModelScope.launch {
            try {
                val lista = repository.listar()
                _estado.update {
                    it.copy(sessoes = lista)
                }
            } catch (e: Exception) {
                _estado.update {
                    it.copy(erro = "Não foi possível carregar as sessões.")
                }
            }
        }
    }
}
