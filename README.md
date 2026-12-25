# Tetris (Java + libGDX)

Implementação de Tetris single-player em **Java 17** e **libGDX 1.12**, seguindo o *Tetris Guideline*: rotação **SRS** com wall kicks, randomizador **7-bag**, **hold**, **ghost piece** (opcional), **lock delay**, **T-spin**, combo, back-to-back e perfect clear.

> **Status:** etapas **0 a 6** concluídas e publicadas em `main`; etapas 7–9 pendentes. Consulte [PLANEJAMENTO.md](PLANEJAMENTO.md) para o que falta e [ESPECIFICACAO.md](ESPECIFICACAO.md) para a especificação técnica.

## O que já funciona

- Tabuleiro 10x20 (4 linhas ocultas de spawn), viewport vertical 560x720 (janela desktop 600x800)
- 7 tetrominós com 4 rotações SRS e wall kicks (JLSTZ, I, O e 180°)
- Randomizador 7-bag, fila de 5 próximas peças e slot HOLD (1 troca por peça)
- Gravidade progressiva por nível, soft drop (10x), hard drop e lock delay (500 ms / 15 resets)
- DAS (150 ms) / ARR (40 ms) com movimento imediato ao pressionar
- Ghost piece translúcido com contorno, desligado por padrão (`G` alterna)
- Pontuação Guideline: linhas, drop, T-spin (3 cantos), combo, back-to-back e perfect clear; nível a cada 10 linhas
- Pausa (`P`/`Esc`, também ao perder foco) com retomar/reiniciar/sair, game over e reinício
- 47 testes JUnit 5 headless cobrindo `rules` e `game`

## Ainda pendente

- Telas dedicadas de Menu/Pausa/Game Over/Configurações e persistência de recorde, teclas, DAS/ARR e ghost (Etapa 7)
- Áudio, `TextureAtlas`, animação de limpeza de linhas, partículas e screen shake (Etapa 8)
- Módulo Android com controles touch/gestos e APK (Etapa 9)

## Requisitos

- **JDK 17+** (o projeto compila com JDK 17; no ambiente de desenvolvimento usou-se JDK 21)
- Wrapper Gradle incluído (`./gradlew` no Linux/macOS, `gradlew.bat` no Windows)
- Futuro: **Android SDK** (API 24+, target 34)

## Estrutura do projeto

```
tetris/
├── ESPECIFICACAO.md      # especificação técnica completa
├── PLANEJAMENTO.md       # etapas de desenvolvimento e progresso
├── README.md             # este arquivo
├── build.gradle          # módulos core e desktop, dependências
├── core/                 # lógica e apresentação (plataforma-independente)
│   ├── rules/            # regras puras Java (sem libGDX, testáveis headless)
│   ├── game/             # GameController, estados, eventos
│   └── view/             # screens e renderização (ShapeRenderer + SpriteBatch)
├── desktop/              # launcher LWJGL3
└── assets/               # recursos (reservado para Etapa 8)
```

## Como executar

```bash
./gradlew run            # desktop (janela 600x800)
./gradlew :core:test     # testes unitários (47 testes)
./gradlew :desktop:dist  # distribuição desktop em desktop/build/libs
```

No Windows, substitua `./gradlew` por `gradlew.bat`.

## Controles atuais

| Ação | Teclado |
|------|---------|
| Mover (toque imediato + repetição DAS/ARR) | `←` / `→` |
| Rotacionar horário | `↑` / `X` |
| Rotacionar anti-horário | `Z` |
| Soft drop | `↓` |
| Hard drop | `Espaço` |
| Hold | `C` / `Shift` |
| Ligar/desligar peça fantasma | `G` (padrão: desligada) |
| Pausar / retomar | `P` / `Esc` |
| Reiniciar (pausa ou game over) | `R` |
| Sair para o menu principal | `M` |

## Testes

Os testes JUnit 5 ficam em `core/src/test/java` (`rules` e `game`) e cobrem colisão/linhas, 7-bag, SRS e wall kicks, hold/preview, pontuação/T-spin, DAS/ARR, gravidade, lock delay, ghost e pausa. O pacote `rules` não depende de libGDX, permitindo executá-los sem GPU.

## Licença

A definir.
