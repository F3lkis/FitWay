# Guia do código do FitWay

Este guia é para as 6 pessoas do grupo. Ele explica como o app funciona por dentro, divide o código em 6 partes (as mesmas do [plano de commits](plano-de-commits.md)) e lista as perguntas que cada pessoa deve saber responder sobre a sua parte.

Leia nesta ordem: seções 1 a 4 (todo mundo), depois a seção da sua parte e, por fim, as seções das partes vizinhas, porque elas conversam entre si.

---

## 1. O que o app faz

O FitWay é um app Android de treinos. Quem usa pode:

- entrar com a conta Google, ou só com o nome quando o Google não estiver disponível;
- ver na Home a saudação pelo horário ("Bom dia!", "Boa tarde!", "Boa noite!") e os treinos do dia;
- explorar um catálogo de 24 treinos, aquecimentos e desafios;
- abrir um treino e executá-lo no player, com cronômetro, descanso e progresso salvo;
- fazer desafios cronometrados;
- montar a agenda por dia, inclusive repetindo um treino toda semana;
- acompanhar a semana na Atividade (calorias, tempo, água, local do treino);
- ver o resumo do mês em páginas no estilo stories;
- receber um lembrete diário com os treinos pendentes.

Tudo fica salvo no próprio aparelho (banco Room). O histórico guarda o mês anterior inteiro e o mês atual; o que for mais antigo é apagado quando o app abre.

---

## 2. Tecnologias

| Tecnologia | Para que serve no FitWay |
|---|---|
| **Kotlin** | Linguagem de todo o código |
| **Jetpack Compose** | Monta as telas com funções `@Composable` em vez de XML |
| **Material Design 3** | Componentes prontos (botões, diálogos, switch, seletor de data) |
| **ViewModel + StateFlow** | Guarda o estado de cada tela e sobrevive à rotação |
| **Kotlin Coroutines e Flow** | Trabalho assíncrono e dados que se atualizam sozinhos |
| **Room** | Banco SQLite local com tabelas, DAOs e migrações |
| **Navigation Compose** | Troca de telas com rotas tipadas (`@Serializable`) |
| **Credential Manager + Google ID** | Login com Google |
| **AlarmManager + Notificações** | Lembrete diário |
| **Ktor Client** | Cliente HTTP para a API (ainda sem servidor) |
| **JUnit + Robolectric** | Testes que rodam no computador, sem emulador |

Versões em `gradle/libs.versions.toml`.

---

## 3. Arquitetura em camadas

```
 Tela (@Composable)          ex.: ScheduleScreen
      │  mostra o estado e avisa os cliques
      ▼
 ViewModel                    ex.: ScheduleViewModel
      │  junta os Flows, monta o UiState e chama o repositório
      ▼
 Repositório                  ex.: TrainingRepository
      │  regras de negócio (agenda semanal, histórico, sessões)
      ▼
 DAO do Room                  ex.: TrainingDao
      │  consultas SQL
      ▼
 Banco SQLite (fitway.db)
```

Regras que valem no app inteiro:

1. **A tela não acessa o banco.** Ela recebe um `UiState` pronto e devolve eventos (`onAdd`, `onRemove`…).
2. **O estado sai do banco como `Flow`.** Quando algo muda no banco, o Room emite de novo e todas as telas abertas se atualizam sozinhas. Por isso agendar na Agenda já muda a Home e a Atividade.
3. **Funções puras montam o estado.** Cada tela tem uma função como `scheduleUiState(...)` ou `homeUiState(...)`. Elas não acessam banco nem Android, por isso são fáceis de testar e são usadas também nas previews.
4. **Injeção de dependência manual.** O `AppContainer` cria banco, repositórios, relógio e login uma vez só. As `Factory` dos ViewModels pegam tudo dele com `appContainer()`.
5. **O relógio é injetado** (`Clock`). Nos testes ele fica parado em 24/11/2026 às 09:00, e as datas dos testes sempre dão o mesmo resultado.

### Exemplo completo: adicionar um treino semanal na Agenda

