# Board Game Engine — LPOO 2026.2 (Entrega Final)

Uma **Game Engine orientada a objetos em Java** capaz de interpretar arquivos de configuração JSON (utilizando **Google Gson** via **Maven**) e executar diferentes jogos de tabuleiro — de posicionamento, movimentação, captura, gravidade, flanqueamento e estratégia — no terminal, **sem necessidade de alterar uma única linha do código-fonte da Engine para adicionar novos jogos** compostos pelos comportamentos suportados.

---

## 📁 Estrutura do Projeto

```text
board-game-engine-lpoo-26.2/
├── pom.xml                                  # Configuração Maven (dependência Google Gson)
├── games/                                   # 11 jogos definidos exclusivamente via JSON
│   ├── breakthrough.json                    # Breakthrough (6x6, movimento frontal/diagonal, REACH_POSITION)
│   ├── connect_four.json                    # Connect Four (6x7, GRAVITY, alinhar 4)
│   ├── connect_four_3_jogadores.json        # Connect Four 3 Jogadores (7x8, GRAVITY, alinhar 4)
│   ├── damas.json                           # Damas (8x8, salto JUMP, promoção Pedra -> Dama)
│   ├── gomoku_3_jogadores.json              # Gomoku 5x5 para 3 jogadores (EMPTY_POSITION, alinhar 4)
│   ├── guerra_dos_cavalos.json              # Guerra dos Cavalos (6x6, KNIGHT, ELIMINATION)
│   ├── hexapawn.json                        # Hexapawn (3x3, PAWN, REACH_POSITION / ELIMINATION)
│   ├── jogo_da_velha.json                   # Jogo da Velha (3x3, EMPTY_POSITION, alinhar 3)
│   ├── mini_xadrez.json                     # Mini Xadrez Gardner (5x5, CAPTURE_TARGET)
│   ├── othello.json                         # Othello / Reversi (8x8, FLANK_CAPTURE, MOST_PIECES)
│   └── xadrez.json                          # Xadrez Clássico (8x8, 6 peças, promoção, CAPTURE_TARGET)
├── src/
│   ├── Main.java                            # Menu interativo e carregamento dinâmico de jogos
│   ├── config/
│   │   ├── GameConfig.java                  # Modelo de configuração mapeado pelo Gson
│   │   └── GameLoader.java                  # Carregador (Gson), validador e registros em Map
│   ├── engine/
│   │   ├── Game.java                        # Motor genérico de execução da partida
│   │   ├── GameState.java                   # Enum de estado (IN_PROGRESS, WIN, DRAW)
│   │   └── TurnManager.java                 # Controle circular de turnos (List<Player>)
│   ├── exceptions/
│   │   ├── GameException.java               # Exceção base abstrata (Herança)
│   │   ├── InvalidConfigurationException.java # Configuração JSON inválida ou regra inexistente
│   │   ├── InvalidMoveException.java        # Jogada viola regra do jogo
│   │   └── InvalidPositionException.java    # Coordenada fora dos limites do tabuleiro
│   ├── model/
│   │   ├── Board.java                       # Tabuleiro genérico encapsulado (Piece[][] board)
│   │   ├── Move.java                        # Intenção de jogada (posicionamento ou movimentação)
│   │   ├── Piece.java                       # Peça com dono, símbolo, tipo e histórico de movimento
│   │   ├── PieceType.java                   # Definição configurável de tipo de peça via JSON
│   │   ├── Player.java                      # Jogador (id, symbol, direction)
│   │   └── Position.java                    # Coordenada (row, column)
│   ├── rules/
│   │   ├── TurnAction.java                  # Contrato unificado de ação de turno (Strategy)
│   │   ├── PlacementTurnAction.java         # Adaptador para jogos de posicionamento
│   │   ├── MovementTurnAction.java          # Execução de movimentação, captura e promoção
│   │   ├── PlacementRule.java               # Interface para regras de posicionamento
│   │   ├── EmptyPositionPlacementRule.java  # Posicionamento em casa livre ("EMPTY_POSITION")
│   │   ├── GravityPlacementRule.java        # Posicionamento por gravidade ("GRAVITY")
│   │   ├── FlankPlacementRule.java          # Posicionamento por flanqueamento ("FLANK_CAPTURE")
│   │   ├── WinCondition.java                # Interface para condições de vitória
│   │   ├── AlignmentWinCondition.java       # Vitória por alinhamento ("ALIGNMENT")
│   │   ├── EliminationWinCondition.java     # Vitória por eliminação ("ELIMINATION")
│   │   ├── ReachPositionWinCondition.java   # Vitória por alcance da borda oposta ("REACH_POSITION")
│   │   ├── CaptureTargetWinCondition.java   # Vitória por captura da peça-alvo ("CAPTURE_TARGET")
│   │   ├── MostPiecesWinCondition.java      # Vitória por maioria de peças ("MOST_PIECES")
│   │   ├── capture/                         # Estratégias polimórficas de captura
│   │   │   ├── CaptureRule.java
│   │   │   ├── NoCaptureRule.java           # "NONE"
│   │   │   ├── ReplaceCaptureRule.java      # "REPLACE"
│   │   │   ├── JumpCaptureRule.java         # "JUMP"
│   │   │   └── FlankCaptureRule.java        # "FLANK"
│   │   └── movement/                        # Hierarquia polimórfica de movimentação
│   │       ├── MovementRule.java
│   │       ├── BaseMovementRule.java        # Classe base abstrata (Herança)
│   │       ├── OrthogonalMovementRule.java  # "ORTHOGONAL"
│   │       ├── DiagonalMovementRule.java    # "DIAGONAL"
│   │       ├── OmnidirectionalMovementRule.java # "OMNIDIRECTIONAL"
│   │       ├── KnightMovementRule.java      # "KNIGHT"
│   │       ├── PawnMovementRule.java        # "PAWN"
│   │       ├── ForwardDiagonalMovementRule.java # "FORWARD_OR_DIAGONAL"
│   │       └── DiagonalForwardMovementRule.java # "DIAGONAL_FORWARD"
│   └── ui/
│       └── ConsoleRenderer.java             # Renderização dinâmica do tabuleiro no terminal
└── docs/
    ├── class_diagram_checkpoint1.drawio.svg
    ├── class_diagram_checkpoint2.svg
    ├── class_diagram_checkpoint3.md         # Diagrama de classes final (Mermaid)
    ├── class_diagram_checkpoint3.svg        # Diagrama de classes final (SVG)
    └── DOCUMENTACAO_PROJETO.md              # Documentação técnica detalhada de classes e métodos
```

