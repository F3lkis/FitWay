# FitWay - App Android de Treinos

Aplicativo Android que permite criar, adaptar e compartilhar treinos conforme rotina, ambiente (casa, academia, ar livre, trabalho) e perfil da pessoa. Conecta usuários a academias e profissionais de fitness.

**Público-alvo:** Trabalhadores, idosos, atletas e quem busca praticidade no exercício.

---

## 📋 Requisitos

- **Java 17** ou superior
- **Android SDK** API 26+ (minSdk) a API 36+ (targetSdk)
- **Gradle 9.9.2** (wrapper incluído)
- **Git** (opcional, para versionamento)
- **Windows/Mac/Linux**

### Versões da Stack
- **AGP:** 9.5.3
- **Kotlin:** 2.4.21
- **Compose:** 2026.11.01
- **Room:** 2.8.5
- **Ktor:** 3.6.2
- **Target SDK:** 36
- **Compile SDK:** 37.2

---

## 🚀 Configuração do Ambiente

### 1. Pré-requisitos no Windows (PowerShell)

```powershell
# Verificar se Java 17 está instalado
java -version

# Se não tiver Java 17, fazer download em:
# https://www.oracle.com/java/technologies/downloads/#java17
# Adicionar ao PATH ou definir JAVA_HOME
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17.0.0"
```

### 2. Configurar Android SDK

```powershell
# Adicionar SDK ao PATH (opcional, geralmente já vem configurado)
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:Path += ";$env:ANDROID_HOME\platform-tools"
```

### 3. Instalar componentes do Android SDK

No Android Studio ou via CLI:
- **API 36** (targetSdk)
- **API 37.2** (compileSdk) ← **Obrigatório**
- **Build-tools 37.0.0**
- **Emulador Android** (opcional, para testes)

### 4. Clonar o Repositório

```powershell
# Dentro da pasta do seu projeto
cd C:\Users\<seu-usuario>\Documents\GitHub\FitWay
```

---

## 🏃 Rodando no Android Studio

### Opção 1: Sem Android Studio (Gradle CLI)

```powershell
# Definir Java 17
$env:JAVA_HOME = "C:\Users\felipe.lira\.jdks\ms-17.0.18"

# 1. Compilar APK de debug
.\gradlew.bat assembleDebug

# Output: app/build/outputs/apk/debug/app-debug.apk

# 2. Instalar no emulador/dispositivo conectado
.\gradlew.bat installDebug

# 3. Executar testes
.\gradlew.bat testDebugUnitTest

# 4. Renderizar telas (screenshots)
.\gradlew.bat testDebugUnitTest --tests "*ScreenRenderTest"
# Output: app/build/outputs/screens/
```

### Opção 2: Com Android Studio

1. **Versão do Studio:** use uma versão que suporte o AGP 9.5 (o projeto usa Gradle 9.9.2 e compileSdk 37.2). Se o Studio avisar que o AGP é mais novo do que ele suporta, atualize o Studio.
2. **Abrir:** File → Open → selecione a pasta raiz `FitWay` (a que tem `settings.gradle.kts`), não a pasta `app`.
3. **JDK do Gradle:** Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK = JDK 17 (ou o JBR embutido do Studio).
4. **Sincronizar:** na primeira sincronização o Studio baixa o SDK 37.2 e as dependências, e cria o `local.properties` se ele não existir.
5. **Executar:** escolha a configuração `app` e um emulador ou aparelho e clique em Run (▶ ou Shift + F10).
6. **Logcat:** View → Tool Windows → Logcat.

### Views de cada item (Compose Preview)

Abra um arquivo de tela ou de componente e use o modo **Split** ou **Design** no canto superior direito do editor. As previews usam os dados de `ui/sample/PreviewData.kt`, sem banco, e estão organizadas em grupos:

| Grupo | Onde | O que mostra |
|---|---|---|
| Componentes | `ui/components/ComponentPreviews.kt` | Botões, barra inferior em cada aba, badges, pill de mídia, linhas de exercício, barras de topo, semana, fotos |
| Telas | cada `XxxScreen.kt` | Cada tela e seus estados: vazio, sem login, outro dia, descanso, dia passado, aquecimento |
| Telas do player | `ui/player/PlayerScreen.kt` | Repetições, descanso, pausa, fim e treino sem exercícios |
| Itens da Home / do Explorar / da Atividade / da Agenda / do Perfil | cada `XxxScreen.kt` | Cards e blocos de cada tela isolados |
| Rotinas do catálogo | `ui/workout/WorkoutScreen.kt` | Uma preview por treino e aquecimento pronto |
| Desafios do catálogo | `ui/challenge/ChallengeScreen.kt` | Uma preview por desafio pronto |