1. A pessoa liga "Repetir toda terça-feira" e toca em **Adicionar** em "Bíceps" (`ScheduleScreen`).
2. A tela chama `onAdd(workoutId)` → `ScheduleViewModel.add()`.
3. O ViewModel vê que a repetição está ligada e chama `TrainingRepository.scheduleWeekly(id, data)`.
4. O repositório grava um `WeeklyPlanEntity` (treino + dia da semana + data de início) e a linha da agenda daquele dia.
5. O Room avisa os `Flow`s que observam a tabela `schedules`; `observeDays` emite de novo.
6. A Agenda, a Home (se for hoje) e a Atividade recompõem com o treino novo.
7. Quando alguém olhar uma semana futura, `observeDays` primeiro gera as linhas que faltam do plano semanal (`extendWeeklyPlans`) e depois mostra.

---

## 4. Mapa de pastas

```
app/src/main/java/br/com/fitway/
├── MainActivity.kt, FitWayApplication.kt, AppContainer.kt
├── auth/            login com Google
├── data/            repositórios, relógio, mapeamentos
│   ├── catalog/     catálogo das 24 rotinas e semeador do banco
│   ├── local/       Room: banco, DAOs, entidades
│   └── remote/      Ktor: API e DTOs
├── domain/model/    modelos puros (Workout, DayPlan, MonthlyReview…)
├── reminders/       alarme e notificação do lembrete
└── ui/
    ├── theme/       cores, fontes, gradientes
    ├── components/  componentes reutilizáveis (botão, barra inferior, semana…)
    ├── common/      formatação, rótulos, helper de ViewModel
    ├── art/         fotos dos treinos e recortes
    ├── navigation/  NavHost e rotas
    ├── onboarding/ home/ explore/ workout/ challenge/ player/
    ├── schedule/ activity/ review/ login/ profile/
    └── sample/      dados das previews
app/src/main/res/    textos (strings.xml), fotos, ícones, fontes
app/src/test/        testes
app/schemas/         esquemas do Room (um JSON por versão do banco)
```

---

## 5. As 6 partes

Cada parte tem: arquivos, o que faz, como funciona e perguntas para treinar.

### Parte 1 — Fundação, tema e componentes

**Arquivos:** configuração do Gradle (`build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`, `gradle/`), `app/build.gradle.kts`, `AndroidManifest.xml`, `res/` (textos, fotos, ícones, fontes), `ui/theme/`, `ui/components/` (exceto `WeekStrip.kt`), `ui/common/`, `licenses/`, `tools/svg2vd.py`, `TestFitWayApplication`, `MediaStatsPillTest`, `PreviewRenderTest`.

**O que faz:** deixa o projeto compilável e define a identidade visual.

- `libs.versions.toml` centraliza as versões. O AGP 9 já traz o Kotlin, por isso o plugin `kotlin.android` não é aplicado no módulo.
- `app/build.gradle.kts`: `compileSdk` 37.2, `minSdk` 26, `targetSdk` 36, Compose ligado, Room com schemas em `app/schemas`, `BuildConfig` com `API_BASE_URL` e `GOOGLE_WEB_CLIENT_ID` lidos do `gradle.properties`.
- `AndroidManifest.xml`: permissões de internet, notificação e boot; o `ReminderReceiver` escuta boot, atualização do app e troca de hora/fuso.
- `ui/theme/`: `FitWayColors` (lima `#BBF246`, grafite `#192126`, rosa…), `FitWayType` (fontes Lato e Poppins com os tamanhos do Figma), `FitWayGradients` (gradientes copiados do Figma), `FitWayTheme`.
- `ui/components/`: `FitWayButton`, `FitWayBottomBar` (4 abas), `Badges.kt` (`LabeledProgressBar`, `DifficultyBadge`, `InfoTag`), `MediaComponents.kt` (barra de topo, pill de tempo/calorias, linha de exercício), `CroppedImage` (recorta a foto como no Figma), `SystemBars.kt` (cor dos ícones da barra de status).
- `tools/svg2vd.py` converte os SVGs do Figma em VectorDrawable.
- `PreviewRenderTest` acha todas as `@Preview` do código e gera um PNG de cada uma.

