# FitWay — app Android de treinos

App para criar, adaptar e acompanhar treinos conforme a rotina, o ambiente (casa, academia, ar livre, trabalho) e o perfil da pessoa. Público: trabalhadores, idosos, atletas e quem busca praticidade.

Funções: login (Google ou só o nome), saudação pelo horário, catálogo de treinos, player com cronômetro, desafios, agenda com repetição semanal, atividade da semana, resumo do mês e lembrete diário. Os dados ficam no aparelho (Room).

## Documentação

- [Guia do código](docs/guia-do-codigo.md): arquitetura e explicação de cada parte, para o grupo apresentar.
- [Publicar na Play Store](docs/publicar-na-play-store.md)
- [Plano de commits do grupo](docs/plano-de-commits.md)
- [Revisões, rotinas e imagens das telas](docs/README.md)

## Requisitos

- **Android Studio** recente, com suporte ao Android Gradle Plugin 9.5 (o Studio avisa se precisar atualizar).
- **Android SDK** com a plataforma **Android 37.2** (compileSdk). O Studio oferece a instalação na primeira sincronização.
- Não é preciso instalar Java: o Studio usa o JDK embutido (JBR).

| Item | Versão |
|---|---|
| Android Gradle Plugin | 9.5.3 |
| Gradle (wrapper) | 9.9.2 |
| Kotlin | 2.4.21 |
| Compose BOM | 2026.11.01 |
| Room | 2.8.5 (banco v4) |
| minSdk / targetSdk / compileSdk | 26 / 36 / 37.2 |

## Abrir e rodar no Android Studio

1. **File → Open** e escolha a pasta raiz `FitWay` (a que tem `settings.gradle.kts`), não a pasta `app`.
2. Confira o JDK do Gradle: **Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK** = *Embedded JDK (jbr)*.
3. Espere a sincronização do Gradle terminar. O Studio cria o `local.properties` com o caminho do SDK e baixa as dependências.
4. Crie um emulador em **Tools → Device Manager → Create Virtual Device** (por exemplo Pixel 8). Para testar o login com Google, escolha uma imagem com **Google Play**.
5. Escolha a configuração **app** e o emulador ou aparelho, e clique em **Run ▶** (Shift + F10).

Logs: **View → Tool Windows → Logcat**.

### Previews das telas

Abra um arquivo de tela ou componente (por exemplo `ui/home/HomeScreen.kt`) e use o modo **Split** ou **Design** no canto superior direito do editor. As previews usam os dados de `ui/sample/PreviewData.kt` e estão em grupos: Componentes, Telas, Telas do player, Itens da Home, do Explorar, da Atividade, da Agenda, do Perfil, do Login e do Resumo, Rotinas do catálogo e Desafios do catálogo.

### Testes

Clique com o botão direito em `app/src/test/java` → **Run 'Tests in…'**, ou rode no terminal do Studio:

```powershell
.\gradlew.bat testDebugUnitTest                                   # todos os testes (Robolectric, sem emulador)
.\gradlew.bat testDebugUnitTest --tests "*ScreenRenderTest"       # PNGs das telas em app/build/outputs/screens/
.\gradlew.bat testDebugUnitTest --tests "*PreviewRenderTest"      # PNGs das previews em app/build/outputs/previews/
.\gradlew.bat testDebugUnitTest --tests "*WorkoutCatalogTest"     # relatório das rotinas em app/build/outputs/catalog/
```

O terminal do Android Studio já usa o JDK do Studio. Num terminal fora dele, defina antes `$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"`.

## Configurações em `gradle.properties`

| Propriedade | Uso |
|---|---|
| `fitway.apiBaseUrl` | Endereço da API (padrão `http://10.0.2.2:8080/`, o computador visto pelo emulador; precisa terminar com `/`) |
| `fitway.googleWebClientId` | ID do client OAuth **Web** do Google. Vazio = login só pelo nome |

### Login com Google

1. No Google Cloud, crie um client OAuth **Android** com o pacote `br.com.fitway` e o SHA-1 da chave (no Studio: painel **Gradle → app → Tasks → android → signingReport**).
2. No mesmo projeto, crie um client OAuth **Aplicativo da Web** e coloque o ID dele em `fitway.googleWebClientId`.
3. Teste num emulador ou aparelho com Google Play e uma conta Google.

## Estrutura

```
FitWay/
├── app/
│   ├── src/main/java/br/com/fitway/   código (auth, data, domain, reminders, ui)
│   ├── src/main/res/                  textos, fotos, ícones e fontes
│   ├── src/test/                      testes
│   └── schemas/                       esquemas do Room (versionados)
├── gradle/                            catálogo de versões e wrapper
├── docs/                              documentação
├── licenses/                          licenças das fontes Lato e Poppins
└── tools/svg2vd.py                    conversor de SVG do Figma para VectorDrawable
```

## Problemas comuns

| Problema | Solução |
|---|---|
| "compileSdk 37.2 not found" | **Tools → SDK Manager** → instale *Android 37.2* |
| O Studio diz que o AGP é mais novo do que ele suporta | Atualize o Android Studio |
| Erro de JDK ou `jlink` ao sincronizar | Gradle JDK = *Embedded JDK (jbr)* (passo 2 acima) e **File → Sync Project with Gradle Files** |
| Botão "Entrar com Google" mostra "não configurado" | Normal sem `fitway.googleWebClientId`; use o login pelo nome |

Fontes Lato e Poppins sob a SIL Open Font License (pasta `licenses/`).