Para gerar todas as previews como PNG sem abrir o Studio:

```powershell
.\gradlew.bat testDebugUnitTest --tests "*PreviewRenderTest"
# Output: app/build/outputs/previews/<Arquivo>-<Preview>.png
```

As folhas prontas com todas elas estão em `docs/views/`.

### Login com Google

Sem configuração, o botão "Entrar com Google" do Perfil avisa que o login não está configurado. Para ativar:

1. No Google Cloud, crie um client OAuth **Android** com o pacote `br.com.fitway` e o SHA-1 da chave de assinatura (debug: `.\gradlew.bat signingReport`).
2. No mesmo projeto, crie um client OAuth **Aplicativo da Web**.
3. Coloque o ID do client Web em `gradle.properties`: `fitway.googleWebClientId=<id>.apps.googleusercontent.com`.
4. Teste em um aparelho ou emulador com Google Play e uma conta Google.

---

## 📱 Executar no Emulador

### Criar/Iniciar um Emulador

```powershell
# Listar emuladores disponíveis
$env:ANDROID_HOME\emulator\emulator.exe -list-avds

# Iniciar um emulador (substitua "Pixel_6_API_36" pelo nome do seu)
$env:ANDROID_HOME\emulator\emulator.exe -avd Pixel_6_API_36

# Aguardar até que o emulador esteja pronto (2-3 min)
```

### Instalar e Rodar

```powershell
# Com o emulador aberto:
$env:JAVA_HOME = "C:\Users\felipe.lira\.jdks\ms-17.0.18"
.\gradlew.bat installDebug
```

---

## 🔄 Fluxo de Desenvolvimento

### Estrutura de Pastas

```
FitWay/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/br/com/fitway/        # Código-fonte
│   │   │   │   ├── domain/                # Modelos de negócio
│   │   │   │   ├── data/                  # Repositórios, Room, API
│   │   │   │   └── ui/                    # Composables, ViewModels, Temas
│   │   │   └── res/                       # Recursos (strings, drawables, fonts)
│   │   └── test/                          # Testes unitários
│   ├── build.gradle.kts
│   └── schemas/                           # Schema do Room (versionado)
├── gradle/                                # Dependências centralizadas
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── docs/                                  # Revisões, rotinas de treino e views
├── gradlew / gradlew.bat                  # Gradle wrapper
└── CLAUDE.md                              # Documentação do projeto
```

### Arquitetura

- **UI:** Jetpack Compose + Material Design 3
- **Persistência:** Room Database v3
- **Rede:** Ktor Client + Coroutines
- **Injeção de Dependência:** Manual (AppContainer)
- **Navegação:** Compose Navigation com rotas type-safe

---

## 🧪 Executar Testes

```powershell
# Todos os testes
.\gradlew.bat testDebugUnitTest

# Teste específico
.\gradlew.bat testDebugUnitTest --tests "*PlayerViewModelTest"

# Renderizar telas com dados reais
.\gradlew.bat testDebugUnitTest --tests "*ScreenRenderTest"
# Output: app/build/outputs/screens/

# Renderizar todas as previews
.\gradlew.bat testDebugUnitTest --tests "*PreviewRenderTest"
# Output: app/build/outputs/previews/

# Gerar o relatório das rotinas de treino
.\gradlew.bat testDebugUnitTest --tests "*WorkoutCatalogTest"
# Output: app/build/outputs/catalog/rotinas-de-treino.md
```

Relatórios de revisão, rotinas e views ficam em [docs/](docs/README.md).

---

## 📦 Gerar APK para Produção

### APK de Release

```powershell
# 1. Gerar APK de release
.\gradlew.bat assembleRelease

# Output: app/build/outputs/apk/release/app-release-unsigned.apk
```

### AAB (Android App Bundle) - Recomendado para Play Store

```powershell
# 1. Gerar bundle
.\gradlew.bat bundleRelease

# Output: app/build/outputs/bundle/release/app-release.aab
```