**Perguntas para treinar**
- Por que usar um catálogo de versões (`libs.versions.toml`)? *Uma fonte só para as versões; todo módulo usa o mesmo número.*
- O que é uma função `@Composable`? *Uma função que descreve um pedaço da tela. Quando o estado que ela lê muda, o Compose chama de novo só o que mudou (recomposição).*
- Para que serve `@Preview`? *Ver o componente no Android Studio sem rodar o app. As previews usam os dados de `PreviewData`.*
- Por que `minSdk 26`? *Cobre a maioria dos aparelhos e já traz `java.time` sem bibliotecas extras.*

### Parte 2 — Dados: modelos, banco, catálogo e repositórios

**Arquivos:** `domain/model/Workout.kt`, `Training.kt`, `Partner.kt`; tudo em `data/` (`Clocks.kt`, `Mappers.kt`, `TrainingRepository.kt`, `WorkoutRepository.kt`, `PartnerRepository.kt`, `SafeCall.kt`, `catalog/`, `local/`, `remote/`); `AppContainer.kt`, `FitWayApplication.kt`; `app/schemas/`; testes `TestApp`, `data/*`, `AppContainerTest`; `docs/rotinas-de-treino.md`.

**O que faz:** guarda e entrega todos os dados.

- **Modelos** (`domain/model`): classes Kotlin puras. `Workout` (treino com exercícios, rodadas, calorias, tipo WORKOUT/WARMUP/CHALLENGE), `WorkoutSession` (uma execução), `DayPlan` (tudo de um dia: treinos agendados, sessões, calorias, progresso e `status`), `WeeklyPlan`, `UserProfile` (conta Google ou só nome, local preferido, meta de água, lembrete). Funções auxiliares: `historyStart(hoje)` (1º dia do mês anterior) e `PartOfDay` (manhã a partir das 5h, tarde a partir das 12h, noite a partir das 18h).
- **Banco Room v4** (`data/local`):

  | Tabela | Conteúdo |
  |---|---|
  | `workouts`, `exercises` | catálogo de treinos |
  | `schedules` | treino agendado num dia (`weekly_plan_id` quando veio de um plano semanal) |
  | `weekly_plans` | treino + dia da semana + início + até onde já foi gerado |
  | `sessions` | cada execução (passos feitos, segundos, calorias) |
  | `water_intake` | copos de água por dia |
  | `profile` | uma linha só, com nome, e-mail, preferências e lembrete |

  As migrações são automáticas (`AutoMigration` 1→2→3→4). O JSON de cada versão fica em `app/schemas/` e o `DatabaseMigrationTest` abre um banco v1 no Room atual.
- **Catálogo** (`data/catalog`): `WorkoutCatalog` tem 24 rotinas: as 16 do Figma e 8 montadas a partir de guias de aquecimento, treino para idosos, musculação em casa e treino ao ar livre. O `CatalogSeeder` insere o que falta, atualiza rotinas que mudaram (mantendo o id) e, na primeira abertura, cria o perfil e o plano inicial da semana.
- **`TrainingRepository`** concentra as regras:
  - `observeDays(de, até)`: junta agenda e sessões e devolve um `DayPlan` por dia. Antes de começar, gera as linhas dos planos semanais até o fim do intervalo.
  - `schedule` / `unschedule` / `scheduleWeekly` / `stopWeekly`: agendar avulso, remover, repetir toda semana e parar de repetir. Parar nunca apaga um dia que já tem sessão.
  - `recordSession`: grava uma execução e calcula as calorias proporcionais.
  - `purgeHistory`: apaga agenda, sessões e água anteriores a `historyStart`.
  - Perfil: `signIn` (Google), `signInWithName`, `signOut`, `setReminder`, água.
  - As partes do plano semanal usam um `Mutex` (uma de cada vez) e rodam em `Dispatchers.IO`.
- **`Clocks.kt`**: `CurrentZoneClock` (relógio que segue o fuso atual), `todayFlow()` (emite a data de novo à meia-noite) e `partOfDayFlow()` (emite de novo às 5h, 12h e 18h).
- **`AppContainer`**: cria tudo e, ao abrir o app, roda o semeador, a limpeza do histórico e o alarme do lembrete.

