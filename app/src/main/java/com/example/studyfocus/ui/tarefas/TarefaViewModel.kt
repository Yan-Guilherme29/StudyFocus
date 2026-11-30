package com.example.studyfocus.ui.tarefas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyfocus.data.model.Tarefa
import com.example.studyfocus.data.repository.TarefaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TarefasUiState(
    val carregando: Boolean = false,
    val tarefas: List<Tarefa> = emptyList(),
    val erro: String? = null
)

class TarefaViewModel(
    private val repository: TarefaRepository = TarefaRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(TarefasUiState())
    val estado: StateFlow<TarefasUiState> = _estado.asStateFlow()

    fun carregar() {
        viewModelScope.launch {
            _estado.update { it.copy(carregando = true, erro = null) }
            try {
                val lista = repository.listar()
                _estado.update { it.copy(carregando = false, tarefas = lista) }
            } catch (e: Exception) {
                _estado.update {
                    it.copy(carregando = false, erro = "Não foi possível carregar as tarefas.")
                }
            }
        }
    }

    fun salvar(tarefa: Tarefa, onSucesso: () -> Unit) {
        viewModelScope.launch {
            _estado.update { it.copy(carregando = true) }
            try {
                repository.salvar(tarefa)
                carregar()
                onSucesso()
            } catch (e: Exception) {
                _estado.update {
                    it.copy(carregando = false, erro = "Não foi possível salvar a tarefa.")
                }
            }
        }
    }

    fun excluir(id: String, onSucesso: () -> Unit) {
        viewModelScope.launch {
            _estado.update { it.copy(carregando = true) }
            try {
                repository.excluir(id)
                carregar()
                onSucesso()
            } catch (e: Exception) {
                _estado.update {
                    it.copy(carregando = false, erro = "Não foi possível excluir a tarefa.")
                }
            }
        }
    }
}