> **Nota:** A versão release precisa ser **assinada com uma keystore**. Veja a seção abaixo.

---

## 🔐 Criar Keystore para Assinatura

```powershell
# 1. Criar keystore (primeira vez)
keytool.exe -genkey -v -keystore $env:USERPROFILE\fitway.keystore `
  -keyalg RSA -keysize 2048 -validity 10000 `
  -alias fitway-key

# Será solicitado: senha, nome, email, etc.
# Guarde a senha em local seguro!

# 2. Verificar keystore criado
keytool.exe -list -v -keystore $env:USERPROFILE\fitway.keystore
```

---

## 🎯 Passo a Passo: Publicar na Play Store

### **Fase 1: Preparação**

#### 1.1 Criar Conta Google Play Developer

1. Acesse: https://play.google.com/apps/publish/
2. Faça login com sua conta Google
3. Pague a taxa única de registro ($25 USD)
4. Preencha os dados da empresa/desenvolvedor

#### 1.2 Criar App na Console

1. No Play Console, clique em **"Criar aplicativo"**
2. Preencha:
   - **Nome do app:** FitWay
   - **Idioma padrão:** Português (Brasil)
   - **Classificação:** Saúde e Fitness / Health & Fitness
   - Aceitar termos

#### 1.3 Compilar AAB Assinado

```powershell
# Se ainda não criou keystore, criar conforme seção anterior

# Adicionar credenciais ao arquivo de build (create local.properties se não existir):
# ou adicionar ao gradle.properties:

# Gerar AAB assinado
.\gradlew.bat bundleRelease -Pandroid.injected.signing.store.file="$env:USERPROFILE\fitway.keystore" `
  -Pandroid.injected.signing.store.password="SUA_SENHA_KEYSTORE" `
  -Pandroid.injected.signing.key.alias="fitway-key" `
  -Pandroid.injected.signing.key.password="SUA_SENHA_CHAVE"
```

**Alternativa (recomendado):** Criar `signing.properties` local (não commitar):

```properties
# signing.properties (adicionar a .gitignore)
storeFile=C:\\Users\\<seu-usuario>\\fitway.keystore
storePassword=SUA_SENHA_KEYSTORE
keyAlias=fitway-key
keyPassword=SUA_SENHA_CHAVE
```

E adicionar ao `build.gradle.kts` do `app/`:

```kotlin
signingConfigs {
    create("release") {
        val signingFile = rootProject.file("signing.properties")
        if (signingFile.exists()) {
            val signingProperties = Properties().apply {
                load(signingFile.inputStream())
            }
            storeFile = file(signingProperties.getProperty("storeFile"))
            storePassword = signingProperties.getProperty("storePassword")
            keyAlias = signingProperties.getProperty("keyAlias")
            keyPassword = signingProperties.getProperty("keyPassword")
        }
    }
}

