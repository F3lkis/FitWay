# Como publicar o FitWay na Google Play

Guia passo a passo para levar o FitWay do Android Studio até a Play Store. As regras do Google mudam com frequência: antes de cada etapa, confira o texto atual no Play Console e na [Central de Ajuda do Play Console](https://support.google.com/googleplay/android-developer).

## 1. O que falta no app antes de publicar

Resolva estes itens antes de gerar a versão de loja.

| Item | Situação hoje | O que fazer |
|---|---|---|
| Ícone do app | O `AndroidManifest.xml` não tem `android:icon`, então o app usa o ícone padrão do Android | No Android Studio: clique com o botão direito em `app` → **New → Image Asset** → *Launcher Icons (Adaptive and Legacy)*. Depois adicione `android:icon="@mipmap/ic_launcher"` e `android:roundIcon="@mipmap/ic_launcher_round"` na tag `<application>` |
| Identificador do app | `applicationId = "br.com.fitway"` em `app/build.gradle.kts` | Ele não pode mudar depois da primeira publicação e precisa ser único na Play. Se já existir outro app com esse id, troque antes de publicar |
| Versão | `versionCode = 1`, `versionName = "0.1.0"` | Cada envio à Play precisa de um `versionCode` maior que o anterior. Use `versionName = "1.0.0"` no lançamento |
| Login com Google | `fitway.googleWebClientId` está vazio em `gradle.properties` | Sem ele o app funciona com o login só pelo nome. Para usar o Google, veja a seção 7 |
| API | `fitway.apiBaseUrl` aponta para `http://10.0.2.2:8080/` (o computador visto pelo emulador) | A interface atual não chama a API. Quando houver servidor, use um endereço `https://` real |
| Backup | `android:allowBackup="true"` envia o banco (nome e e-mail) para o backup do Android | Decida se fica assim e declare isso na seção de segurança dos dados |
| Política de privacidade | Não existe | Obrigatória para apps com login. Veja a seção 4.3 |

## 2. Conta de desenvolvedor

1. Acesse [play.google.com/console](https://play.google.com/console) com a conta Google que vai ser a dona do app (de preferência uma conta do grupo, não pessoal).
2. Escolha o tipo de conta: **Pessoal** ou **Organização** (organização exige número D-U-N-S).
3. Pague a taxa única de registro (US$ 25 na data deste guia).
4. Conclua a verificação de identidade pedida pelo Console. Pode levar alguns dias.
5. Contas pessoais criadas recentemente precisam fazer um **teste fechado** antes de liberar a produção. Na data deste guia, a regra era ter pelo menos 12 testadores inscritos por 14 dias seguidos. Confira o número atual no Console.

## 3. Gerar o pacote assinado (AAB)

A Play só aceita **Android App Bundle (`.aab`)**. Ele é assinado com uma **chave de upload** criada por vocês, e a Play assina o app final com a chave dela (Play App Signing).

### 3.1 Pelo Android Studio (recomendado)

1. Menu **Build → Generate Signed App Bundle or APK…** → **Android App Bundle** → **Next**.
2. Em *Key store path*, clique em **Create new…**:
   - salve o arquivo fora do projeto, por exemplo `Documentos\fitway-upload.jks`;
   - escolha senhas fortes para o arquivo e para a chave;
   - *Alias*: `upload`; *Validity*: 25 anos ou mais;
   - preencha nome e organização.
3. **Next** → variante **release** → **Create**.
4. O arquivo sai em `app/release/app-release.aab` (o Studio mostra o link ao terminar).

Guarde o `.jks` e as senhas em dois lugares seguros (por exemplo, um gerenciador de senhas e um pen drive). **Nunca** coloque o `.jks` no Git: o `.gitignore` já ignora `*.jks`, `*.keystore` e `keystore.properties`. Se a chave de upload for perdida, dá para pedir a troca ao suporte da Play, mas o processo é lento.

### 3.2 Pelo terminal (opcional)

Para gerar o AAB sem o assistente, crie na raiz um `keystore.properties` (ignorado pelo Git):

```properties
storeFile=C:\\Users\\<voce>\\Documents\\fitway-upload.jks
storePassword=<senha do arquivo>
keyAlias=upload
keyPassword=<senha da chave>
```

Adicione ao `app/build.gradle.kts`, dentro de `android { }`:

```kotlin
signingConfigs {
    create("release") {
        val file = rootProject.file("keystore.properties")
        if (file.exists()) {
            val props = java.util.Properties().apply { file.inputStream().use(::load) }
            storeFile = file(props.getProperty("storeFile"))
            storePassword = props.getProperty("storePassword")
            keyAlias = props.getProperty("keyAlias")
            keyPassword = props.getProperty("keyPassword")
        }
    }
}
```

E, em `buildTypes { release { … } }`, a linha `signingConfig = signingConfigs.getByName("release")`. Depois:

```powershell
.\gradlew.bat bundleRelease
```

O arquivo sai em `app/build/outputs/bundle/release/app-release.aab`.

### 3.3 Testar a versão release antes de enviar

No Android Studio, troque a variante para **release** em **Build → Select Build Variant** e rode no emulador ou no aparelho. Confira: abrir o app, login pelo nome, agendar um treino, rodar o player, abrir o resumo do mês e receber o lembrete.

## 4. Criar o app no Play Console

1. **Criar app** → nome `FitWay`, idioma padrão **Português (Brasil)**, tipo **App**, **Gratuito** → aceite as declarações.
2. No painel, siga a lista **Configurar seu app**. Cada item abaixo é uma tarefa dessa lista.

### 4.1 Acesso ao app

Informe que todo o app fica disponível sem credenciais especiais: o revisor pode entrar digitando só um nome quando o Google não estiver disponível. Se o login com Google estiver configurado, explique os dois caminhos.

### 4.2 Anúncios, público-alvo e classificação

- **Anúncios**: o app não tem anúncios.
- **Público-alvo**: escolha as faixas de 18 anos ou mais (o app não foi feito para crianças).
- **Classificação do conteúdo**: responda ao questionário (app de fitness, sem violência, sem compras, sem conteúdo gerado por usuários). O resultado esperado é Livre.
- **Categoria**: Saúde e fitness.
- **Declaração de apps de saúde**: apps de saúde e fitness precisam preencher essa declaração. Marque as funções de *fitness / atividade física*.

### 4.3 Política de privacidade

Publique uma página pública com a política. Uma forma gratuita é o GitHub Pages do próprio repositório. A política precisa dizer:

- quais dados existem: nome e e-mail da conta Google (ou só o nome digitado), treinos, agenda, sessões e copos de água;
- onde ficam: só no aparelho (banco local), com o histórico apagado depois do mês anterior;
- o que sai do aparelho: o login passa pelo serviço do Google, e o backup automático do Android pode copiar o banco para a conta Google da pessoa;
- que não há venda nem compartilhamento com terceiros;
- um e-mail de contato do grupo.

Cole o link em **Política do app → Política de privacidade**.

### 4.4 Segurança dos dados

Responda de acordo com a política. Pelas regras da Play, um dado só conta como **coletado** quando sai do aparelho. Hoje o app não envia nada para servidor próprio. Revise com cuidado o efeito do login com Google e do backup automático antes de responder, e mantenha as respostas iguais ao que a política diz.

## 5. Ficha da loja

Em **Crescer → Presença na loja → Versão principal da página**:

| Campo | Limite | Sugestão |
|---|---|---|
| Nome do app | 30 caracteres | FitWay |
| Descrição curta | 80 caracteres | Treinos para casa, academia e rua, com agenda e resumo do mês |
| Descrição completa | 4.000 caracteres | Fale do catálogo de treinos, do player com cronômetro, da agenda semanal, dos lembretes e do resumo do mês |
| Ícone | PNG 512 × 512, até 1 MB | Exportado do mesmo desenho do ícone do app |
| Gráfico de recursos | PNG ou JPG 1024 × 500 | Use as cores do app (lima `#BBF246` e grafite `#192126`) |
| Capturas de tela (celular) | 2 a 8 imagens; o lado maior pode ter no máximo o dobro do menor | Veja abaixo |

**Capturas de tela:** `.\gradlew.bat testDebugUnitTest --tests "*ScreenRenderTest"` gera PNGs em `app/build/outputs/screens/`, mas eles têm 1170 × 2532 px, proporção maior que 2:1, e a Play recusa. Corte para 1170 × 2340 (tire a faixa de baixo) ou faça as capturas no emulador (botão de câmera da barra lateral). Boas telas para mostrar: Home, Explorar, treino, player, Agenda com a repetição semanal e resumo do mês.

## 6. Testes e lançamento

1. **Teste interno** (até 100 testadores, liberado em minutos): **Testar e lançar → Teste interno → Criar nova versão** → envie o `.aab` → adicione os e-mails do grupo → publique. Cada pessoa instala pelo link de inscrição.
2. **Teste fechado**: exigido para contas pessoais novas (seção 2). Crie uma lista de testadores, envie a mesma versão ou uma mais nova e mantenha o teste pelo tempo exigido.
3. **Produção**: **Produção → Criar nova versão** → escolha o AAB → escreva as notas da versão, por exemplo:

   ```
   Primeira versão do FitWay:
   - Catálogo com 16 treinos, aquecimentos e desafios
   - Player com cronômetro e descanso
   - Agenda com repetição semanal e lembrete diário
   - Resumo do mês com seus resultados
   ```

4. **Revisar versão → Iniciar lançamento**. Use lançamento gradual (por exemplo 20%) e aumente depois.
5. A revisão do Google pode levar de horas a vários dias. Se o app for recusado, o motivo chega por e-mail e aparece no Console; corrija, aumente o `versionCode` e envie de novo.

## 7. Login com Google na versão da loja

O login usa o Credential Manager e precisa de dois clients OAuth no **mesmo projeto** do Google Cloud:

1. Client **Aplicativo da Web**: o ID dele vai em `gradle.properties` → `fitway.googleWebClientId=<id>.apps.googleusercontent.com`.
2. Clients **Android** com o pacote `br.com.fitway`, um para cada SHA-1:
   - o da chave de **debug** (rode a tarefa Gradle `signingReport` no Android Studio), para testar no computador;
   - o da chave de **assinatura do app** da Play: Play Console → **Testar e lançar → Integridade do app → Assinatura do app**. Sem esse SHA-1, o login funciona no seu computador mas falha em quem baixou pela loja.
3. Configure a **tela de consentimento OAuth** (nome do app, e-mail de suporte, link da política de privacidade) e publique-a.

## 8. Atualizações

1. Aumente `versionCode` (por exemplo 1 → 2) e ajuste `versionName` em `app/build.gradle.kts`.
2. Se o banco mudou, crie a migração do Room (veja o `CLAUDE.md`) e rode os testes: `.\gradlew.bat testDebugUnitTest`.
3. Gere o AAB assinado com a **mesma chave de upload**.
4. Envie primeiro para o teste interno e depois promova para produção.

## Checklist final

- [ ] Ícone do app adicionado ao manifesto
- [ ] `versionCode` e `versionName` atualizados
- [ ] Versão release testada no aparelho
- [ ] `.jks` e senhas guardados fora do repositório
- [ ] Política de privacidade publicada
- [ ] Acesso ao app, anúncios, público-alvo, classificação, segurança dos dados e declaração de saúde preenchidos
- [ ] Ficha da loja com ícone, gráfico de recursos e capturas de tela no tamanho aceito
- [ ] Teste interno (e, se exigido, teste fechado) concluído
- [ ] SHA-1 da assinatura da Play cadastrado no Google Cloud, se o login com Google estiver ativo
