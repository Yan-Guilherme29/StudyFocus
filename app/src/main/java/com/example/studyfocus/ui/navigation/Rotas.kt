package com.example.studyfocus.ui.navigation

object Rotas {

    const val LOGIN = "login"
    const val HOME = "home"
    const val DISCIPLINAS = "disciplinas"
    const val DETALHE_DISCIPLINA = "detalhe_disciplina/{id}"
    const val TAREFAS = "tarefas"
    const val NOVA_TAREFA = "nova_tarefa"
    const val EDITAR_TAREFA = "editar_tarefa/{id}"
    const val NOVA_SESSAO = "nova_sessao"
    const val FOCO_ATIVO = "foco_ativo"
    const val REVISAO_DIARIA = "revisao_diaria"
    const val ESTATISTICAS = "estatisticas"

    const val CADASTRO = "cadastro"

    const val EDITAR_DISCIPLINA = "editar_disciplina/{id}"

    const val NOVA_DISCIPLINA = "nova"

    // Id especial que significa "estou criando uma tarefa nova"
    const val NOVA_TAREFA_ID = "nova"

    fun detalheDisciplina(id: String) = "detalhe_disciplina/$id"

    fun editarDisciplina(id: String) = "editar_disciplina/$id"

    fun editarTarefa(id: String) = "editar_tarefa/$id"

}