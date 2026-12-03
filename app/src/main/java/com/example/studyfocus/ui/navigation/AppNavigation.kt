package com.example.studyfocus.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.studyfocus.data.model.Disciplina
import com.example.studyfocus.data.model.Tarefa
import com.example.studyfocus.data.repository.AuthRepository
import com.example.studyfocus.ui.disciplinas.DetalheDisciplinaScreen
import com.example.studyfocus.ui.disciplinas.DisciplinaViewModel
import com.example.studyfocus.ui.disciplinas.DisciplinasScreen
import com.example.studyfocus.ui.disciplinas.EditarDisciplinaScreen
import com.example.studyfocus.ui.home.HomeScreen
import com.example.studyfocus.ui.login.AuthViewModel
import com.example.studyfocus.ui.login.CadastroScreen
import com.example.studyfocus.ui.login.LoginScreen
import com.example.studyfocus.ui.revisao.RevisaoDiariaScreen
import com.example.studyfocus.ui.sessao.FocoAtivoScreen
import com.example.studyfocus.ui.sessao.NovaSessaoScreen
import com.example.studyfocus.ui.sessao.SessaoAtual
import com.example.studyfocus.ui.sessao.SessaoViewModel
import com.example.studyfocus.ui.tarefas.EditarTarefaScreen
import com.example.studyfocus.ui.tarefas.NovaTarefaScreen
import com.example.studyfocus.ui.tarefas.TarefaViewModel
import com.example.studyfocus.ui.tarefas.TarefasScreen
import com.example.studyfocus.data.model.StatusTarefa

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val disciplinaViewModel: DisciplinaViewModel = viewModel()
    val tarefaViewModel: TarefaViewModel = viewModel()
    val sessaoViewModel: SessaoViewModel = viewModel()
    val inicio = remember {
        if (AuthRepository().usuarioLogado) {
            Rotas.HOME
        } else {
            Rotas.LOGIN
        }
    }

    val entradaAtual by navController.currentBackStackEntryAsState()
    val rotaAtual = entradaAtual?.destination?.route

    Scaffold(
        bottomBar = {
            if (rotaAtual != Rotas.LOGIN && rotaAtual != Rotas.CADASTRO) {
                BarraInferior(
                    rotaSelecionada = abaDaRota(rotaAtual),
                    onItemClick = { rota ->
                        navController.navigate(rota) {
                            popUpTo(Rotas.HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = inicio,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Rotas.LOGIN) {
                val authViewModel: AuthViewModel = viewModel()

                val estado by authViewModel.estado.collectAsState()

                LaunchedEffect(estado.autenticado) {
                    if (estado.autenticado) {
                        navController.navigate(Rotas.HOME) {
                            popUpTo(Rotas.LOGIN) { inclusive = true }
                        }
                    }
                }

                LoginScreen(
                    carregando = estado.carregando,
                    erro = estado.erro,
                    onEntrarClick = { email, senha -> authViewModel.entrar(email, senha) },
                    onCriarContaClick = { navController.navigate(Rotas.CADASTRO) }
                )
            }

            composable(Rotas.CADASTRO) {
                val authViewModel: AuthViewModel = viewModel()
                val estado by authViewModel.estado.collectAsState()

                LaunchedEffect(estado.autenticado) {
                    if (estado.autenticado) {
                        navController.navigate(Rotas.HOME) {
                            popUpTo(Rotas.LOGIN) { inclusive = true }
                        }
                    }
                }

                CadastroScreen(
                    carregando = estado.carregando,
                    erro = estado.erro,
                    // O Cadastro entrega 3 valores: nome, e-mail e senha.
                    onCriarContaClick = { nome, email, senha ->
                        authViewModel.cadastrar(
                            nome,
                            email,
                            senha
                        )
                    },
                    onJaTenhoContaClick = { navController.popBackStack() }
                )
            }

            composable(Rotas.HOME) {
                LaunchedEffect(Unit) {
                    tarefaViewModel.carregar()
                    sessaoViewModel.carregar()
                    disciplinaViewModel.carregar()
                }
                val estadoTarefas by tarefaViewModel.estado.collectAsState()
                val estadoSessoes by sessaoViewModel.estado.collectAsState()
                val estadoDisciplinas by disciplinaViewModel.estado.collectAsState()
                val nomeUsuario = remember { AuthRepository().nomeUsuario }

                HomeScreen(
                    nomeUsuario = nomeUsuario,
                    tarefas = estadoTarefas.tarefas,
                    disciplinas = estadoDisciplinas.disciplinas,
                    sessoes = estadoSessoes.sessoes,
                    onTarefasClick = { navController.navigate(Rotas.TAREFAS) },
                    onEstatisticasClick = { navController.navigate(Rotas.ESTATISTICAS) },
                    onRevisarClick = { navController.navigate(Rotas.REVISAO_DIARIA) },
                    onDisciplinaClick = { id -> navController.navigate(Rotas.detalheDisciplina(id)) }
                )
            }

            composable(Rotas.DISCIPLINAS) {

                LaunchedEffect(Unit) { disciplinaViewModel.carregar() }


                val estadoDisciplinas by disciplinaViewModel.estado.collectAsState()

                DisciplinasScreen(
                    disciplinas = estadoDisciplinas.disciplinas,
                    carregando = estadoDisciplinas.carregando,
                    erro = estadoDisciplinas.erro,

                    onNovaDisciplinaClick = {
                        navController.navigate(Rotas.editarDisciplina(Rotas.NOVA_DISCIPLINA))
                    },

                    onDisciplinaClick = { id ->
                        navController.navigate(Rotas.detalheDisciplina(id))
                    }
                )
            }

            composable(
                route = Rotas.DETALHE_DISCIPLINA,

                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { backStackEntry ->

                val id = backStackEntry.arguments?.getString("id") ?: ""

                val estado by disciplinaViewModel.estado.collectAsState()

                val estadoTarefas by tarefaViewModel.estado.collectAsState()


                LaunchedEffect(Unit) {
                    if (estado.disciplinas.isEmpty()) disciplinaViewModel.carregar()
                    tarefaViewModel.carregar()
                }

                val disciplina = estado.disciplinas.firstOrNull { it.id == id }
                val tarefasAtivas =
                    estadoTarefas.tarefas.filter { it.disciplinaId == id && it.status != StatusTarefa.CONCLUIDA }

                DetalheDisciplinaScreen(

                    disciplina = disciplina
                        ?: Disciplina(nome = if (estado.carregando) "Carregando..." else "Disciplina não encontrada"),
                    tarefas = tarefasAtivas,
                    flashcards = emptyList(),
                    onVoltarClick = { navController.popBackStack() },
                    onVerTodasTarefasClick = { navController.navigate(Rotas.TAREFAS) },
                    onRevisarClick = { navController.navigate(Rotas.REVISAO_DIARIA) },

                    onEditarClick = { navController.navigate(Rotas.editarDisciplina(id)) }
                )
            }

            composable(
                route = Rotas.EDITAR_DISCIPLINA,
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id") ?: ""
                val estado by disciplinaViewModel.estado.collectAsState()


                val disciplina = if (id == Rotas.NOVA_DISCIPLINA) {
                    Disciplina()
                } else {

                    estado.disciplinas.firstOrNull { it.id == id } ?: Disciplina()
                }

                EditarDisciplinaScreen(
                    disciplina = disciplina,
                    carregando = estado.carregando,
                    erro = estado.erro,
                    onVoltarClick = { navController.popBackStack() },


                    onSalvarClick = { disciplinaEditada ->
                        disciplinaViewModel.salvar(disciplinaEditada) {
                            navController.popBackStack()
                        }
                    },

                    onExcluirClick = { idExcluir ->
                        disciplinaViewModel.excluir(idExcluir) {
                            if (!navController.popBackStack(Rotas.DISCIPLINAS, false)) {
                                navController.popBackStack(Rotas.HOME, false)
                            }
                        }
                    }
                )
            }

            composable(Rotas.TAREFAS) {
                LaunchedEffect(Unit) {
                    tarefaViewModel.carregar()
                    if (disciplinaViewModel.estado.value.disciplinas.isEmpty()) disciplinaViewModel.carregar()
                }
                val estadoTarefas by tarefaViewModel.estado.collectAsState()
                val estadoDisciplinas by disciplinaViewModel.estado.collectAsState()

                TarefasScreen(
                    tarefas = estadoTarefas.tarefas,
                    disciplinas = estadoDisciplinas.disciplinas,
                    carregando = estadoTarefas.carregando,
                    erro = estadoTarefas.erro,
                    onNovaTarefaClick = {
                        navController.navigate(Rotas.editarTarefa(Rotas.NOVA_TAREFA_ID))
                    },
                    onTarefaClick = { id ->
                        navController.navigate(Rotas.editarTarefa(id))
                    },
                    onConcluirClick = { tarefa ->
                        tarefaViewModel.salvar(tarefa.copy(status = StatusTarefa.CONCLUIDA)) {}
                    },
                )
            }

            composable(
                route = Rotas.EDITAR_TAREFA,
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id") ?: ""
                val estadoTarefas by tarefaViewModel.estado.collectAsState()
                val estadoDisciplinas by disciplinaViewModel.estado.collectAsState()

                // Se chegou direto aqui, garante que as listas foram buscadas.
                LaunchedEffect(Unit) {
                    if (estadoDisciplinas.disciplinas.isEmpty()) disciplinaViewModel.carregar()
                    if (estadoTarefas.tarefas.isEmpty()) tarefaViewModel.carregar()
                }

                // Modo criar (id "nova"): tarefa vazia, com o prazo de hoje.
                // Modo editar: procura na lista a tarefa com esse id.
                val tarefa = if (id == Rotas.NOVA_TAREFA_ID) {
                    Tarefa(prazo = System.currentTimeMillis())
                } else {
                    estadoTarefas.tarefas.firstOrNull { it.id == id } ?: Tarefa()
                }

                EditarTarefaScreen(
                    tarefa = tarefa,
                    disciplinas = estadoDisciplinas.disciplinas,
                    carregando = estadoTarefas.carregando,
                    erro = estadoTarefas.erro,
                    onVoltarClick = { navController.popBackStack() },
                    onSalvarClick = { tarefaEditada ->
                        tarefaViewModel.salvar(tarefaEditada) {
                            navController.popBackStack()
                        }
                    },
                    onExcluirClick = { idExcluir ->
                        tarefaViewModel.excluir(idExcluir) {
                            navController.popBackStack(Rotas.TAREFAS, false)
                        }
                    }
                )
            }

            composable(Rotas.NOVA_TAREFA) {
                NovaTarefaScreen(
                    onVoltarClick = { navController.popBackStack() },
                    onCriarClick = { navController.popBackStack() }
                )
            }

            composable(Rotas.NOVA_SESSAO) {
                LaunchedEffect(Unit) {
                    disciplinaViewModel.carregar()
                    tarefaViewModel.carregar()
                }
                val estadoDisciplinas by disciplinaViewModel.estado.collectAsState()
                val estadoTarefas by tarefaViewModel.estado.collectAsState()

                NovaSessaoScreen(
                    disciplinas = estadoDisciplinas.disciplinas,
                    tarefas = estadoTarefas.tarefas,
                    carregando = estadoDisciplinas.carregando,
                    erro = estadoDisciplinas.erro,
                    onIniciarClick = { disciplinaId, tarefaId, duracaoMin ->
                        val disciplina =
                            estadoDisciplinas.disciplinas.firstOrNull { it.id == disciplinaId }
                        val tarefa = estadoTarefas.tarefas.firstOrNull { it.id == tarefaId }
                        sessaoViewModel.iniciar(
                            SessaoAtual(
                                disciplinaId = disciplinaId,
                                nomeDisciplina = disciplina?.nome ?: "",
                                tarefaId = tarefaId,
                                tituloTarefa = tarefa?.titulo,
                                duracaoMin = duracaoMin
                            )
                        )
                        navController.navigate(Rotas.FOCO_ATIVO)
                    }
                )
            }

            composable(Rotas.FOCO_ATIVO) {
                val estadoSessao by sessaoViewModel.estado.collectAsState()
                val atual = estadoSessao.sessaoAtual

                FocoAtivoScreen(
                    nomeDisciplina = atual?.nomeDisciplina ?: "Sessão de estudo",
                    tituloTarefa = atual?.tituloTarefa,
                    duracaoMin = atual?.duracaoMin ?: 50,
                    carregando = estadoSessao.carregando,
                    erro = estadoSessao.erro,
                    onConcluirClick = { segundosEstudados, inicioMs ->
                        sessaoViewModel.concluir(segundosEstudados, inicioMs) {
                            navController.popBackStack(Rotas.HOME, false)
                        }
                    }
                )
            }

            composable(Rotas.REVISAO_DIARIA) {
                RevisaoDiariaScreen(
                    onVoltarClick = { navController.popBackStack() }
                )
            }

            composable(Rotas.ESTATISTICAS) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Estatísticas (em breve)")
                }
            }
        }
    }
}

private fun abaDaRota(rota: String?): String? = when (rota) {
    Rotas.DETALHE_DISCIPLINA, Rotas.EDITAR_DISCIPLINA, Rotas.REVISAO_DIARIA -> Rotas.DISCIPLINAS
    Rotas.NOVA_TAREFA -> Rotas.TAREFAS
    Rotas.EDITAR_TAREFA -> Rotas.TAREFAS
    Rotas.FOCO_ATIVO -> Rotas.NOVA_SESSAO
    else -> rota
}