**Perguntas para treinar**
- Diferença entre entidade e modelo de domínio? *Entidade é a linha do banco (anotações do Room); o modelo é a classe usada no app. `Mappers.kt` converte uma na outra.*
- Como o app sabe o status de um dia? *`DayPlan.status`: sem agenda = descanso (ou concluído se houve treino completo), tudo feito = concluído, passado com pendência = perdido, resto = planejado.*
- Como funciona a repetição semanal sem criar linhas para sempre? *O plano guarda até onde já gerou (`generated_until`). Quando alguém olha uma data mais à frente, o repositório gera só o que falta. Um dia removido à mão não volta, porque ele já foi gerado antes.*
- Por que o histórico guarda o mês anterior inteiro? *O pedido era guardar 1 mês; mantendo o mês anterior completo, o resumo do mês passado não perde dias.*
- O que é um `Flow`? *Um fluxo de valores ao longo do tempo. O DAO devolve `Flow` e o Room emite de novo quando a tabela muda.*

### Parte 3 — Navegação, onboarding, Home e Explorar

**Arquivos:** `MainActivity.kt`, `ui/navigation/FitWayApp.kt`, `ui/onboarding/`, `ui/home/`, `ui/explore/`, `ui/art/WorkoutArt.kt`, `ui/sample/PreviewData.kt`; testes `FitWayAppTest`, `ScreenRenderTest`; `docs/revisoes/04-navegacao-layout-acessibilidade.md`.

**O que faz:** liga todas as telas e mostra a entrada do app.

- `MainActivity` liga o modo de tela cheia (edge-to-edge) e mostra `FitWayTheme { FitWayRoot() }`.
- `FitWayRoot` decide a primeira tela: onboarding (primeira vez) → login (sem conta nem nome) → Home.
- `FitWayApp` tem o `NavHost` com as rotas tipadas: `OnboardingRoute`, `LoginRoute`, abas `HomeRoute`/`ExploreRoute`/`ActivityTabRoute`/`ProfileTabRoute`, `WorkoutDetailRoute(workoutId)`, `PlayerRoute`, `ScheduleRoute(epochDay)`, `MonthlyReviewRoute(epochDay)`. A barra inferior só aparece nas abas.
- **Home** (`HomeViewModel` + `HomeScreen`): saudação pelo horário (`partOfDayFlow`) + nome, treinos em alta, treinos de hoje com progresso e link para a Agenda. Muda de dia sozinha à meia-noite.
- **Explorar**: catálogo separado por tipo (treinos, desafios, aquecimentos).
- `WorkoutArt` liga cada `imageKey` a uma foto e ao recorte certo para cada lugar (`ArtSlot`).
- `PreviewData` monta os estados de exemplo usados nas previews, sempre a partir do catálogo real.
- `FitWayAppTest` testa fluxos completos entre telas; `ScreenRenderTest` gera PNGs das telas com o banco de teste.

**Perguntas para treinar**
- O que é uma rota tipada? *Uma classe `@Serializable` que carrega os argumentos (ex.: `WorkoutDetailRoute(workoutId)`), sem montar strings de URL na mão.*
- Por que o ViewModel usa `stateIn(..., WhileSubscribed(5_000), null)`? *Mantém a coleta viva por 5 s quando a tela sai (rotação não reinicia nada); `null` significa "carregando".*
- Como a saudação troca de "Bom dia" para "Boa tarde" com o app aberto? *`partOfDayFlow()` espera até o próximo horário de virada e emite de novo.*

### Parte 4 — Treino, desafio e player

**Arquivos:** `ui/workout/` (`WorkoutScreen`, `WorkoutDetailViewModel`, `ScheduleWorkoutAction`), `ui/challenge/ChallengeScreen.kt`, `ui/player/` (`PlayerScreen`, `PlayerViewModel`); testes `ChallengeTimerTest`, `PlayerViewModelTest`; `docs/revisoes/01-treinos-player-desafios.md`.

**O que faz:** mostra o treino e permite executá-lo.

