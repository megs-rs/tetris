# Especificação Técnica — Tetris (Java + libGDX)

## 1. Visão Geral

Jogo de Tetris single-player, implementado em **Java 17+** com **libGDX 1.12+**, seguindo as regras do *Tetris Guideline* (SRS, 7-bag, lock delay, hold, ghost piece, T-spin). Arquitetura separada em **regras puras em Java** (testáveis sem GPU) e **camada de apresentação libGDX** (renderização, entrada, áudio, persistência).

**Plataformas-alvo:** Desktop (LWJGL3) e Android. **Resolução lógica:** 720x1280 (retrato) / 1280x720 (paisagem), com `FitViewport` mantendo proporção e letterbox.

## 2. Requisitos Funcionais

| ID | Requisito | Descrição |
|----|-----------|-----------|
| RF-01 | Tabuleiro | Matriz 10 colunas x 20 linhas visíveis + 4 linhas ocultas de spawn (24x10 internas). |
| RF-02 | Tetrominós | 7 peças: I, O, T, S, Z, J, L, cada uma com 4 estados de rotação (0, R, 2, L). |
| RF-03 | Geração | Randomizador *7-bag*: todas as 7 peças em ordem embaralhada antes de repetir o ciclo. |
| RF-04 | Fila de próximas | Exibir as próximas 5 peças (Preview). |
| RF-05 | Movimento | Esquerda/direita, rotação horária/anti-horária, soft drop, hard drop. |
| RF-06 | Rotação SRS | *Super Rotation System* com tabelas de *wall kicks* para JLSTZ e I. |
| RF-07 | Gravidade | Queda automática cuja velocidade aumenta com o nível (tabela por nível, ~1.0s a ~0.017s por célula). |
| RF-08 | Lock delay | 500 ms após tocar no chão/peça; máximo de 15 resets de movimentação/rotação antes de travar. |
| RF-09 | Hold | Armazenar 1 peça, trocável uma vez por peça em jogo; peça em hold retorna na orientação inicial. |
| RF-10 | Ghost piece | Projeção semitransparente da posição final do hard drop. |
| RF-11 | Limpeza de linhas | Detectar linhas completas, removê-las e deslocar linhas superiores para baixo, com animação. |
| RF-12 | Pontuação | Guideline: 100/300/500/800 x nível por 1/2/3/4 linhas; soft drop +1/célula; hard drop +2/célula; T-spin e back-to-back; combo. |
| RF-13 | Níveis | +1 nível a cada 10 linhas; velocidade e pontuação escalonadas. |
| RF-14 | Fim de jogo | Game over quando uma nova peça colide no spawn (block out) ou ao travar acima do topo (lock out). |
| RF-15 | Estados | Menu Principal, Jogando, Pausado, Fim de Jogo, Configurações. |
| RF-16 | Pausa | Pausar/retomar, bloqueando gravidade e entrada de jogo; pausa automática ao perder foco. |
| RF-17 | Recorde | Persistir maior pontuação e maior nível localmente; exibir "NEW RECORD" ao superar. |
| RF-18 | Áudio | Efeitos para movimento, rotação, encaixe, limpeza de linha, T-spin, hard drop, game over + música opcional. |
| RF-19 | Controles | Teclado (configurável) e toque (botões virtuais + gestos) no Android. |
| RF-20 | Reinício | Reiniciar partida a partir do Game Over ou Pausa sem recriar a aplicação. |

## 3. Requisitos Não Funcionais

- **Desempenho:** 60 FPS constantes em desktop e dispositivos Android mid-range; zero alocação de objetos no loop de renderização (`SpriteBatch` reutilizado, pools para partículas).
- **Determinismo:** lógica de regras independente de `Math.random()` não controlado (usar `Random` injetável com seed para testes).
- **Testabilidade:** pacote `rules` sem qualquer import de `com.badlogic.gdx.*`, executável em JVM headless via JUnit 5.
- **Portabilidade:** apenas APIs comuns libGDX; nenhuma API específica de desktop/Android no `core`.
- **Acessibilidade:** botões >= 48dp, contraste mínimo 4.5:1, controles remapeados salvos em `Preferences`.
- **Persistência:** `com.badlogic.gdx.Preferences` (JSON interno), sem acesso a banco de dados ou rede.