buildTypes {
    release {
        signingConfig = signingConfigs.getByName("release")
        isMinifyEnabled = true
        proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
}
```

Então:

```powershell
.\gradlew.bat bundleRelease
# Output: app/build/outputs/bundle/release/app-release.aab
```

---

### **Fase 2: Configurar Detalhes do App no Play Console**

#### 2.1 Informações Básicas

1. No Play Console, vá para **Detalhes do app**
2. Preencha:
   - **Título do app:** FitWay
   - **Descrição curta:** (até 80 caracteres)
   - **Descrição completa:** Descrever recursos, público-alvo
   - **Idioma:** Português (Brasil)

#### 2.2 Categorias e Classificação

- **Categoria:** Saúde e fitness
- **Classificação de conteúdo:** Responder questionário (geralmente "Excelente")
- **Dados e segurança:** Descrever permissões e privacidade

#### 2.3 Ícone e Screenshots

1. **Ícone do app:**
   - Dimensões: 512 × 512 px, PNG
   - Colocar em `app/src/main/res/mipmap-xxxhdpi/ic_launcher.png`

2. **Screenshots:**
   - Mínimo 2, máximo 8
   - Dimensões: 540 × 960 px (mobile)
   - Ou renderizar via testes: `.\gradlew.bat testDebugUnitTest --tests "*ScreenRenderTest"`

3. **Preview em destaque:**
   - Imagem 1024 × 500 px (opcional)

4. **Vídeo promocional:**
   - YouTube URL (opcional)

#### 2.4 Descrição do App na Loja

```
# Descrição curta:
"Treinos personalizados para qualquer lugar"

# Descrição completa:
FitWay é seu assistente de fitness pessoal.

✅ Crie treinos adaptados à sua rotina
✅ Escolha seu ambiente: casa, academia, rua
✅ Desafios diários para você se motivar
✅ Histórico de atividades e progresso
✅ Encontre academias e profissionais perto de você

Comece agora e alcance seus objetivos!
```

#### 2.5 Configurações de Privacidade

1. Ir para **Privacidade** e segurança
2. Se o app não coleta dados de usuário: selecionar "Não declarar"
3. Responder questões sobre coleta de dados, anúncios, etc.

---

### **Fase 3: Upload e Revisão**

#### 3.1 Upload do AAB

1. No Play Console, vá para **Versões** → **Produção**
2. Clique em **Criar nova versão**
3. Arraste o arquivo `app-release.aab` ou clique para selecionar
4. Aguarde o upload (5-10 min)

#### 3.2 Configurar Notas de Lançamento

```
Versão: 1.0.0
Data: 26/11/2026

Destaques:
• Versão inicial
• 16 treinos do catálogo
• Agendamento de treinos
• Histórico de atividades
• Integração com academia
```

#### 3.3 Revisar Antes de Publicar

1. Android Studio automaticamente:
   - Testa compatibilidade de API
   - Valida permissões
   - Verifica assinatura

2. Clique em **Revisar**

3. Aceitar termos e marcar tudo como **Pronto** ✓

#### 3.4 Publicar

1. Clique em **Começar rollout em Produção**
2. Escolha a porcentagem:
   - **5%** (fase inicial para testar)
   - **100%** (todos os usuários)
3. Confirmar

---

### **Fase 4: Monitoramento Pós-Publicação**

#### 4.1 Aguardar Revisão do Google

- Tempo típico: **2-3 horas**
- Google analisa:
  - Funcionalidade básica
  - Segurança
  - Privacidade
  - Conformidade com políticas

#### 4.2 Verificar Status

No Play Console → **Versões** → você verá:
- 🟡 "Em revisão"
- 🟢 "Publicado" (ativa)
- 🔴 "Rejeitado" (se houver problemas)

#### 4.3 Se Rejeitado

Google enviará email com motivos. Corrigir e fazer upload de nova versão.

---

## 📊 Monitorar Após Publicação

### Métricas Importantes

No Play Console → **Estatísticas:**

| Métrica | O que é |
|---------|---------|
| **Instalações** | Total de downloads |
| **Usuários ativos** | Diários/Semanais/Mensais |
| **Avaliações** | Estrelas (1-5) e comentários |
| **Crashes** | Erros reportados automaticamente |
| **Retenção** | % de usuários que voltam |

### Responder Avaliações

1. Va para **Avaliações** → **Todas as avaliações**
2. Clique em uma avaliação negativa
3. Responda ao usuário (máximo 350 caracteres)
4. Google enviará a resposta automaticamente

---

## 🛠️ Troubleshooting

| Problema | Solução |
|----------|---------|
| ❌ "Gradle sync failed" | Verificar Java 17 e SDK API 37.2 |
| ❌ "compileSdk 37 not found" | Instalar via SDK Manager |
| ❌ "Keystore not found" | Verificar caminho absoluto em signing.properties |
| ❌ "AAB inválido" | Incrementar `versionCode` em `build.gradle.kts` |
| ❌ "App rejeitado" | Revisar email do Google com detalhes |

---

## 📞 Suporte e Links Úteis

- [Google Play Console Docs](https://support.google.com/googleplay/android-developer)
- [Android Developer Docs](https://developer.android.com/docs)
- [Jetpack Compose Docs](https://developer.android.com/jetpack/compose)
- [Room Database Docs](https://developer.android.com/training/data-storage/room)

---

## 📝 Versioning

Atualizar `versionCode` e `versionName` em `app/build.gradle.kts`:

```kotlin
android {
    defaultConfig {
        versionCode = 2        // Sempre incremenete (Play Store obriga)
        versionName = "1.1.0"  // Formato: major.minor.patch
    }
}
```

---

## 📄 Licença

© 2026 FitWay. Todos os direitos reservados.

---

**Última atualização:** 26/11/2026
