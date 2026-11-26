# FitWay — mapa do projeto

App Android para criar, adaptar e compartilhar treinos conforme rotina, ambiente (casa, academia, ar livre, trabalho) e perfil da pessoa, e conectar usuários a academias e profissionais.
Público: trabalhadores, idosos, atletas e quem busca praticidade. Design de referência: Figma `qXQ3PfQqJ1LIiZT3hx4xQT` (https://www.figma.com/design/qXQ3PfQqJ1LIiZT3hx4xQT/FitWay), página "Page 1" (nó `0:1`) com 6 telas.

## Regras do projeto (não quebrar)
- **Tudo 100% local:** nunca dar `git push`, nunca adicionar remote. Commits só locais.
- **Stack fixa:** Kotlin + Jetpack Compose, Room (persistência local), Ktor Client + Coroutines (API), Material Design 3, navigation-compose. Não trocar nem adicionar alternativas (sem Retrofit, Hilt, XML Views, Coil etc.).
- UI deve seguir o Figma; implementar telas a partir do `get_design_context` do MCP do Figma (skill `figma:figma-design-to-code`), nunca só do screenshot.
- **Código sem comentários** (pedido do usuário em 26/11/2026): não escrever comentários em .kt/.kts/.xml/.properties/.toml/.py; usar nomes claros. `gradlew`/wrapper não foram tocados.
- Toda tela, item de tela e componente novo ganha `@Preview` no mesmo arquivo, com dados de `ui/sample/PreviewData.kt` e um `group` (ver Previews).

## Stack e versões (gradle/libs.versions.toml)
AGP 9.5.3 (Kotlin embutido no AGP: **não aplicar** `org.jetbrains.kotlin.android` nos módulos) · Kotlin 2.4.21 · KSP 2.3.14 · Gradle 9.9.2 (wrapper) · Compose BOM 2026.11.01 (ui 1.13) · Room 2.8.5 · Ktor 3.6.2 (engine OkHttp) · Coroutines 1.11.0 · kotlinx-serialization 1.13.0 · Lifecycle 2.11.1 · Activity 1.13.0 · Navigation 2.10.2 (rotas type-safe `@Serializable`) · Credentials 1.6.0 + Google ID 1.2.1 (login com Google).
Só testes: Robolectric 4.18.1 (`src/test/resources/robolectric.properties`: SDK 35 e `TestFitWayApplication`, que não roda o trabalho em segundo plano do app) + Compose UI test (BOM, regra `junit4.v2.createComposeRule`).
compileSdk 37.2 (`release(37) { minorApiLevel = 2 }`; as libs AndroidX/OkHttp atuais exigem ≥ 37/37.1) · targetSdk 36 · minSdk 26 · Java/JVM 17.

## Comandos (PowerShell, na raiz)
```
$env:JAVA_HOME = "C:\Users\felipe.lira\.jdks\ms-17.0.18"   # obrigatório: o java do PATH é o 26
.\gradlew.bat assembleDebug          # APK em app/build/outputs/apk/debug/
.\gradlew.bat testDebugUnitTest      # testes JVM (app/src/test), inclui Robolectric
.\gradlew.bat testDebugUnitTest --tests "*ScreenRenderTest"   # 17 PNGs das telas com o banco semeado (24/11/2026, 390x844dp @3x; inclui sem login e fonte 1,5x) em app/build/outputs/screens/
.\gradlew.bat testDebugUnitTest --tests "*PreviewRenderTest"  # todas as @Preview (55) em app/build/outputs/previews/<Arquivo>-<Funcao>[-i].png
.\gradlew.bat testDebugUnitTest --tests "*WorkoutCatalogTest" # confere o catálogo e gera app/build/outputs/catalog/rotinas-de-treino.md
.\gradlew.bat installDebug           # instala no emulador/dispositivo conectado
py -I tools/svg2vd.py <pasta-svgs> app/src/main/res/drawable   # SVG do Figma -> VectorDrawable
```
Migrations Room: subir `version` em `FitWayDatabase` e adicionar `Migration` (ou `AutoMigration` quando só adiciona colunas com `defaultValue`/tabelas); o schema JSON é exportado em `app/schemas/` (versionar). `DatabaseMigrationTest` monta um banco v1 a partir de `1.json` e abre no Room atual.
Rodar o Gradle pela ferramenta PowerShell direto: chamar `powershell.exe` de dentro do Bash com pipe travou uma vez.
Android Studio: abrir a pasta raiz; Gradle JDK 17; precisa de versão que suporte AGP 9.5 (passo a passo no `README.md`). As folhas em `docs/views/` foram montadas a partir de `app/build/outputs/previews/` (script fora do repositório).

## Mapa do código (`app/src/main/java/br/com/fitway/`)
- `FitWayApplication.kt` (open) cria o `AppContainer` e chama `startBackgroundWork()` → `container.start()` (catálogo + alarme do lembrete). `container` tem setter `@VisibleForTesting`.
- `AppContainer.kt` DI manual: `clock`, `googleSignIn` (trocáveis em teste), `appScope` (gravações que não podem morrer com a tela), `database`, `WorkoutRepository`, `TrainingRepository`, `PartnerRepository`, `CatalogSeeder`, `ReminderScheduler`, `ReminderNotifier`.
- `MainActivity.kt` edge-to-edge + `FitWayTheme { FitWayRoot() }`.
- `domain/model/` `Workout.kt` (`Workout` com `kind` WORKOUT/WARMUP/CHALLENGE, `placement` NONE/TRENDING/BANNER, `goal`, `calories`, `rounds`, `imageKey`, `catalogKey`, `totalSteps` = rodadas × exercícios; `Exercise` com `imageKey`; enums de ambiente/nível/público). `Training.kt` (`WorkoutSession`, `ScheduledWorkout`, `DayPlan` com calorias/tempo/progresso/status do dia, `DayStatus` REST/PLANNED/DONE/MISSED, `GoogleAccount`, `UserProfile` com conta, local preferido, meta de água e lembrete). `Partner.kt`.
- `data/local/` Room v3: `FitWayDatabase` (`create`, `inMemory`), `WorkoutDao` (por tipo, por destaque, `idOfCatalogKey`), `TrainingDao` (agenda, sessões, água, perfil), `entity/WorkoutEntities.kt`, `entity/TrainingEntities.kt`.
- `data/catalog/` `WorkoutCatalog` (16 treinos do Figma com exercícios, fotos e plano inicial da semana; a ordem é a de exibição; rodadas/descansos calibrados para o tempo estimado ficar a até 2 min da duração anunciada), `CatalogSeeder` (insere o que falta por `catalogKey` e regrava, mantendo o id, rotinas que mudaram desde a versão instalada; na 1ª abertura cria o perfil, sem conta, e o plano inicial).
- `data/Clocks.kt` `Clock.todayFlow()`: emite a data de hoje e de novo a cada meia-noite; `TrainingRepository.observeToday()` usa ele (Home e detalhe).
- `auth/GoogleSignIn.kt` interface + `CredentialManagerGoogleSignIn` (folha "Fazer login com o Google"; resultado `Success`/`Cancelled`/`NotConfigured`/`NoAccount`/`Failure`).
- `reminders/Reminders.kt` `nextReminderTime`, `canPostNotifications`, `ReminderScheduler` (AlarmManager `setAndAllowWhileIdle`, inexato, sem permissão de alarme exato), `ReminderNotifier` (notificação com os treinos pendentes do dia), `ReminderReceiver` (dispara, reagenda; também em boot, troca de hora/fuso e atualização do app).
- `data/` `WorkoutRepository`, `TrainingRepository` (agenda, sessões, `observeDays`/`observeDay` → `DayPlan`, água, perfil, `signIn`/`signOut`, `setReminder`), `PartnerRepository`, `Mappers.kt`, `safeCall`. `data/remote/` Ktor.
- `ui/theme/` `Color.kt` (`FitWayColors`, inclui as secundárias da página Components: Grey, GreyDark, Red), `Type.kt`, `Gradients.kt`, `Theme.kt`.
- `ui/art/WorkoutArt.kt` registro `imageKey` → foto + recorte do Figma por lugar (`ArtSlot`); `WorkoutImage` desenha (bloco neutro se não houver foto).
- `ui/components/` `CroppedImage`, `FitWayBottomBar`, `FitWayButton`, `Badges.kt` (`LabeledProgressBar` com rótulo que não sai da barra), `MediaComponents.kt` (`DetailTopBar` com cor e ação, `MediaStatsPill`, `ExerciseRow`/`ExerciseUi`), `WeekStrip.kt` (semana Dom–Sáb real, cores por `DayStatus`, `monthLabel`, `weekStart`; chips com altura mínima para fonte grande), `SystemBars.kt`, `ComponentPreviews.kt` (previews dos componentes).
- `ui/navigation/FitWayApp.kt` `FitWayRoot` (tela inicial pelo perfil) + `FitWayApp` (NavHost). Rotas: `OnboardingRoute`, abas `HomeRoute`/`ExploreRoute`/`ActivityTabRoute`, `WorkoutDetailRoute(workoutId)`, `PlayerRoute(workoutId, exerciseIndex = -1)`, `ScheduleRoute(epochDay)`, `ProfileTabRoute`. Ao sair do onboarding pede a permissão de notificação (Android 13+).
- Telas + ViewModels (factories via `CreationExtras.appContainer()`; funções puras `xxxUiState(...)` montam o estado): `home/` (agenda de hoje, link Agenda, estado vazio), `explore/` (catálogo por tipo; cards de desafio alternam as 3 variações do Figma), `activity/` (semana real, calorias/tempo/água do dia, local preferido, agenda do dia), `workout/` (`WorkoutDetailViewModel(clock)` para qualquer tipo, "hoje" por `observeToday`; `WorkoutScreen` para treino/aquecimento; `ScheduleWorkoutAction` = botão Agendar + DatePicker), `challenge/` (`ChallengeRoute` com cronômetro na composição que grava cada trecho; o contador do trecho já gravado fica em `remember`, não `rememberSaveable`), `player/` (`PlayerPhase` Loading/Unavailable/Exercise/Rest/Finished; Unavailable = treino sem exercícios; retoma o progresso do dia), `schedule/` (Agenda: dias, treinos do dia, adicionar por tipo), `profile/` (conta Google, lembrete: liga/desliga, horário, aviso de notificação bloqueada).
- `ui/sample/PreviewData.kt` estados de preview gerados do catálogo (inclui estados vazios, sem login, player em cada fase, dias passados/descanso) e os providers `RoutinePreviewProvider`/`ChallengePreviewProvider` (uma preview por rotina). `ui/common/` `Labels.kt`, `Format.kt`, `ViewModels.kt`.
- **Previews** (55): grupos `Componentes`, `Telas`, `Telas do player`, `Itens da Home`/`do Explorar`/`da Atividade`/`da Agenda`/`do Perfil`, `Rotinas do catálogo`, `Desafios do catálogo`. Preview escura usa `Modifier.background(FitWayColors.Ink)`.
- Recursos: `res/font/`, `res/drawable-nodpi/img_*`, `res/drawable/ic_*`/`shape_*`, `values/strings.xml` (inclui `weekdays_short`).
- Testes (120; `app/src/test`, Robolectric SDK 35; `TestApp.install()` = banco em memória + relógio fixo em 24/11/2026 + catálogo): `data/TrainingRepositoryTest`, `data/TodayFlowTest` (relógio virtual), `data/catalog/WorkoutCatalogTest` (invariantes + relatório das rotinas), `data/local/DatabaseMigrationTest`, `ui/player/PlayerViewModelTest` (relógio virtual), `ui/challenge/ChallengeTimerTest` (recriação da tela), `ui/activity/ActivityUiStateTest`, `ui/FitWayAppTest` (fluxos entre telas), `ui/ScreenRenderTest`, `ui/PreviewRenderTest`, `ui/components/MediaStatsPillTest`, `reminders/RemindersTest`, `FitWayApiTest`, `MappersTest`. `TestApp` usa `FakeGoogleSignIn` e entra com a conta "João Gomes" por padrão. Para esperar gravações no banco use `eventually` (processa a fila da Main), não `waitUntil`.

## Modelo de dados (Room v3)
- `workouts`: id, title, description, environment, level, audience, duration_minutes, updated_at, kind (padrão WORKOUT), goal, calories, rounds (padrão 1), image_key?, catalog_key? (único), placement (padrão NONE). Índices: environment, kind.
- `exercises`: id, workout_id FK CASCADE, position, name, sets, reps?, duration_seconds?, rest_seconds, notes?, image_key?.
- `schedules`: id, workout_id FK CASCADE, epoch_day, created_at; único (workout_id, epoch_day).
- `sessions`: id, workout_id FK CASCADE, epoch_day, started_at, finished_at, completed_steps (acumulado no dia), total_steps, duration_seconds, calories (só desta execução). Desafios gravam segundos do cronômetro como passos; o player grava exercícios.
- `water_intake`: epoch_day PK, cups. `profile`: id = 1, name, preferred_environment, water_goal, onboarding_done, email? (conta Google presente quando não nulo), reminders_enabled (padrão 1), reminder_minutes (padrão 420 = 07:00).

## Fluxos (sincronia entre telas)
- Tudo sai do Room como Flow: agendar/remover (Agenda, botão Agendar do detalhe) ou executar (player, cronômetro do desafio) atualiza Home, Atividade, Agenda e detalhe sem recarregar.
- Progresso de um treino no dia = melhor fração entre as sessões dele no dia; calorias e tempo do dia = soma das sessões. Status do dia: sem agenda = descanso (branco), tudo feito = concluído, passado pendente = perdido (rosa), resto = planejado (lima).
- Detalhe: tipo CHALLENGE → tela Desafio; WORKOUT/WARMUP → tela Treino ("Seu Treino"/"Aquecimento"). "Começar treino" e o play de cada exercício abrem o player.
- Perfil: entrar com Google grava nome e e-mail no perfil → Home mostra o nome (sem conta: "Boas-vindas!"); sair limpa.
- Lembrete diário: no horário do perfil, notifica "Hora de treinar, <nome>!" com os treinos pendentes de hoje; sem treino pendente não notifica. Mudar o horário ou desligar no Perfil reagenda/cancela o alarme.
- Atividade: "Começar treino" abre o próximo treino pendente de hoje; com outro dia selecionado (ou sem pendente) abre a Agenda desse dia, porque toda sessão é gravada como de hoje. ">" abre a Agenda do dia; toque na água soma um copo, toque longo tira; "Local" alterna o ambiente preferido (ordena as sugestões da Agenda). Anel "Tempo de treino" = fração concluída do tempo planejado do dia (ponderada pela duração).
- Home e detalhe trocam de dia sozinhos à meia-noite (`observeToday`).

## API (contrato provisório, ainda não existe backend)
Base URL em `gradle.properties` → `fitway.apiBaseUrl` (padrão `http://10.0.2.2:8080/`, precisa terminar com `/`), exposta como `BuildConfig.API_BASE_URL`. HTTP sem TLS liberado só para 10.0.2.2/localhost em `res/xml/network_security_config.xml`.
Endpoints: `GET gyms`, `GET professionals?gymId=`, `GET workouts/shared?environment=`, `POST workouts/shared`. JSON em camelCase, enums pelo nome.

## Armadilhas (Figma → Compose)
- **Gradientes:** o CSS do `get_design_context` inverte o sinal do início em algumas camadas (ex.: "Overlay_text"). Ler `gradientTransform`/`gradientStops` via `use_figma` e usar `FigmaLinearGradient(a, b, c)` (1ª linha da matriz). Strokes também podem ser gradiente (borda da pill).
- **Fotos:** o Figma entrega originais de até 4096 px (JPEG com extensão .png). Reduzir para ~3× o maior tamanho exibido (System.Drawing no PowerShell), salvar como `.jpg`/`.png` real em `drawable-nodpi`, e desenhar com `CroppedImage` usando o retângulo da imagem relativo à máscara.
- **Line-height menor que a fonte** (ex.: Poppins 10/10) não encolhe no Compose (`LineHeightStyle.Mode` não resolve); usar caixa de altura fixa com `wrapContentHeight(unbounded = true)` (`FixedLineText` em `MediaComponents.kt`).
- **Ícones:** SVG do Figma → `tools/svg2vd.py` (viewport = frame do Figma; máscara de stroke interno vira `clip-path`). Ícones iguais em cores diferentes usam o mesmo vetor com `tint`.
- Topo das telas: `statusBarsAtLeast(y do Figma)`; Robolectric não tem status bar, então os PNGs batem com o frame do design.
- Backdrop blur do Figma (pill sobre a foto) não é reproduzido.
- `ShaderBrush` trabalha em px: nunca limitar o comprimento do gradiente com valores fixos (um `coerceAtLeast(1e-6f)` já distorceu gradientes finos).
- Teste de tela com dado do Room: só desligar `mainClock.autoAdvance` depois que a tela carregou.
- **Gravar no `onDispose` + `rememberSaveable` = dupla contagem:** o Android salva o estado antes de descartar a tela; se o dispose grava o trecho e o contador do trecho foi salvo, a tela restaurada grava de novo. Contador do que já foi gravado fica em `remember`. Para testar recriação de verdade (`ChallengeTimerTest`): salvar antes de descartar, copiar os valores como o Parcel faria e chamar `Snapshot.sendApplyNotifications()`; o `StateRestorationTester` não reproduz essa ordem.
- `PreviewRenderTest` acha as `@Preview` por regex no código-fonte (aceita um nível de parênteses dentro do `@Preview(...)`; não usar parênteses no `name`) e abre `androidx.compose.ui.tooling.PreviewActivity` com os extras `composable`, `parameterProviderClassName`, `parameterProviderIndex`.
- Mudou o catálogo? O seeder atualiza instalações existentes; rodar `WorkoutCatalogTest` e copiar o relatório para `docs/rotinas-de-treino.md`.

## Ambiente
Windows; Android SDK em `%LOCALAPPDATA%\Android\Sdk` (plataformas android-36.1 e android-37.2, build-tools 36.1.0/37.0.0, emulador sem system image/AVD, sem cmdline-tools). `local.properties` (ignorado) aponta o SDK. Sem Android Studio. Python via `py` (sem Pillow); Node 24.
Login com Google: criar no Google Cloud (mesmo projeto) um client OAuth **Android** (pacote `br.com.fitway`, SHA-1 da chave; debug desta máquina: `11:96:13:F2:F1:CF:10:74:9C:A9:98:FF:26:32:DC:3F:54:F4:01:5E`) e um client **Aplicativo da Web**; o ID do client Web vai em `fitway.googleWebClientId` (gradle.properties). Vazio = botão mostra "não configurado".
Repositório git só local, sem commits ainda. MCP do Figma (`figma-mcp`) conectado.

## Situação atual e pendências
- 6 telas do Figma + 3 sem design (Player, Agenda e Perfil, feitas com os componentes existentes) funcionando com o Room e conferidas lado a lado com o design.
- Documentos em `docs/` (índice `docs/README.md`): 4 revisões de funcionalidade em `docs/revisoes/` (achados, correções e pendências), rotinas prontas em `docs/rotinas-de-treino.md`, folhas das previews em `docs/views/`.
- Pendências das revisões: player continua contando em segundo plano; exercícios do desafio não contam; `allowBackup="true"` leva nome/e-mail ao backup (decidir); cards de tamanho fixo do Figma cortam com fonte 1,5x (pedir design); água: tirar copo só por toque longo; "Local" não afeta o Explorar.
- Login com Google implementado mas **não testado de verdade**: falta configurar o client ID (ver Ambiente) e testar em aparelho com Google Play. O token não é validado (não há backend); a foto da conta não é exibida (iniciais no lugar).
- Lembretes testados com Robolectric; em aparelho real o alarme inexato pode atrasar alguns minutos.
- Valores do catálogo diferem do mock em alguns cards (ex.: "Treino de Pernas" mostra 95 kcal/20 min). Datas do calendário são reais.
- Sem design: "Academias →" (sem ação) e as telas Player, Agenda e Perfil (pedir design no Figma).
- Textos em inglês do design mantidos na UI: "Good Morning!", "Water". Saudação por horário não implementada.
- O dia selecionado na Atividade e na Agenda não avança sozinho à meia-noite (Home e detalhe avançam).
- Sem backend: agendamento com academias/profissionais não implementado.

## Histórico
- 2026-11-26: projeto criado do zero (Gradle/AGP 9, Room, Ktor, M3, DI manual, tela provisória, testes de API/mappers). compileSdk 37.2 por exigência das libs.
- 2026-11-26: implementadas as 6 telas do Figma (onboarding, home, explorar, atividade, treino, desafio) com tema/tipografia/gradientes do design, navegação type-safe e barra inferior; assets baixados do MCP (fotos reduzidas, SVG→vector); Robolectric para render e testes de UI. 19 testes passando.
- 2026-11-26: funcionalidade dos treinos e agendamentos: Room v2 (AutoMigration), catálogo semeado com tipos, agenda por dia, sessões e progresso, água e perfil; ViewModels em todas as telas; detalhe por id e tipo; player; Agenda; onboarding persistido. 36 testes passando.
- 2026-11-26: removida a tela provisória `ui/workouts`; aba Perfil com login Google (Credential Manager) e nome na Home; lembrete diário dos treinos agendados (AlarmManager + notificação, permissão no onboarding); Room v3. 46 testes passando.
- 2026-11-26: estrutura para Android Studio (README: abrir, JDK, previews, login Google); 55 previews de componentes, itens, telas e rotinas (render por `PreviewRenderTest`, folhas em `docs/views/`); comentários removidos do código; 4 revisões de funcionalidade (`docs/revisoes/`) com correções: dupla contagem do desafio, catálogo recalibrado e atualizado pelo seeder, player sem exercícios, virada do dia (`todayFlow`), anel de tempo, "Começar treino" em outro dia, pedido de permissão de notificação no Perfil, layout com fonte grande; relatório das rotinas em `docs/rotinas-de-treino.md`. 120 testes passando.
