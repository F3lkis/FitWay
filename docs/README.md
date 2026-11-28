# Documentação do FitWay

- [Guia do código](guia-do-codigo.md): arquitetura, as 6 partes do código e perguntas para a apresentação.
- [Publicar na Play Store](publicar-na-play-store.md): o que falta no app, assinatura, Play Console e lançamento.
- [Plano de commits do grupo](plano-de-commits.md): ordem e comandos para cada integrante commitar a sua parte.

- [Rotinas de treino prontas](rotinas-de-treino.md): as 24 rotinas do catálogo com exercícios, rodadas, duração, calorias e o plano inicial. Gerado pelo `WorkoutCatalogTest`.
- Revisões de funcionalidade:
  1. [Treinos, player e desafios](revisoes/01-treinos-player-desafios.md)
  2. [Agenda, Atividade e sincronia entre telas](revisoes/02-agenda-atividade-sincronia.md)
  3. [Perfil, login com Google e lembretes](revisoes/03-perfil-login-lembretes.md)
  4. [Navegação, layout e acessibilidade](revisoes/04-navegacao-layout-acessibilidade.md)
- Views (previews renderizadas):
  - [Componentes](views/01-componentes.jpg)
  - [Itens de cada tela](views/02-itens-das-telas.jpg)
  - [Telas e estados](views/03-telas-e-estados.jpg)
  - [Rotinas e desafios do catálogo](views/04-rotinas-e-desafios.jpg)

## Regerar

```
.\gradlew.bat testDebugUnitTest --tests "*PreviewRenderTest"     # PNG de cada preview em app/build/outputs/previews/
.\gradlew.bat testDebugUnitTest --tests "*ScreenRenderTest"      # telas com dados reais em app/build/outputs/screens/
.\gradlew.bat testDebugUnitTest --tests "*WorkoutCatalogTest"    # app/build/outputs/catalog/rotinas-de-treino.md
```