## 4. Arquitetura

Separação em três camadas dentro do módulo `core`:

```
[rules]  Modelo puro Java: tabuleiro, peças, SRS, colisão, pontuação, estados
   ↑
[game]   Orquestração: GameController, máquina de estados, timer, input mapping, eventos
   ↑
[view]   libGDX: screens, renderização, animações, áudio, UI, persistência
```

**Fluxo:** `InputAdapter` → `GameController` (comandos) → `GameState`/`Board` (mutação + emissão de `GameEvent`) → `GameScreen` (consulta estado e eventos para renderizar e tocar áudio). O modelo nunca conhece `SpriteBatch`, `Screen` ou `Camera`.

### 4.1 Estrutura de Módulos (Gradle)

```
tetris/
├── build.gradle            # configuração raiz (libGDX plugin, versões)
├── settings.gradle         # include ':core', ':desktop', ':android'
├── core/
│   └── src/main/java/com/example/tetris/
│       ├── TetrisGame.java          # Game: inicializa assets, telas, preferências
│       ├── rules/
│       │   ├── Board.java           # matriz 24x10, colisão, linhas, lock
│       │   ├── Cell.java            # enum Vazio + 7 cores (ou null)
│       │   ├── PieceType.java       # I,O,T,S,Z,J,L
│       │   ├── Rotation.java        # 0,R,2,L
│       │   ├── Tetromino.java       # forma + estado de rotação + posição
│       │   ├── ShapeCatalog.java    # matrizes 4x4 por peça/rotação (SRS)
│       │   ├── SrsKickTable.java    # offsets de wall kick JLSTZ e I
│       │   ├── BagRandomizer.java   # 7-bag com Random injetável
│       │   ├── Scoring.java         # cálculo de pontos, nível, T-spin, combo
│       │   ├── GameSession.java     # estado da partida (board, ativa, hold, fila)
│       │   └── GameEvent.java       # eventos: LOCK, LINE_CLEAR, T_SPIN, GAME_OVER...
│       ├── game/
│       │   ├── GameController.java  # comandos, DAS/ARR, gravidade, lock delay
│       │   ├── GameState.java       # enum MENU, PLAYING, PAUSED, GAME_OVER, SETTINGS
│       │   ├── InputConfig.java     # mapeamento de teclas + DAS/ARR
│       │   └── EventBus.java        # listener simples de GameEvent
│       └── view/
│           ├── screens/
│           │   ├── MenuScreen.java
│           │   ├── GameScreen.java
│           │   ├── PauseScreen.java
│           │   ├── GameOverScreen.java
│           │   └── SettingsScreen.java
│           ├── render/
│           │   ├── BoardRenderer.java    # grid, blocos, ghost, animação de linha
│           │   ├── HudRenderer.java      # pontos, nível, linhas, hold, preview
│           │   ├── ParticleSystem.java   # explosão ao limpar linhas (pool)
│           │   └── Theme.java            # paleta guideline + estilos
│           ├── input/
│           │   ├── KeyboardInput.java    # polling de teclas + DAS/ARR
│           │   └── TouchInput.java       # botões virtuais / gestos Android
│           ├── audio/AudioManager.java   # Sound + Music com volumes configuráveis
│           └── storage/SettingsStore.java# Preferences (recorde, volumes, teclas)
├── desktop/src/main/java/.../DesktopLauncher.java   # LWJGL3, 1280x720
└── android/.../AndroidLauncher.java                  # orientação retrato/paisagem
```

## 5. Modelo de Dados e Regras