- **Detalhe**: `WorkoutDetailViewModel` serve qualquer tipo. Desafio abre a tela de desafio; treino e aquecimento abrem `WorkoutScreen` com a lista de exercícios e a rodada atual. O botão **Agendar** abre um seletor de data (`ScheduleWorkoutAction`).
- **Player** (`PlayerViewModel`): uma máquina de estados `PlayerPhase` (Loading → Exercise ↔ Rest → Finished, ou Unavailable se o treino não tem exercícios). Um laço com `delay(1_000)` conta os segundos. Cada exercício concluído é um "passo"; o total é rodadas × exercícios. Ao sair, `save()` grava a sessão pelo `appScope`, para a gravação não morrer junto com a tela. Se o treino já foi começado hoje, o player continua de onde parou.
- **Desafio**: o cronômetro roda na própria tela. A cada pausa, ou quando a tela fecha, grava o trecho feito. O contador do trecho já gravado fica em `remember` (e não em `rememberSaveable`) para não gravar duas vezes quando a tela é recriada.

**Perguntas para treinar**
- Por que gravar pelo `appScope` e não pelo `viewModelScope`? *O `viewModelScope` é cancelado quando a tela sai; a gravação precisa terminar mesmo assim.*
- Como o progresso do dia é calculado? *Melhor fração entre as sessões daquele treino no dia (passos feitos ÷ passos totais).*
- O que o `ChallengeTimerTest` verifica? *Que recriar a tela no meio do desafio não conta o mesmo trecho duas vezes.*

### Parte 5 — Calendário: Agenda, Atividade e resumo do mês

**Arquivos:** `ui/components/WeekStrip.kt`, `ui/schedule/`, `ui/activity/`, `ui/review/`, `domain/model/MonthlyReview.kt`; testes `ActivityUiStateTest`, `ScheduleUiStateTest`, `MonthlyReviewTest`; `docs/revisoes/02-agenda-atividade-sincronia.md`.

**O que faz:** tudo que envolve dias e semanas.

- **`WeekStrip`**: a semana de domingo a sábado. Cores por status: descanso rosa claro, concluído rosa com "✓", planejado lima, perdido cinza. O dia selecionado ganha borda escura, texto em negrito e um ponto embaixo. A seta "Semana anterior" some antes do histórico guardado.
- **Agenda** (`ScheduleViewModel` + `ScheduleScreen`): treinos do dia selecionado, remover, adicionar por tipo e a chave "Repetir toda <dia>". Remover um treino semanal abre um diálogo: "Só neste dia" ou "Parar de repetir". Dias passados não aceitam treinos novos.
- **Atividade**: calorias, anel de tempo de treino, copos de água (toque soma, toque longo tira), local preferido, treinos do dia e o link **Resumo do mês**. "Começar treino" só inicia o treino quando o dia selecionado é hoje, porque toda sessão é gravada como de hoje.
- **Resumo do mês**: `MonthlyReview.of(mês, dias, hoje)` calcula treinos concluídos, dias com treino, tempo, calorias, treino favorito, maior sequência de dias seguidos, dia da semana mais forte e quanto da agenda foi cumprido. A tela mostra isso em páginas coloridas (`HorizontalPager`) com barra de progresso no topo e troca entre mês passado e mês atual.

**Perguntas para treinar**
- Por que a cor do dia não depende do dia selecionado? *O pedido era manter o rosa nos dias concluídos. A seleção virou borda, negrito e ponto, e a cor sempre mostra o status.*
- Como é calculada a maior sequência? *Percorre os dias com treino em ordem e conta quantos são seguidos.*
- Por que `scheduleUiState` é uma função separada do ViewModel? *Ela é pura: dá para testar sem banco (`ScheduleUiStateTest`) e para usar nas previews.*

### Parte 6 — Conta, login, perfil e lembretes

**Arquivos:** `auth/GoogleSignIn.kt`, `ui/login/LoginScreen.kt`, `ui/profile/` (`ProfileScreen`, `ProfileViewModel`), `reminders/Reminders.kt`; teste `RemindersTest`; `docs/revisoes/03-perfil-login-lembretes.md`, `docs/README.md`, `docs/views/`, este guia, o guia da Play Store, o plano de commits e o `README.md`.

