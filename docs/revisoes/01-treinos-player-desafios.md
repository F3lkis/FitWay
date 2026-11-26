# Revisão 1 — Treinos, player e desafios

Data: 26/11/2026. Escopo: catálogo de rotinas, detalhe por tipo de treino, player passo a passo, cronômetro dos desafios e gravação das execuções.

## Como foi feita

- Leitura de `WorkoutCatalog`, `WorkoutDetailViewModel`, `PlayerViewModel` e `ChallengeRoute`.
- Testes novos para cada defeito encontrado, escritos para reproduzir o problema antes da correção.
- Render de todas as rotinas pelo `PreviewRenderTest` (folha `docs/views/04-rotinas-e-desafios.jpg`).
- Tabela de duração anunciada contra tempo real de exercício gerada pelo `WorkoutCatalogTest`.

## Resultado

| ID | Severidade | Achado | Situação |
|---|---|---|---|
| R1.1 | Alta | Cronômetro do desafio gravava os mesmos segundos duas vezes quando a tela era recriada | Corrigido |
| R1.2 | Média | Duração anunciada das rotinas não batia com o conteúdo do player | Corrigido |
| R1.3 | Média | Player ficava carregando para sempre em treino sem exercícios | Corrigido |
| R1.4 | Baixa | Desafio usava o relógio do sistema em vez do relógio do app ao gravar | Corrigido |
| R1.5 | Baixa | Campo de progresso calculado e nunca exibido no detalhe | Removido |

## Detalhes

**R1.1 Cronômetro contava duas vezes.** O contador de segundos do trecho era salvo no estado da tela. Ao girar o aparelho, trocar o tema ou o idioma, o Android salva o estado e depois descarta a tela. O descarte gravava os segundos, e a tela restaurada gravava os mesmos segundos de novo. Calorias e tempo do dia ficavam duplicados.
Evidência: `ChallengeTimerTest` reproduz a ordem real do Android e registrava 8 s em vez de 5 s.
Correção: o contador do trecho não é mais salvo; o tempo restante e o estado continuam sendo restaurados.

**R1.2 Duração anunciada.** Exemplos antes da correção:

| Rotina | Anunciada | Conteúdo real |
|---|---|---|
| Bíceps | 30 min | 8 min |
| Treino na Academia | 40 min | 18 min |
| Ombros | 10 min | 3 min |
| Melhor Treino em Casa | 25 min | 14 min |

Correção: rodadas, descansos e exercícios recalibrados para as durações que vêm do Figma. Rotinas cuja duração não estava no Figma (Flexões, Agachamento, Prancha iniciante) passaram a anunciar o tempo real. Diferença máxima agora: 2 min. A tabela completa está em `docs/rotinas-de-treino.md`.

**R1.3 Treino sem exercícios.** O player esperava exercícios e, sem eles, ficava em carregamento com a tela vazia. Agora mostra "Este treino ainda não tem exercícios cadastrados." com o botão de voltar. Teste: `PlayerViewModelTest`.

**R1.4 Relógio.** A gravação do desafio usava `System.currentTimeMillis()`. Passou a usar o relógio injetado do app, o mesmo dos testes.

## Verificado sem problemas

- O player retoma de onde parou no mesmo dia e grava a execução parcial ao sair.
- O play de um exercício abre o player naquele exercício da rodada atual.
- O contador "1/8" do detalhe avança até "8/8".
- Catálogo íntegro: chaves únicas, fotos existentes, todo exercício com tempo ou repetições.

## Pendências recomendadas

- Com o app em segundo plano, o player continua contando. Decidir se deve pausar sozinho.
- Nos desafios só o cronômetro conta para o progresso; os exercícios da tela são sugestões.
- O tempo estimado considera 3 s por repetição; o tempo real varia por pessoa.