### 5.1 Tabuleiro (`Board`)
- `Cell[][] cells` com dimensões `HEIGHT = 24`, `VISIBLE_HEIGHT = 20`, `WIDTH = 10`.
- Linhas `0..3` são a zona de spawn (oculta); linhas `4..23` são visíveis.
- `boolean collides(Tetromino piece)`: para cada bloco ocupado da matriz 4x4, verifica limites `x ∈ [0,9]`, `y < 24` e `cells[y][x] != null`.
- `int clearFullLines()`: remove linhas completas de baixo para cima, devolve a quantidade; emite linhas removidas para animação.
- `boolean isRowEmpty(int row)` e `int highestOccupiedRow()` para detecção de lock out / game over.

### 5.2 Formas e Rotação SRS
- Cada peça é representada por uma matriz 4x4 (I e O usam submatrizes dentro de 4x4), com posição `(x, y)` no tabuleiro e `Rotation`.
- Rotação horária: `R = (0,1,2,3)`, anti-horária: `L = (0,3,2,1)`, 180°: `(0,2)`.
- Para cada transição `(from → to)`, tenta os 5 pares `(dx, dy)` da tabela correspondente (JLSTZ ou I). O primeiro que não colide é aplicado; se nenhum servir, a rotação falha.
- Tabelas oficiais SRS:
  - **JLSTZ** `0→R`: `(0,0), (-1,0), (-1,+1), (0,-2), (-1,-2)` (com `+y` para cima; ajustar sinal conforme origem do tabuleiro).
  - **I** `0→R`: `(0,0), (-2,0), (+1,0), (-2,-1), (+1,+2)`.
  - Demais transições conforme tabela padrão do Tetris Guideline (incluir todas as 8 transições por grupo).
- **Spawn:** peças aparecem centralizadas (`x = 3`), com a parte de cima na linha 2 (zona oculta); `O` em `x = 4`.

### 5.3 7-Bag (`BagRandomizer`)
- Mantém uma lista de 7 `PieceType`; quando vazia, preenche com as 7 peças e embaralha (`Collections.shuffle(bag, random)`).
- Garante no máximo 12 peças sem uma dada peça e no mínimo 1 de cada a cada 7 peças.
- Fila de preview alimenta-se de `next()` antecipadamente (mínimo 5 + 1 ativa).

### 5.4 Loop de Jogo (`GameController`)
Executado a cada frame com `delta` fixo ou acumulador (`1/60s`):

1. Processar entrada: DAS (Delayed Auto Shift) = 150 ms, ARR (Auto Repeat Rate) = 40 ms para movimento horizontal; soft drop = 20x gravidade.
2. `gravityAccumulator += delta`; enquanto `>= gravityInterval(level)`: tentar mover peça para baixo; se falhar, iniciar/acumular lock delay.
3. `lockTimer += delta` quando a peça está apoiada; se `lockTimer >= 500ms` ou `lockResets >= 15`: travar peça no tabuleiro.
4. Ao mover/rotacionar com sucesso enquanto apoiada: `lockResets++` e, se `< 15`, `lockTimer = 0`.
5. Hard drop: mover até colidir, somar `2 * células`, travar imediatamente.
6. Ao travar: detectar T-spin (3-corner rule para peça T com última ação de rotação), `clearFullLines()`, calcular pontuação, atualizar nível, gerar nova peça, verificar game over.
7. Emitir `GameEvent` para áudio/efeitos.

### 5.5 Pontuação (`Scoring`)
| Ação | Pontos |
|------|--------|
| 1 / 2 / 3 / 4 linhas | 100 / 300 / 500 / 800 × nível |
| T-spin Mini / Single / Double / Triple | 100 / 800 / 1200 / 1600 × nível |
| Back-to-back (limpeza difícil consecutiva) | × 1.5 |
| Combo (limpezas consecutivas) | 50 × combo × nível |
| Soft drop | +1 por célula |
| Hard drop | +2 por célula |
| Perfect Clear | 800 / 1200 / 1800 / 2000 × nível |

