package com.example.studyfocus.ui.home

import com.example.studyfocus.data.model.SessaoEstudo
import com.example.studyfocus.data.model.StatusTarefa
import com.example.studyfocus.data.model.Tarefa
import java.util.Calendar
import java.util.TimeZone

data class ResumoSemanal(
    val pendentes: Int = 0,
    val concluidas: Int = 0,
    val total: Int = 0,
    val sessoes: Int = 0,
    val minutosEstudados: Int = 0
)

private const val SETE_DIAS = 7 * 24 * 60 * 60 * 1000L

// Segunda-feira 00:00 da semana de "instante", contando o dia no fuso dado
private fun inicioDaSemana(instante: Long, fuso: TimeZone): Long {
    val cal = Calendar.getInstance(fuso)
    cal.timeInMillis = instante
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    while (cal.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) {
        cal.add(Calendar.DAY_OF_MONTH, -1)
    }
    return cal.timeInMillis
}

fun calcularResumoSemanal(
    tarefas: List<Tarefa>,
    sessoes: List<SessaoEstudo>,
    agora: Long
): ResumoSemanal {
    // Tarefas: o prazo é um dia guardado em UTC. Somar o desvio do fuso faz o
    // "hoje" do aparelho cair no mesmo dia quando lido em UTC.
    val agoraComoUtc = agora + TimeZone.getDefault().getOffset(agora)
    val inicioTarefas = inicioDaSemana(agoraComoUtc, TimeZone.getTimeZone("UTC"))
    val fimTarefas = inicioTarefas + SETE_DIAS

    // Sessões: "inicio" é o instante real, então a semana é no fuso do aparelho.
    val inicioSessoes = inicioDaSemana(agora, TimeZone.getDefault())
    val fimSessoes = inicioSessoes + SETE_DIAS

    val tarefasDaSemana = tarefas.filter { it.prazo >= inicioTarefas && it.prazo < fimTarefas }
    val sessoesDaSemana = sessoes.filter { it.inicio >= inicioSessoes && it.inicio < fimSessoes }

    return ResumoSemanal(
        pendentes = tarefasDaSemana.count { it.status != StatusTarefa.CONCLUIDA },
        concluidas = tarefasDaSemana.count { it.status == StatusTarefa.CONCLUIDA },
        total = tarefasDaSemana.size,
        sessoes = sessoesDaSemana.size,
        minutosEstudados = sessoesDaSemana.sumOf { it.duracaoMin }
    )
}