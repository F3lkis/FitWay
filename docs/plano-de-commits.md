# Plano de commits do grupo

Este plano divide o código pronto do FitWay em 6 partes. Cada integrante faz, **com a própria conta do GitHub**, os commits da sua parte numa branch nova chamada `entrega`. As partes são as mesmas do [guia do código](guia-do-codigo.md): leia a sua seção antes de commitar, para saber explicar cada arquivo.

| Ordem | Integrante | Parte | Commits |
|---|---|---|---|
| 1 | Pessoa 1 | Fundação, tema e componentes | 3 |
| 2 | Pessoa 2 | Dados: modelos, banco, catálogo e repositórios | 3 |
| 3 | Pessoa 4 | Treino, desafio e player | 3 |
| 4 | Pessoa 5 | Calendário: Agenda, Atividade e resumo do mês | 4 |
| 5 | Pessoa 6 | Conta, login, perfil, lembretes e documentação | 3 |
| 6 | Pessoa 3 | Navegação, onboarding, Home e Explorar (integração final) | 3 |

A Pessoa 3 commita por último porque a navegação liga todas as telas. O projeto só compila completo depois do último commit; os commits do meio são a divisão do código pronto, não versões que rodam sozinhas.

## Como funciona

- O código final fica na branch `master` (passo 0).
- A branch `entrega` começa vazia. Cada pessoa, na sua vez, copia da `master` só os arquivos da sua parte com `git checkout origin/master -- <caminhos>`, faz o commit e envia.
- Ninguém precisa copiar arquivo à mão, e no fim a `entrega` fica igual à `master`.
- As pessoas fazem a sua vez **uma de cada vez, na ordem da tabela**. Avise o grupo quando terminar.

## Passo 0 — Quem tem o código final (uma vez)

No Android Studio, abra o terminal (**View → Tool Windows → Terminal**) na pasta do projeto:

```powershell
git status
git add -A
git commit -m "Versão final do FitWay"
git push origin master
```

## Preparação de cada integrante (uma vez)

1. Instale o Git e o Android Studio (veja o `README.md`).
2. Configure o Git com o **seu** nome e o **e-mail da sua conta do GitHub**, para o commit aparecer no seu perfil:

   ```powershell
   git config --global user.name "Seu Nome"
   git config --global user.email "seu-email-do-github@exemplo.com"
   ```

3. Clone o repositório (o dono precisa ter adicionado você como colaborador no GitHub):

   ```powershell
   git clone https://github.com/<dono>/FitWay.git
   cd FitWay
   ```

## Passos de cada vez

Antes de cada vez, confirme que você não tem alterações pendentes (`git status` limpo).

### 1. Pessoa 1 — Fundação, tema e componentes

A Pessoa 1 cria a branch vazia:

```powershell
git fetch origin
git switch --orphan entrega
```

`git switch --orphan` cria uma branch sem histórico e tira da pasta os arquivos versionados (eles continuam salvos na `master`). Depois:

```powershell
git checkout origin/master -- .gitignore build.gradle.kts settings.gradle.kts gradle.properties gradle gradlew gradlew.bat app/build.gradle.kts app/proguard-rules.pro app/src/main/AndroidManifest.xml app/src/test/resources app/src/test/java/br/com/fitway/TestFitWayApplication.kt
git commit -m "Configura o projeto Android com Gradle e dependências"

git checkout origin/master -- app/src/main/res licenses tools app/src/main/java/br/com/fitway/ui/theme
git commit -m "Adiciona tema, fontes, imagens e textos do app"

git checkout origin/master -- app/src/main/java/br/com/fitway/ui/components/Badges.kt app/src/main/java/br/com/fitway/ui/components/ComponentPreviews.kt app/src/main/java/br/com/fitway/ui/components/CroppedImage.kt app/src/main/java/br/com/fitway/ui/components/FitWayBottomBar.kt app/src/main/java/br/com/fitway/ui/components/FitWayButton.kt app/src/main/java/br/com/fitway/ui/components/MediaComponents.kt app/src/main/java/br/com/fitway/ui/components/SystemBars.kt app/src/main/java/br/com/fitway/ui/common app/src/test/java/br/com/fitway/ui/components app/src/test/java/br/com/fitway/ui/PreviewRenderTest.kt
git commit -m "Cria os componentes visuais reutilizáveis"

git push -u origin entrega
```

### Para as Pessoas 2 a 6: entrar na branch

```powershell
git fetch origin
git switch entrega
git pull
```

Na primeira vez, `git switch entrega` cria a branch local ligada à `origin/entrega`.

### 2. Pessoa 2 — Dados

```powershell
git checkout origin/master -- app/src/main/java/br/com/fitway/domain/model/Workout.kt app/src/main/java/br/com/fitway/domain/model/Training.kt app/src/main/java/br/com/fitway/domain/model/Partner.kt app/src/main/java/br/com/fitway/data/local app/schemas app/src/main/java/br/com/fitway/data/Mappers.kt
git commit -m "Cria os modelos de domínio e o banco Room"

git checkout origin/master -- app/src/main/java/br/com/fitway/data/catalog app/src/main/java/br/com/fitway/data/Clocks.kt app/src/main/java/br/com/fitway/data/TrainingRepository.kt app/src/main/java/br/com/fitway/data/WorkoutRepository.kt app/src/main/java/br/com/fitway/data/PartnerRepository.kt app/src/main/java/br/com/fitway/data/SafeCall.kt app/src/main/java/br/com/fitway/data/remote app/src/main/java/br/com/fitway/AppContainer.kt app/src/main/java/br/com/fitway/FitWayApplication.kt docs/rotinas-de-treino.md
git commit -m "Adiciona o catálogo de treinos, os repositórios e o container de dependências"

git checkout origin/master -- app/src/test/java/br/com/fitway/TestApp.kt app/src/test/java/br/com/fitway/AppContainerTest.kt app/src/test/java/br/com/fitway/data
git commit -m "Testa banco, migrações, repositórios, catálogo e API"

git push
```

