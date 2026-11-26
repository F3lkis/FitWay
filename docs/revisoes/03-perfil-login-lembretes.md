# Revisão 3 — Perfil, login com Google e lembretes

Data: 26/11/2026. Escopo: aba Perfil, login e saída com Google, permissão de notificação, agendamento e conteúdo do lembrete diário.

## Como foi feita

- Leitura de `ProfileScreen`, `ProfileViewModel`, `GoogleSignIn` e `Reminders.kt`.
- Testes com login falso (`FakeGoogleSignIn`), alarmes e notificações simulados pelo Robolectric (`RemindersTest`, `FitWayAppTest`).
- Render do Perfil com e sem login e com fonte ampliada.

## Resultado

| ID | Severidade | Achado | Situação |
|---|---|---|---|
| R3.1 | Média | "Permitir notificações" ia direto às configurações, sem pedir a permissão | Corrigido |
| R3.2 | Risco | Login com Google nunca foi executado em aparelho real | Pendente de configuração |
| R3.3 | Risco | Nome e e-mail entram no backup automático do Android | Decisão pendente |

## Detalhes

**R3.1 Permissão.** Quem passou pelo onboarding antes dos lembretes nunca recebeu o pedido de permissão. O link do Perfil abria as configurações do sistema, um caminho mais longo e confuso.
Correção: o link pede a permissão do Android 13+ primeiro e só abre as configurações se ela for negada ou estiver bloqueada.

**R3.2 Login real.** O fluxo está coberto com login falso, mas depende de um client ID do Google Cloud que ainda não existe. Sem ele, o botão mostra "O login com Google ainda não foi configurado neste app." O token também não é validado, porque não há backend.

**R3.3 Backup.** O manifesto tem `allowBackup="true"`. O banco local, com nome e e-mail da conta, entra no backup automático do Android para a conta Google do próprio usuário. Decidir se isso é desejado ou se o perfil deve ser excluído do backup.

## Verificado sem problemas

- O lembrete é agendado para hoje se o horário ainda não passou, senão para amanhã.
- Desligar o lembrete cancela o alarme; mudar o horário reagenda.
- O alarme é refeito após reiniciar o aparelho, mudar a hora ou o fuso e atualizar o app.
- A notificação lista só os treinos pendentes de hoje e usa o primeiro nome.
- Sem permissão, nenhuma notificação é postada.
- Entrar e sair da conta atualiza a Home na hora.

## Pendências recomendadas

- O alarme é inexato e pode atrasar alguns minutos.
- Sair da conta não apaga o histórico local; o app trata um único usuário por aparelho.
- A foto da conta Google não é exibida; aparecem as iniciais.
