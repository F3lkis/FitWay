# Revisão 2 — Agenda, Atividade e sincronia entre telas

Data: 26/11/2026. Escopo: agendamentos, status dos dias, métricas da Atividade, atualização do catálogo e consistência entre Home, Atividade, Agenda e detalhe.

## Como foi feita

- Leitura de `TrainingRepository`, `DayPlan`, `CatalogSeeder`, `ActivityViewModel`, `HomeViewModel` e `ScheduleViewModel`.
- Testes de repositório com banco em memória e testes de fluxo entre telas (`FitWayAppTest`).
- Simulação de instalação antiga para checar se rotinas corrigidas chegam ao usuário.

## Resultado

| ID | Severidade | Achado | Situação |
|---|---|---|---|
| R2.1 | Alta | Quem já tinha o app nunca recebia rotinas corrigidas | Corrigido |
| R2.2 | Média | Anel "Tempo de treino" não chegava a 100% com tudo concluído | Corrigido |
| R2.3 | Média | "Hoje" parava de mudar se o app atravessasse a meia-noite aberto | Corrigido |
| R2.4 | Média | "Começar treino" em outro dia gravava a execução como sendo de hoje | Corrigido |

## Detalhes

**R2.1 Catálogo não atualizava.** O seeder só inseria rotinas que faltavam. Qualquer correção no catálogo, como a recalibração da revisão 1, nunca chegava a instalações existentes.
Correção: o seeder compara cada rotina do catálogo com a do banco e atualiza as que mudaram, mantendo o mesmo id. Agendamentos e histórico continuam ligados à rotina.
Teste: `TrainingRepositoryTest.seedingUpdatesRoutinesChangedSinceTheInstalledVersion`.

**R2.2 Anel de tempo.** O anel dividia o tempo realmente treinado pela duração anunciada. Quem terminava os treinos mais rápido, ou pulava descansos, nunca via 100%.
Correção: o anel mostra a fração concluída do tempo planejado do dia, ponderada pela duração de cada treino.

**R2.3 Virada do dia.** Home e detalhe calculavam "hoje" uma única vez. Com o app aberto depois da meia-noite, a Home seguia mostrando os treinos de ontem.
Correção: um fluxo de data que emite de novo à meia-noite (`todayFlow`). Teste: `TodayFlowTest`, com relógio virtual.

**R2.4 Botão da Atividade.** Com um dia futuro selecionado, "Começar treino" abria o treino daquele dia, mas toda execução é gravada como de hoje. O progresso aparecia no dia errado.
Correção: o botão só inicia treino quando o dia selecionado é hoje; nos outros dias abre a Agenda daquele dia. Teste: `ActivityUiStateTest`.

## Verificado sem problemas

- Agendar ou remover na Agenda atualiza Home e Atividade na hora.
- O mesmo treino não entra duas vezes no mesmo dia.
- Dias passados não aceitam novos treinos.
- Status do dia correto: descanso, planejado, concluído e perdido.
- A água fica entre zero e a meta do dia.

## Pendências recomendadas

- O "Local" da Atividade só ordena as sugestões da Agenda; o Explorar não usa essa preferência.
- Tirar um copo de água exige toque longo, que não é óbvio. Vale um botão de menos.
- O dia selecionado na Atividade não avança sozinho à meia-noite.
