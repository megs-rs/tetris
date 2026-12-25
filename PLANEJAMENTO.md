# Planejamento de Desenvolvimento por Etapas

Cada etapa termina em um **ponto verificável**: ou com testes automatizados passando, ou com algo executável para testar na tela. Não avance para a próxima etapa enquanto os critérios de aceite da atual não forem satisfeitos.

**Progresso atual:** etapas **0–6 concluídas** (47 testes JUnit passando); etapas **7–9 pendentes**.

**Rotina de verificação de toda etapa:**
```bash
./gradlew :core:test     # regras puras Java (headless)
./gradlew run            # executar no desktop
```
Checkpoints em `main`: `385c665` (Etapa 0) até `4b93db1` (correção de entrada).

| Etapa | Status | Nome | O que dá para testar ao final |
|-------|--------|------|-------------------------------|
| 0 | ✅ | Setup do projeto | Janela libGDX abre com `./gradlew run`; JUnit roda |
| 1 | ✅ | Modelo e tabuleiro | Testes de colisão, spawn e armazenamento de blocos |
| 2 | ✅ | Primeira tela jogável | Peça cai, encaixa e linhas completas somem na tela |
| 3 | ✅ | Rotação SRS | Girar com wall kicks em paredes, chão e pilhas |
| 4 | ✅ | 7-bag, Preview e Hold | Fila de próximas e troca de peça funcionando |
| 5 | ✅ | Controles e ciclo de jogo | DAS/ARR, soft/hard drop, lock delay, ghost, pausa, game over |
| 6 | ✅ | Pontuação e níveis | HUD com pontos, linhas, nível, T-spin e combo |
| 7 | ⬜ | Telas e persistência | Menu, Pausa, Game Over, Configurações, recorde salvo |
| 8 | ⬜ | Polimento visual/áudio | Animações, partículas, som, 60 FPS estáveis |
| 9 | ⬜ | Android | APK instalável, controles touch e gestos |

---

## Etapa 0 — Setup do projeto e "Hello Tetris"

**Objetivo:** projeto Gradle com libGDX funcionando no desktop e infraestrutura de testes JUnit.

**Entregas:**
- `build.gradle`, `settings.gradle`, `gradle.properties`, wrapper `./gradlew`
- `core/src/main/java/com/example/tetris/TetrisGame.java` (`extends Game`)
- `desktop/src/main/java/com/example/tetris/DesktopLauncher.java` (LWJGL3, 1280x720)
- Tela provisória (`MenuScreen.java`) com `SpriteBatch` desenhando fundo escuro e texto "Tetris"
- Dependência `junit-jupiter:5.10` no `core`

**Checklist:**
- [x] Configurar `sourceCompatibility = 17` e versão `gdx:1.12.1`
- [x] `TetrisGame.create()` instancia a tela inicial; `resize()` atualiza o viewport
- [x] `dispose()` libera `SpriteBatch`/`BitmapFont`
- [x] Adicionar um teste JUnit trivial para validar o runner

**Como testar:** `./gradlew run` abre a janela sem erros no console; `./gradlew :core:test` passa.

**Critérios de aceite:** janela abre, fecha limpamente, texto aparece, testes executam.

---

## Etapa 1 — Modelo de dados e tabuleiro (sem libGDX)

**Objetivo:** implementar as regras base em Java puro, isoladas da API gráfica.

**Entregas (em `core/.../rules/`):**
- `Cell.java` (enum ou constantes de cor), `PieceType.java` (I, O, T, S, Z, J, L), `Rotation.java` (0, R, 2, L)
- `Tetromino.java` (tipo, rotação, posição `x,y`)
- `ShapeCatalog.java` (matrizes 4x4 por peça/rotação — pode começar só com a rotação 0)
- `Board.java` (`24x10`, `collides(Tetromino)`, `place(Tetromino)`, `clearFullLines()`, `isRowEmpty`, `highestOccupiedRow`)

**Checklist:**
- [x] Nenhum `import com.badlogic.gdx.*` em `rules/`
- [x] `Random` injetável onde houver aleatoriedade
- [x] Testes em `core/src/test/java`: colisão nas 4 bordas, sobreposição com blocos, spawn centralizado, limpeza de 1 a 4 linhas e deslocamento das linhas superiores

**Como testar:** `./gradlew :core:test` — todos os testes de `Board` e `ShapeCatalog` passam.

**Critérios de aceite:** 100% dos casos de colisão e limpeza de linhas cobertos; sem dependência gráfica.

---

## Etapa 2 — Primeira tela jogável (queda + encaixe + linhas)

**Objetivo:** conectar as regras à renderização e ter algo visivelmente jogável.