**O que faz:** identifica a pessoa e lembra dela de treinar.

- **Login com Google** (`CredentialManagerGoogleSignIn`): abre a folha "Fazer login com o Google" e devolve `Success`, `Cancelled`, `NotConfigured`, `NoAccount` ou `Failure`. Sem o ID do client Web no `gradle.properties`, o resultado é sempre `NotConfigured`.
- **Tela de login**: obrigatória enquanto não houver conta nem nome. Primeiro oferece o Google; se ele falhar ou não estiver configurado, aparece o cartão "Sem conta Google?" para seguir só com o nome (limpo e limitado a 40 caracteres).
- **`ProfileViewModel`**: serve o login e o Perfil. Ao sair da conta, emite o evento `signedOut`; a rota do Perfil recebe o evento e leva ao login limpando a pilha de telas (funciona mesmo se a tela girar no meio).
- **Perfil**: dados da conta (ou "Perfil sem conta Google" com opção de entrar com Google), sair, ligar/desligar o lembrete, escolher o horário e um aviso quando as notificações estão bloqueadas.
- **Lembrete** (`Reminders.kt`): `ReminderScheduler` agenda um alarme inexato (`setAndAllowWhileIdle`) para o horário escolhido; o `ReminderReceiver` dispara a notificação "Hora de treinar, <primeiro nome>!" com os treinos pendentes de hoje e agenda o próximo. Sem treino pendente, não notifica. O alarme é refeito após reiniciar o aparelho, atualizar o app ou mudar a hora.

**Perguntas para treinar**
- Por que o alarme é inexato? *Alarme exato exige uma permissão especial; para um lembrete diário, alguns minutos de atraso não atrapalham.*
- O que acontece se a permissão de notificação for negada? *O app não posta a notificação, e o Perfil mostra o aviso com o botão "Permitir notificações".*
- Por que existe login só pelo nome? *O login é obrigatório, mas o Google pode não estar configurado ou o aparelho pode não ter conta; sem essa saída o app ficaria travado.*

---

## 6. Testes

Rodar tudo: `.\gradlew.bat testDebugUnitTest` (ou clique com o botão direito em `app/src/test` → **Run Tests**). São 172 testes, todos no computador.

| Tipo | Exemplos | Como funciona |
|---|---|---|
| Função pura | `MonthlyReviewTest`, `ScheduleUiStateTest`, `ActivityUiStateTest` | Chama a função com dados montados e confere o resultado |
| Repositório | `TrainingRepositoryTest` | Banco em memória + relógio fixo |
| Fluxo de telas | `FitWayAppTest` | Robolectric + `createComposeRule`: clica nos botões pelo texto e confere o banco |
| Imagem | `ScreenRenderTest`, `PreviewRenderTest` | Gera PNGs em `app/build/outputs/` |
| Tempo | `TodayFlowTest`, `PlayerViewModelTest` | Relógio virtual do `kotlinx-coroutines-test` |

`TestApp.install()` prepara o app de teste: banco em memória, relógio parado em 24/11/2026 às 09:00 (terça-feira), catálogo semeado e a conta "João Gomes".

---

## 7. Glossário rápido

| Termo | Significado |
|---|---|
| Recomposição | O Compose chama de novo uma função de tela porque o estado que ela lê mudou |
| `remember` / `rememberSaveable` | Guarda um valor entre recomposições / também sobrevive à rotação |
| `StateFlow` | `Flow` que sempre tem um valor atual; a tela lê com `collectAsStateWithLifecycle()` |
| `combine` | Junta vários `Flow`s e emite quando qualquer um muda |
| `flatMapLatest` | Troca o `Flow` observado quando a entrada muda (ex.: outra semana selecionada) |
| DAO | Interface do Room com as consultas SQL |
| `epochDay` | Data guardada como número de dias desde 01/01/1970 |
| Edge-to-edge | O app desenha atrás das barras do sistema e usa `WindowInsets` para não ficar embaixo delas |
| AAB | Pacote enviado à Play Store (veja [publicar-na-play-store.md](publicar-na-play-store.md)) |