---

## 🚀 Como Compilar e Executar

É necessário ter o **Java (JDK 17+)** e o **Maven** instalados (ou usar uma IDE como IntelliJ IDEA / VS Code / Eclipse com Maven integrado).

### Opção 1: Pelo Terminal (Maven)
1. Compile e execute o menu principal:
   ```bash
   mvn compile exec:java
   ```
2. **(Opcional)** Para iniciar diretamente um arquivo de configuração específico via linha de comando:
   ```bash
   mvn compile exec:java -Dexec.args="games/xadrez.json"
   ```

### Opção 2: Pela IDE (IntelliJ IDEA / VS Code / Eclipse)
1. Abra o projeto na IDE (sincronize o `pom.xml` se solicitado).
2. Execute a classe `src/Main.java` diretamente pelo botão **Run**.

---

## 🎮 Jogos Disponíveis (`games/`) — 11 Jogos Configurados

1. **Xadrez Clássico (`games/xadrez.json`)** — 8×8, 6 tipos de peças (`K`, `Q`, `R`, `B`, `N`, `P`), avanço duplo inicial e promoção do peão para Rainha, captura `REPLACE`, vitória `CAPTURE_TARGET` (`K`).
2. **Mini Xadrez Gardner (`games/mini_xadrez.json`)** — 5×5, variante rápida do Xadrez com promoção de peão e vitória `CAPTURE_TARGET` (`K`).
3. **Damas (`games/damas.json`)** — 8×8, Pedras (`DIAGONAL_FORWARD`), captura por salto (`JUMP`), promoção para Dama (`DIAGONAL`), vitória `ELIMINATION` (ou bloqueio).
4. **Othello / Reversi (`games/othello.json`)** — 8×8, posicionamento `FLANK_CAPTURE` convertendo peças adversárias, passagem automática de turno e vitória `MOST_PIECES`.
5. **Breakthrough (`games/breakthrough.json`)** — 6×6, avanço frontal/diagonal (`FORWARD_OR_DIAGONAL`), captura `REPLACE`, vitória combinada `REACH_POSITION` ou `ELIMINATION`.
6. **Hexapawn (`games/hexapawn.json`)** — 3×3, 3 peões por jogador (`PAWN`), vitória combinada `REACH_POSITION` ou `ELIMINATION`.
7. **Guerra dos Cavalos (`games/guerra_dos_cavalos.json`)** — 6×6, batalha de cavalos (`KNIGHT`), captura `REPLACE`, vitória `ELIMINATION`.
8. **Connect Four (`games/connect_four.json`)** — 6×7, 2 jogadores, `GRAVITY`, `ALIGNMENT` (4).
9. **Connect Four 3 Jogadores (`games/connect_four_3_jogadores.json`)** — 7×8, 3 jogadores, `GRAVITY`, `ALIGNMENT` (4).
10. **Gomoku 5x5 — 3 Jogadores (`games/gomoku_3_jogadores.json`)** — 5×5, 3 jogadores, `EMPTY_POSITION`, `ALIGNMENT` (4).
11. **Jogo da Velha (`games/jogo_da_velha.json`)** — 3×3, 2 jogadores, `EMPTY_POSITION`, `ALIGNMENT` (3).