- `nível = 1 + linhasTotais / 10` (iniciar em nível 1).
- Gravidade: `intervaloSegundos = pow(0.8 - (nivel - 1) * 0.007, nivel - 1)` (Guideline), limitado a 1/60s no nível 20.

## 6. Máquina de Estados

```
MENU ──(Jogar)──► PLAYING ──(Esc / perda de foco)──► PAUSED
  ▲                   │                                  │
  │                   ▼ (lock out / block out)           ▼
  └──(Menu)────── GAME_OVER ◄──(Sair)──────────────(Retomar/Reiniciar)
MENU ◄──► SETTINGS
```

- `PAUSED`: congela `GameController`; renderiza o tabuleiro com overlay escuro translúcido.
- `GAME_OVER`: exibe pontuação, linhas, nível, recorde e botões *Reiniciar* / *Menu*.

## 7. Interface e Renderização (libGDX)

- **Câmera:** `OrthographicCamera` + `FitViewport(720, 1280)`; `ScreenViewport` para UI ou layout por porcentagem para adaptar a telas variadas.
- **Assets:** `TextureAtlas` gerado com `TexturePacker` (blocos com borda/bevel, sombra, partículas), `BitmapFont` (FreeType ou distância de campo) e `Skin` (scene2d.ui) para botões.
- **Tabuleiro:** `BoardRenderer` desenha fundo gradeado (10x20), blocos 32x32 px lógicos, ghost com alpha 0.25, destaque de linhas completas por 150 ms antes de removê-las (encolhimento/flash), queda das linhas com easing.
- **Paleta Guideline:** I `#00D8D8`, O `#F0F000`, T `#A000F0`, S `#00F000`, Z `#F00000`, J `#0000F0`, L `#F0A000`; fundo `#101018`, texto `#FFFFFF`.
- **HUD:** pontuação (6 dígitos), nível, linhas, caixa *HOLD* (60x60) à esquerda e *NEXT* (5 peças) à direita; animação de pontuação flutuante em eventos de linha/T-spin.
- **Efeitos:** `ParticleSystem` com `Pool<Particle>` para explosão de blocos ao limpar linhas; screen shake breve em Tetris (4 linhas) e hard drop; sem efeitos que comprometam a leitura do tabuleiro.
- **Scene2D:** `Stage` + `Skin` para menu, pausa, configurações e botões de toque, com `GestureDetector` para swipe (esquerda/direita/down) e tap (rotação).

## 8. Entrada

| Ação | Padrão Desktop | Android |
|------|----------------|---------|
| Mover esquerda/direita | ← / → (DAS 150ms, ARR 40ms) | Swipe horizontal / botões ◄ ► |
| Rotacionar horário | ↑ / X / Z+Shift | Tap / botão ↻ |
| Rotacionar anti-horário | Z / Ctrl | Botão ↺ |
| Soft drop | ↓ | Swipe para baixo / botão ▼ |
| Hard drop | Espaço | swipe rápido para baixo / botão ⤓ |
| Hold | C / Shift | botão HOLD |
| Pausa | Esc / P | botão II |
| Reiniciar | R (em Game Over) | botão Reiniciar |

Teclas remapeáveis em `SettingsScreen`, persistidas em `Preferences`; lista de teclas consultada via `Input.Keys`.

## 9. Áudio (`AudioManager`)

- `Sound`: `move`, `rotate`, `lock`, `hard_drop`, `hold`, `line_clear`, `tetris`, `t_spin`, `game_over`.
- `Music`: trilha loop opcional, ativada por padrão com volume 0.3; volumes independentes (música / SFX) em `Preferences`.
- Carregar assets em `AssetManager` com tela de carregamento; liberação em `dispose()`.

## 10. Persistência (`SettingsStore`)