### 3. Pessoa 4 — Treino, desafio e player

```powershell
git checkout origin/master -- app/src/main/java/br/com/fitway/ui/workout app/src/main/java/br/com/fitway/ui/challenge
git commit -m "Implementa as telas de treino e de desafio"

git checkout origin/master -- app/src/main/java/br/com/fitway/ui/player
git commit -m "Implementa o player de treino com cronômetro e descanso"

git checkout origin/master -- app/src/test/java/br/com/fitway/ui/challenge app/src/test/java/br/com/fitway/ui/player docs/revisoes/01-treinos-player-desafios.md
git commit -m "Testa o player e o cronômetro do desafio"

git push
```

### 4. Pessoa 5 — Calendário

```powershell
git checkout origin/master -- app/src/main/java/br/com/fitway/ui/components/WeekStrip.kt app/src/main/java/br/com/fitway/ui/schedule
git commit -m "Cria o calendário semanal e a Agenda com repetição semanal"

git checkout origin/master -- app/src/main/java/br/com/fitway/ui/activity
git commit -m "Implementa a tela de Atividade"

git checkout origin/master -- app/src/main/java/br/com/fitway/domain/model/MonthlyReview.kt app/src/main/java/br/com/fitway/ui/review
git commit -m "Adiciona o resumo do mês"

git checkout origin/master -- app/src/test/java/br/com/fitway/ui/activity app/src/test/java/br/com/fitway/ui/schedule app/src/test/java/br/com/fitway/domain docs/revisoes/02-agenda-atividade-sincronia.md
git commit -m "Testa a Agenda, a Atividade e o resumo do mês"

git push
```

### 5. Pessoa 6 — Conta, login, perfil, lembretes e documentação

```powershell
git checkout origin/master -- app/src/main/java/br/com/fitway/auth app/src/main/java/br/com/fitway/ui/login
git commit -m "Implementa o login com Google e o login pelo nome"

git checkout origin/master -- app/src/main/java/br/com/fitway/ui/profile app/src/main/java/br/com/fitway/reminders app/src/test/java/br/com/fitway/reminders docs/revisoes/03-perfil-login-lembretes.md
git commit -m "Implementa o Perfil e os lembretes diários"

git checkout origin/master -- README.md docs/README.md docs/views docs/loja docs/guia-do-codigo.md docs/publicar-na-play-store.md docs/plano-de-commits.md
git commit -m "Documenta o projeto, o código e a publicação na Play Store"

git push
```

### 6. Pessoa 3 — Navegação, onboarding, Home e Explorar

```powershell
git checkout origin/master -- app/src/main/java/br/com/fitway/ui/onboarding app/src/main/java/br/com/fitway/ui/home app/src/main/java/br/com/fitway/ui/explore app/src/main/java/br/com/fitway/ui/art
git commit -m "Implementa o onboarding, a Home e o Explorar"

git checkout origin/master -- app/src/main/java/br/com/fitway/MainActivity.kt app/src/main/java/br/com/fitway/ui/navigation app/src/main/java/br/com/fitway/ui/sample
git commit -m "Liga as telas com a navegação e os dados das previews"

git checkout origin/master -- app/src/test/java/br/com/fitway/ui/FitWayAppTest.kt app/src/test/java/br/com/fitway/ui/ScreenRenderTest.kt docs/revisoes/04-navegacao-layout-acessibilidade.md
git commit -m "Testa os fluxos entre telas e gera as imagens das telas"

git push
```

## Conferência final (Pessoa 3)

1. A `entrega` precisa estar igual à `master`:

   ```powershell
   git fetch origin
   git diff --stat origin/master origin/entrega
   ```

   O resultado deve ser vazio. O `CLAUDE.md` (anotações do assistente de código) ficou de fora de propósito; se o grupo quiser versioná-lo, a Pessoa 6 adiciona com `git checkout origin/master -- CLAUDE.md`.
2. Abra a branch `entrega` no Android Studio, sincronize o Gradle, rode o app e os testes (`.\gradlew.bat testDebugUnitTest`).
3. No GitHub, em **Settings → General → Default branch**, troque para `entrega` se ela for a versão a ser avaliada.

Trocar o conteúdo da `master` pela `entrega` exige `git push --force`, que apaga o histórico atual da `master` no GitHub e atrapalha quem já clonou. Só façam isso se todos concordarem; trocar a branch padrão resolve o mesmo problema sem apagar nada.

## Se algo der errado

| Problema | Solução |
|---|---|
| `git switch entrega` diz que a branch não existe | Rode `git fetch origin` antes; confira se a pessoa anterior fez `git push` |
| `git push` recusado (`rejected`) | Alguém enviou antes de você: `git pull --rebase` e depois `git push` |
| Commit saiu com o nome errado | Antes do push: `git commit --amend --reset-author --no-edit` depois de corrigir o `git config` |
| `git checkout origin/master -- <caminho>` diz que o caminho não existe | Confira se o passo 0 foi enviado (`git log origin/master -1`) e copie o comando inteiro, sem quebrar a linha |