---

## ⚙️ Regras Suportadas pelo JSON

- **`rules.mode`**: `"PLACEMENT"` (padrão) ou `"MOVEMENT"`.
- **`rules.placement`** *(modo `PLACEMENT`)*: `"EMPTY_POSITION"`, `"GRAVITY"`, `"FLANK_CAPTURE"`.
- **`rules.capture`**: `"NONE"` (padrão), `"REPLACE"`, `"JUMP"`, `"FLANK"`.
- **`pieces.<CODE>.movement`** *(modo `MOVEMENT`)*: `"ORTHOGONAL"`, `"DIAGONAL"`, `"OMNIDIRECTIONAL"`, `"KNIGHT"`, `"PAWN"`, `"FORWARD_OR_DIAGONAL"`, `"DIAGONAL_FORWARD"`.
- **`rules.winCondition` / `rules.winConditions`**: `"ALIGNMENT"` (`quantity`), `"ELIMINATION"`, `"REACH_POSITION"`, `"CAPTURE_TARGET"` (`target`), `"MOST_PIECES"`.

---

## 🏛️ Conceitos de POO e Diagrama de Classes

- **Encapsulamento:** Estado interno de `Board`, `Piece`, `PieceType` e `TurnManager` protegido contra alterações inválidas.
- **Herança:** `GameException` → `InvalidConfigurationException`, `InvalidMoveException`, `InvalidPositionException`; e `BaseMovementRule` → 7 regras concretas de movimentação.
- **Interfaces e Polimorfismo:** `TurnAction`, `PlacementRule`, `MovementRule`, `CaptureRule` e `WinCondition`.
- **Composição e Coleções:** `Game` composto por `Board`, `TurnManager`, `TurnAction`, `List<WinCondition>` e `ConsoleRenderer`; `GameLoader` usando registros em `Map`.

Consulte o diagrama completo do Checkpoint 3 em [`docs/class_diagram_checkpoint3.md`](docs/class_diagram_checkpoint3.md) ([SVG](docs/class_diagram_checkpoint3.svg)) e a documentação técnica em [`docs/DOCUMENTACAO_PROJETO.md`](docs/DOCUMENTACAO_PROJETO.md).