Chaves em `Preferences("tetris_prefs")`:
- `high_score` (int), `high_level` (int), `total_lines` (int)
- `music_volume`, `sfx_volume` (float 0..1)
- `das_ms`, `arr_ms` (int), `key_<action>` (int)
- `ghost_enabled` (boolean), `grid_enabled` (boolean)

## 11. Build e Dependências

- **Gradle** com `com.badlogicgames.gdx:gdx-tools`/plugin `gdx-setup`, Java 17 (`sourceCompatibility = 17`).
- Dependências: `gdx:1.12.1`, `gdx-backend-lwjgl3:1.12.1`, `gdx-platform:1.12.1:natives-desktop`, `gdx-android` (API 24+ / target 34), `junit-jupiter:5.10` (`testImplementation` no `core`).
- Tarefas: `./gradlew run` (desktop), `./gradlew :core:test`, `./gradlew :desktop:dist`, `./gradlew :android:assembleDebug`.

## 12. Plano de Testes

Testes unitários JUnit 5 em `core/src/test/java` (sem libGDX):
1. **BagRandomizer:** 7 peças distintas por ciclo, distribuição em 1000 amostras.
2. **SrsKickTable:** todas as transições de rotação, incluindo wall kicks contra parede esquerda/direita/chão e rotação T-spin.
3. **Board:** colisão em bordas e com blocos, limpeza de 1–4 linhas, deslocamento correto, lock out.
4. **Scoring:** valores de linhas, combos, back-to-back, T-spin, soft/hard drop, progressão de nível.
5. **GameController:** gravidade, lock delay e limite de 15 resets, hold uma vez por peça, hard drop, game over.
6. **Testes manuais:** 60 FPS, pausa ao perder foco, persistência após reiniciar app, layout em telas 16:9 e 9:16, áudio e controles touch.

## 13. Cronograma / Marcos

| Fase | Entrega |
|------|---------|
| 1 | Setup Gradle + módulos + `Board`, `ShapeCatalog`, `BagRandomizer` + testes |
| 2 | `SrsKickTable`, `GameSession`, `Scoring`, `GameController` + testes |
| 3 | `GameScreen`, `BoardRenderer`, `HudRenderer`, `MenuScreen`, `PauseScreen`, `GameOverScreen` |
| 4 | Input (teclado + touch), áudio, partículas, animações, `SettingsStore` |
| 5 | Empacotamento desktop/Android, testes manuais, ajustes de balanceamento |

## 14. Critérios de Aceite

- Partida completa iniciável, pausável, reiniciável e encerrável sem exceções.
- Rotação SRS com wall kicks validada em todos os 4 estados e 7 peças.
- 7-bag sem repetição de peça antes de completar o ciclo.
- Linhas completas removidas com pontuação e nível corretos; T-spin pontuado.
- Hold bloqueado até a próxima peça; ghost piece sempre coincide com o hard drop.
- Recorde preservado entre execuções; 60 FPS no desktop e Android.
- `./gradlew :core:test` passa 100%; sem imports de libGDX em `rules`.

## 15. Decisões de Design e Riscos

| Decisão | Justificativa |
|---------|---------------|
| Regras puras Java | Permite testes headless rápidos e isola a lógica da API gráfica. |
| Fixar timestep (acumulador) | Comportamento consistente de gravidade/lock delay em qualquer FPS. |
| `Pool` para partículas | Evita GC no loop de renderização em Android. |
| 7-bag + SRS + lock delay | Padrão competitivo do Tetris Guideline, jogabilidade previsível. |
| `Preferences` em vez de BD | Persistência simples de poucos scalares, sem dependências extras. |

**Riscos:** latência de entrada em Android (mitigar com polling direto e DAS/ARR configuráveis); fragmentação de telas (mitigar com `FitViewport` e layout relativo); divergência de sinal de `y` entre SRS (origem inferior) e matriz do tabuleiro (origem superior) — documentar conversão em `SrsKickTable` e cobrir com testes.
