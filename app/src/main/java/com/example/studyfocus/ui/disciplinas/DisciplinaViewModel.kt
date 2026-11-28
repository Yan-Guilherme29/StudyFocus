package com.example.studyfocus.ui.disciplinas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyfocus.data.model.Disciplina
import com.example.studyfocus.data.repository.DisciplinaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DisciplinasUiState(
    val carregando: Boolean = false,
    val disciplinas: List<Disciplina> = emptyList(),
    val erro: String? = null
)

class DisciplinaViewModel(
    private val repository: DisciplinaRepository = DisciplinaRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(DisciplinasUiState())
    val estado: StateFlow<DisciplinasUiState> = _estado.asStateFlow()

    fun carregar() {
        viewModelScope.launch {
            _estado.update { it.copy(carregando = true, erro = null) }
            try {
                val lista = repository.listar()
                _estado.update { it.copy(carregando = false, disciplinas = lista) }
            } catch (e: Exception) {
                _estado.update {
                    it.copy(carregando = false, erro = "Não foi possível carregar as disciplinas.")
                }
            }
        }
    }

    fun salvar(disciplina: Disciplina, onSucesso: () -> Unit) {
        viewModelScope.launch {
            _estado.update { it.copy(carregando = true) }

            try {
                repository.salvar(disciplina)
                carregar()
                onSucesso()

            } catch (e: Exception) {
                _estado.update {
                    it.copy(carregando = false, erro = "Não foi possível salvar a disciplina.")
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
                    it.copy(carregando = false, erro = "Não foi possível excluir a disciplina.")
                }
            }
        }
    }
    }


