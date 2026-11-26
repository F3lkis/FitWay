# Revisão 4 — Navegação, layout e acessibilidade

Data: 26/11/2026. Escopo: navegação entre telas, layout em fonte ampliada, contraste, rótulos de acessibilidade e as previews do Android Studio.

## Como foi feita

- Render de seis telas com fonte em 1,5× (`ScreenRenderTest`, arquivos `large-*.png`).
- Render das 55 previews pelo `PreviewRenderTest`, para garantir que todas abrem sem erro.
- Inspeção da árvore de semântica das telas nos testes de interface.

## Resultado

| ID | Severidade | Achado | Situação |
|---|---|---|---|
| R4.1 | Média | Com fonte grande, os chips do calendário cortavam o número do dia | Corrigido |
| R4.2 | Baixa | Abas da Agenda quebravam a palavra ("Desa/fios") | Corrigido |
| R4.3 | Baixa | Link "Agenda" da Home com contraste baixo | Corrigido |
| R4.4 | Média | Cards de tamanho fixo cortam conteúdo com fonte grande | Pendente de design |

## Detalhes

**R4.1 Calendário.** Os chips tinham altura fixa de 44 dp. Com fonte grande, a segunda linha (o número do dia) sumia. Agora a altura é mínima, e o chip cresce quando precisa. Em fonte normal o visual é idêntico ao Figma.

**R4.2 Abas da Agenda.** As três abas não cabiam lado a lado em fonte grande e a última quebrava no meio da palavra. Agora a linha rola na horizontal e os rótulos não quebram.

**R4.3 Contraste.** O link "Agenda" usava texto com 50% de opacidade, abaixo do contraste recomendado para texto pequeno. Agora usa a cor cheia.

**R4.4 Fonte grande.** Com fonte em 1,5×, os tiles de "Melhor para Você" cortam a tag de nível, os cards de desafio cortam o título, e no card "Ajuste seu treino" a barra de progresso sobrepõe o texto. Esses tamanhos vêm fixos do Figma e são usados em listas horizontais. Recomendação: pedir ao design versões desses cards para fonte grande.

## Verificado sem problemas

- O voltar funciona em todas as telas e as abas restauram o estado.
- Os ícones da barra do sistema acompanham telas claras e escuras.
- Ícones têm descrição para leitor de tela, e os dias do calendário anunciam o status.
- As 55 previews abrem sem erro.

## Pendências recomendadas

- Textos em inglês vindos do design: "Good Morning!" e "Water".
- Links de texto (Agenda, Remover, Sair da conta) têm visual pequeno. O Compose amplia a área de toque, mas o alvo visual continua abaixo de 48 dp.