**Entregas:**
- `GameScreen.java` (renderiza tabuleiro com `ShapeRenderer` ou texturas provisórias coloridas)
- `GameSession.java` (peça ativa, tabuleiro, spawn da próxima peça — randomização simples por enquanto, substituída na Etapa 4)
- Gravidade fixa (ex.: 1 queda/segundo), movimento horizontal esquerda/direita, encaixe ao tocar no chão e limpeza de linhas
- Entrada direta em `GameScreen` (←, →, ↓)

**Checklist:**
- [x] `OrthographicCamera` + `FitViewport` configurados
- [x] Tabuleiro 10x20 desenhado com grade e blocos coloridos por peça
- [x] Ao encaixar, nova peça nasce no topo; ao completar linha, ela desaparece
- [x] Tecla `Esc` ou fechar janela encerra sem erro

**Como testar:** `./gradlew run`, jogar: mover peças, deixar cair, completar uma linha horizontal, observar a remoção.

**Critérios de aceite:** partida "infinita" estável; sem vazamento de memória ao deixar rodar por alguns minutos; sem exceções ao encostar nas bordas.

---

## Etapa 3 — Rotação SRS e wall kicks

**Objetivo:** implementar rotação padrão do Tetris Guideline com testes exaustivos.

**Entregas:**
- `ShapeCatalog.java` completo (4 rotações para as 7 peças)
- `SrsKickTable.java` (tabelas JLSTZ e I, todas as 8 transições, com conversão documentada de `+y` para cima ↔ índice de linha)
- `GameSession.tryRotateClockwise()` / `tryRotateCounterClockwise()` aplicando a primeira kick válida

**Checklist:**
- [x] Rotação horária (↑/X) e anti-horária (Z)
- [x] Testes unitários: 4 rotações de cada peça volta ao estado inicial após 4 giros; wall kick na parede esquerda/direita/chão; rotação bloqueada quando cercada por blocos
- [x] Atenção ao sinal de `y` entre a tabela SRS e a matriz do tabuleiro

**Como testar:** `./gradlew :core:test` para kicks; `./gradlew run` e girar peça colada na parede, no chão e dentro de um poço de 1 célula (teste clássico do T-spin).

**Critérios de aceite:** peça nunca sai do tabuleiro nem sobrepõe blocos ao rotacionar; kicks funcionam nos 4 estados.

---

## Etapa 4 — 7-bag, preview e Hold

**Objetivo:** tornar a sequência de peças justa e adicionar as mecânicas de antecipação e reserva.

**Entregas:**
- `BagRandomizer.java` com `Random` injetável
- `GameSession` com fila de 5 próximas peças e slot de `hold`
- Renderização da caixa `NEXT` (5 peças) e `HOLD` no HUD em `GameScreen`
- Teclas `C`/`Shift` para hold

**Checklist:**
- [x] Testes: cada ciclo de 7 chamadas contém exatamente uma de cada peça; seed fixa gera sequência reproduzível
- [x] Hold permitido apenas 1x por peça, liberado após o próximo encaixe
- [x] Peça recolocada do hold volta na rotação inicial e no spawn
- [x] Tentar dar hold com o slot já usado não consome a peça

**Como testar:** `./gradlew :core:test`; no jogo, conferir a fila de 5 peças contra a ordem em que aparecem e testar hold repetido (deve ser ignorado).

**Critérios de aceite:** nenhuma peça repetida antes de 7 peças; hold obedece à regra de uso único.

---

## Etapa 5 — Ciclo de jogo completo

**Objetivo:** fechar a mecânica central com controles responsivos e condições de fim de jogo.

**Entregas:**
- `GameController.java` com timestep fixo (acumulador `1/60s`), DAS (150 ms) / ARR (40 ms), soft drop, hard drop, lock delay (500 ms / 15 resets)
- Ghost piece translúcido em `GameScreen` (desligado por padrão, `G` alterna)
- Detecção de **block out** e **lock out** → `GameEvent.GAME_OVER`
- Pausa (`Esc`/`P`) e pausa automática ao perder foco (`pause()` no `TetrisGame`)
- `EventBus.java` + `GameEvent.java` (eventos para áudio/efeitos nas etapas seguintes)

**Checklist:**
- [x] Testes unitários: acumulador de gravidade, contagem de resets de lock delay, hard drop calcula distância correta, game over ao spawn bloqueado
- [x] Movimentação repetida com DAS/ARR consistente em 60 FPS e em FPS baixos
- [x] Ghost piece coincide exatamente com a posição do hard drop

**Como testar:** `./gradlew :core:test`; no jogo: segurar ←/→ (deve repetir suavemente), segurar ↓, apertar Espaço, empilhar até o topo (game over), pausar e retomar.

**Critérios de aceite:** controles sem atraso perceptível, lock delay respeitado, game over disparado corretamente, pausa congela tudo.

---

## Etapa 6 — Pontuação, níveis e HUD

**Objetivo:** completar o sistema de pontuação Guideline e exibição de dados.

