# Tetris (Java + libGDX)

Implementação de Tetris single-player em **Java 17** e **libGDX 1.12**, seguindo o *Tetris Guideline*: rotação **SRS** com wall kicks, randomizador **7-bag**, **hold**, **ghost piece**, **lock delay**, **T-spin**, combo e back-to-back.

> **Status do projeto:** fase de especificação e planejamento. Consulte [ESPECIFICACAO.md](ESPECIFICACAO.md) para os detalhes técnicos e [PLANEJAMENTO.md](PLANEJAMENTO.md) para o desenvolvimento dividido em etapas testáveis.

## Funcionalidades planejadas

- Tabuleiro 10x20 (com 4 linhas ocultas de spawn) e fila de 5 próximas peças
- 7 tetrominós (I, O, T, S, Z, J, L) com 4 estados de rotação SRS
- Queda por gravidade progressiva, soft drop, hard drop e lock delay (500 ms / 15 resets)
- Hold (1 peça por turno), ghost piece e animação de limpeza de linhas
- Pontuação por linhas, T-spin, combo, back-to-back e perfect clear; nível a cada 10 linhas
- Menu, pausa (inclusive ao perder foco), fim de jogo e reinício
- Recorde, volumes e teclas configuráveis salvos localmente
- Controles de teclado (desktop) e toque/gestos (Android)
- Efeitos sonoros, música opcional e partículas

## Requisitos

- **JDK 17+**
- **Gradle** (wrapper incluído após o setup do libGDX; `./gradlew` no Linux/macOS, `gradlew.bat` no Windows)
- Para Android: **Android SDK** (API 24+, target 34)

## Estrutura do projeto

```
tetris/
├── ESPECIFICACAO.md      # especificação técnica completa
├── PLANEJAMENTO.md       # etapas de desenvolvimento e critérios de aceite
├── LEIAME.md             # este arquivo
├── core/                 # lógica e apresentação (plataforma-independente)
│   ├── rules/            # regras puras Java (sem libGDX, testáveis headless)
│   ├── game/             # controlador, estados e mapeamento de entrada
│   └── view/             # screens, renderização, input, áudio e persistência
├── desktop/              # launcher LWJGL3
└── android/              # launcher Android
```

## Como executar (após a implementação)

```bash
# Rodar no desktop
./gradlew run

# Rodar testes unitários das regras
./gradlew :core:test

# Gerar distribuição desktop (build/libs)
./gradlew :desktop:dist

# Gerar APK de debug para Android
./gradlew :android:assembleDebug
```

No Windows, substitua `./gradlew` por `gradlew.bat`.

## Controles (padrão)

| Ação | Teclado | Android |
|------|---------|---------|
| Mover | `←` / `→` | swipe horizontal ou botões |
| Rotacionar horário | `↑` / `X` | tap ou botão `↻` |
| Rotacionar anti-horário | `Z` | botão `↺` |
| Soft drop | `↓` | swipe para baixo |
| Hard drop | `Espaço` | swipe rápido para baixo |
| Hold | `C` / `Shift` | botão `HOLD` |
| Pausa | `Esc` / `P` | botão `II` |
| Reiniciar | `R` (no fim de jogo) | botão `Reiniciar` |

Teclas e tempos de repetição (DAS/ARR) podem ser alterados em *Configurações*.

## Testes

Os testes JUnit 5 ficam em `core/src/test/java` e cobrem 7-bag, tabelas de wall kick SRS, colisão e limpeza de linhas do tabuleiro, pontuação e fluxo do controlador. O pacote `rules` não depende de libGDX, permitindo executá-los sem GPU ou dispositivo.

## Licença

A definir.