**Entregas:**
- `Scoring.java`: linhas (100/300/500/800 × nível), soft/hard drop, T-spin (3-corner rule + última ação de rotação), combo, back-to-back, perfect clear, nível = 1 + linhas/10
- Tabela de gravidade por nível no `GameController`
- HUD em `GameScreen`: pontuação, linhas e nível (feedback flutuante fica para a Etapa 8)

**Checklist:**
- [x] Testes unitários para cada linha da tabela de pontuação, incluindo combos e back-to-back
- [x] Teste de detecção de T-spin (com e sem última rotação, 2 vs 3 cantos)
- [x] Gravidade aumenta visivelmente a partir do nível 2 (10 linhas)

**Como testar:** `./gradlew :core:test`; no jogo, completar 10 linhas e conferir nível 2 e pontuação esperada na tela.

**Critérios de aceite:** valores conferidos com a tabela da `ESPECIFICACAO.md`; HUD atualiza em tempo real.

---

## Etapa 7 — Telas, fluxo e persistência

**Objetivo:** transformar o protótipo em aplicativo completo com navegação e dados salvos.

**Entregas:**
- `MenuScreen.java`, `PauseScreen.java`, `GameOverScreen.java`, `SettingsScreen.java` (scene2d.ui + `Skin`)
- `SettingsStore.java` (`com.badlogic.gdx.Preferences`)
- Fluxo completo: Menu → Jogar → Pausa → Retomar/Reiniciar/Menu; Game Over → Reiniciar/Menu; Configurações
- Persistência: `high_score`, `high_level`, volumes, DAS/ARR, teclas, ghost/grid

**Checklist:**
- [ ] Recorde atualizado ao fim da partida e badge "NEW RECORD" quando superado
- [ ] Todas as telas redimensionam corretamente com `FitViewport`
- [ ] Reiniciar limpa completamente `GameSession`/`Board` (sem peças ou pontos residual)
- [ ] Configurações aplicam-se imediatamente e sobrevivem ao fechar/reabrir o app

**Como testar:** `./gradlew run`, percorrer todos os fluxos de telas, fechar e reabrir o jogo conferindo recorde e configurações.

**Critérios de aceite:** nenhum caminho de navegação trava ou deixa estado inconsistente; dados persistem entre execuções.

---

## Etapa 8 — Polimento: áudio, animações e desempenho

**Objetivo:** feedback sensorial e estabilidade de 60 FPS.

**Entregas:**
- `TextureAtlas` (blocos com bevel/sombra), `Theme.java` com paleta Guideline
- `AudioManager.java` (`Sound` para eventos + `Music` opcional, volumes do `SettingsStore`)
- `ParticleSystem.java` com `Pool` para limpeza de linhas; animação de flash/encolhimento de linhas e queda das linhas superiores; screen shake em Tetris/hard drop
- `AssetManager` + tela de carregamento

**Checklist:**
- [ ] Zero `new` dentro do loop de renderização (pool de partículas, batches reutilizados)
- [ ] `dispose()` de todos os assets ao sair
- [ ] Efeitos não atrapalham a leitura do tabuleiro; opção de desativar na tela de configurações

**Como testar:** `./gradlew run` jogando várias partidas; observar FPS (depurador/logger), ouvir os eventos de som e conferir memória estável.

**Critérios de aceite:** 60 FPS constantes, sem picos de GC, áudio sem distorção ou sobreposição excessiva.

---

## Etapa 9 — Android e entrega final

**Objetivo:** portar a experiência para dispositivos móveis e gerar artefatos distribuíveis.

**Entregas:**
- `AndroidLauncher.java` (configuração de orientação, `AndroidApplicationConfiguration`)
- `TouchInput.java`: botões virtuais (◄ ► ↻ ↺ ▼ ⤓ HOLD II) e `GestureDetector` (swipe/tap)
- Layout do HUD adaptado a telas 9:16 e 16:9, botões >= 48dp
- `./gradlew :desktop:dist` e `./gradlew :android:assembleDebug`

**Checklist:**
- [ ] Testar em emulador e/ou dispositivo físico com sistemas de 32/64 bits
- [ ] Pausa automática ao alternar app/minimizar
- [ ] Controles touch sem conflito com gestos do sistema
- [ ] Atualizar `README.md` com instruções reais de build e status final

**Como testar:** instalar APK, jogar partida completa, rotacionar o dispositivo, fechar e reabrir conferindo recorde.

**Critérios de aceite:** APK instala e roda sem crashes; partida jogável por toque; desktop e Android usam as mesmas regras (`rules` intacto).

---

## Etapa opcional 10 — Balanceamento e extras

Depois das 9 etapas, melhorias isoladas que não afetam o núcleo:
- Modo *Marathon* (meta de 150 linhas) e/ou *Sprint* 40 linhas com cronômetro
- Replay/seed determinística para depuração e compartilhamento
- Temas de cores alternativos e modo daltonismo
- Localização adicional de strings
