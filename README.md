# Board Game Engine

**Alunos:**
* Arthur de Souza Bezerra
* Gabriel de Oliveira Guedes

Motor genérico e extensível para jogos de tabuleiro desenvolvido em Java com **Interface Gráfica (Swing)** e suporte a **Terminal (`--console`)**, aplicando os conceitos de Programação Orientada a Objetos (POO) para a disciplina de Linguagem de Programação Orientada a Objetos (LPOO).

> *Nota: A estruturação e revisão deste arquivo `README.md` foram elaboradas com o auxílio de Inteligência Artificial.*

---

## Objetivo do Projeto (Entrega Final)

Consolidar uma **Game Engine** extensível capaz de separar completamente o núcleo de execução das regras específicas de cada jogo. A partir de arquivos de configuração externos no formato `.json` (interpretados com **Gson**), a aplicação instancia dinamicamente o tabuleiro, o estado inicial, os jogadores, as regras de posicionamento/movimentação, captura e condições de vitória e empate por meio de interfaces, herança, polimorfismo e registro de fábricas (`RuleRegistry`), permitindo adicionar novos jogos apenas com novos arquivos `.json`, sem alterar o código-fonte da Engine.

### Jogos Suportados Atualmente
* **Jogo da Velha (`games/jogo_da_velha.json`):** Tabuleiro $3 \times 3$, posicionamento livre (`FREE_POSITIONING`) e vitória por alinhamento de 3 peças (`ALIGNMENT`).
* **Connect Four (`games/connect_four.json`):** Tabuleiro $6 \times 7$, posicionamento com gravidade (`GRAVITY_POSITIONING`) e vitória por alinhamento de 4 peças (`ALIGNMENT`).
* **Damas Simplificada (`games/damas_simplificada.json`):** Tabuleiro $6 \times 6$ com configuração inicial (`initialSetup`), movimento diagonal (`DIAGONAL_MOVEMENT`), captura por salto (`JUMP_CAPTURE`) e vitória por eliminação (`ELIMINATION`).
* **Corrida de Tabuleiro (`games/corrida_tabuleiro.json`):** Tabuleiro $5 \times 5$ com configuração inicial, movimento adjacente (`ADJACENT_MOVEMENT`) e vitória ao alcançar o lado oposto (`REACH_POSITION`).

---

## Justificativa da Arquitetura

* **Leitura Direta com Gson (`JsonParser` + `ConfigValidator`):** O `GameLoader` utiliza o `JsonParser` do Gson para validar a sintaxe JSON sem precisar de classes anêmicas intermediárias, delegando ao `ConfigValidator` a validação semântica antes da partida começar.
* **Encapsulamento com `BoardView`:** As interfaces externas (`BoardGUI` e `ConsoleUI`) recebem `BoardView` em vez de `Board`, impedindo alterações diretas na matriz do tabuleiro fora do fluxo controlado por `Game.playTurn(Move)`.
* **Separação entre Estado e Regras (`model` vs `rulesconditions`):** As entidades da partida ficam isoladas em `model/`, enquanto todas as regras de movimentação, captura, vitória e empate ficam em `rulesconditions/`.
* **Herança + Template Method (`MovementRule`):** As regras de movimentação (`AdjacentMovementRule` e `DiagonalMovementRule`) herdam da classe abstrata `MovementRule`, que centraliza validação de origem, limites, posse da peça e aplicação de `CaptureRule`, delegando apenas a regra geométrica (`isValidStep`) às subclasses.
* **Polimorfismo e Extensibilidade (`MoveRule`, `CaptureRule`, `WinCondition`, `DrawCondition`, `RuleRegistry`):** `Game` interage exclusivamente com interfaces, enquanto `RuleRegistry` mapeia chaves do JSON para fábricas funcionais sem blocos `switch` acoplados a jogos específicos.

---

## Estrutura de Pacotes e Diretórios

```text
board-game-engine-gga-main/
├── games/                                      # Arquivos de configuração dos jogos
│   ├── connect_four.json
│   ├── corrida_tabuleiro.json
│   ├── damas_simplificada.json
│   └── jogo_da_velha.json
├── lib/                                        # Dependências externas
│   └── gson-2.11.0.jar
└── src/
    ├── Main.java                               # Ponto de entrada: inicia GUI ou modo --console
    ├── exception/                              # Exceções personalizadas
    │   ├── InvalidConfigurationException.java
    │   ├── InvalidMoveException.java
    │   └── InvalidPositionException.java
    ├── loader/                                 # Interpretação, validação e registro de regras
    │   ├── ConfigValidator.java
    │   ├── GameLoader.java
    │   └── RuleRegistry.java
    ├── model/                                  # Entidades e estado central da partida
    │   ├── Board.java
    │   ├── BoardView.java
    │   ├── Game.java
    │   ├── GameState.java
    │   ├── Move.java
    │   ├── Piece.java
    │   ├── Player.java
    │   └── Position.java
    ├── rulesconditions/                        # Regras de movimento, captura, vitória e empate
    │   ├── AdjacentMovementRule.java
    │   ├── BoardFullDrawCondition.java
    │   ├── CaptureRule.java
    │   ├── DiagonalMovementRule.java
    │   ├── DrawCondition.java
    │   ├── EliminationWinCondition.java
    │   ├── FreePositioningRule.java
    │   ├── GravityPositioningRule.java
    │   ├── JumpCaptureRule.java
    │   ├── LineWinCondition.java
    │   ├── MoveRule.java
    │   ├── MovementRule.java
    │   ├── NoCaptureRule.java
    │   ├── ReachPositionWinCondition.java
    │   ├── ReplaceCaptureRule.java
    │   └── WinCondition.java
    └── ui/                                     # Interfaces com o usuário (GUI e Terminal)
        ├── BoardGUI.java
        └── ConsoleUI.java
```

---

## Como Compilar e Executar

Certifique-se de estar na **raiz do projeto** (`board-game-engine-gga-main/`) e possuir o **JDK 17+** instalado.

### 1. Compilar o código-fonte
```bash
javac -encoding UTF-8 -cp "lib/*" -d bin src/*.java src/exception/*.java src/loader/*.java src/model/*.java src/rulesconditions/*.java src/ui/*.java
```

### 2. Executar a Engine

**Interface Gráfica (padrão):**
- Linux / macOS:
  ```bash
  java -cp "bin:lib/*" Main
  ```
- Windows:
  ```cmd
  java -cp "bin;lib/*" Main
  ```

**Interface Gráfica carregando um `.json` específico:**
- Linux / macOS:
  ```bash
  java -cp "bin:lib/*" Main games/damas_simplificada.json
  ```
- Windows:
  ```cmd
  java -cp "bin;lib/*" Main games/damas_simplificada.json
  ```

**Modo Terminal (`--console`):**
- Linux / macOS:
  ```bash
  java -cp "bin:lib/*" Main --console
  ```
- Windows:
  ```cmd
  java -cp "bin;lib/*" Main --console
  ```

---

## Formato do Arquivo de Configuração (`.json`)

```json
{
  "game": "Nome do Jogo",
  "board": {
    "rows": 6,
    "columns": 6,
    "initialSetup": [
      [".", "P", ".", "P", ".", "P"]
    ]
  },
  "players": {
    "count": 2,
    "names": ["Jogador A", "Jogador B"],
    "symbols": ["X", "O"]
  },
  "rules": {
    "placement": "FREE_POSITIONING",
    "movement": "DIAGONAL_MOVEMENT",
    "capture": "JUMP_CAPTURE",
    "winCondition": {
      "type": "ALIGNMENT",
      "quantity": 3,
      "targetRow": 0
    },
    "drawCondition": "BOARD_FULL"
  }
}
```

* **`placement` (opcional se `movement` for informado):** `FREE_POSITIONING` (ou `EMPTY_POSITION`), `GRAVITY_POSITIONING`.
* **`movement` (opcional se `placement` for informado):** `ADJACENT_MOVEMENT`, `DIAGONAL_MOVEMENT`.
* **`capture` (opcional):** `NONE`, `JUMP_CAPTURE`, `REPLACE_CAPTURE`.
* **`winCondition.type`:** `ALIGNMENT` (usa `quantity`), `ELIMINATION`, `REACH_POSITION` (`targetRow` opcional).
* **`drawCondition` (opcional):** `BOARD_FULL` (padrão).
* **`initialSetup` e `players.names`:** opcionais.

---

## Diagrama de Classes (UML)

```mermaid
classDiagram
    class Main {
        +main(String[] args) void
    }

    class GameLoader {
        -ConfigValidator validator
        -RuleRegistry ruleRegistry
        +loadFromFile(Path filePath) Game
    }

    class ConfigValidator {
        +validate(JsonObject root) void
    }

    class RuleRegistry {
        +createMoveRule(JsonObject rulesObj) MoveRule
        +createWinCondition(JsonObject winObj, int rows, int cols) WinCondition
        +createDrawCondition(JsonObject rulesObj) DrawCondition
    }

    class BoardGUI {
        -GameLoader loader
        -Game currentGame
        +launch(Path initialGamePath) void
    }

    class ConsoleUI {
        -Scanner scanner
        +selectGame(List~String~ gameFiles) int
        +start(Game game) void
    }

    class Game {
        -String name
        -Board board
        -List~Player~ players
        -MoveRule moveRule
        -WinCondition winCondition
        -DrawCondition drawCondition
        +playTurn(Move move) void
        +getBoard() BoardView
        +getPlayers() List~Player~
    }

    class BoardView {
        <<interface>>
        +getRows() int
        +getColumns() int
        +getPieceAt(Position pos) Piece
        +getPieceAt(int row, int col) Piece
        +isEmpty(Position pos) boolean
        +isFull() boolean
        +countPieces(Piece piece) int
    }

    class Board {
        +placePiece(Piece piece, Position pos) void
        +removePiece(Position pos) void
        +movePiece(Position from, Position to) void
    }

    class MoveRule {
        <<interface>>
        +execute(Board board, Piece piece, Move move) void
        +requiresRow() boolean
        +requiresOrigin() boolean
    }

    class MovementRule {
        <<abstract>>
        -CaptureRule captureRule
        +execute(Board board, Piece piece, Move move) void
        #isValidStep(int dr, int dc, boolean supportsJump)* boolean
        #getInvalidStepMessage()* String
    }

    class CaptureRule {
        <<interface>>
        +applyCapture(Board board, Piece piece, Move move) void
        +supportsJump() boolean
    }

    class WinCondition {
        <<interface>>
        +hasWon(BoardView board, Player currentPlayer, List~Player~ players) boolean
    }

    class DrawCondition {
        <<interface>>
        +isDraw(BoardView board, List~Player~ players) boolean
    }

    Main ..> BoardGUI : inicia GUI
    Main ..> GameLoader : usa
    Main ..> ConsoleUI : inicia terminal
    BoardGUI --> GameLoader : carrega jogos
    BoardGUI --> Game : interage
    BoardGUI ..> BoardView : consulta
    GameLoader --> ConfigValidator : valida
    GameLoader --> RuleRegistry : cria regras
    GameLoader ..> Game : instancia
    ConsoleUI ..> Game : interage
    ConsoleUI ..> BoardView : consulta
    BoardView <|.. Board : implementa
    Game *-- Board : possui
    Game --> MoveRule : delega jogada
    Game --> WinCondition : verifica vitória
    Game --> DrawCondition : verifica empate
    MoveRule <|.. FreePositioningRule
    MoveRule <|.. GravityPositioningRule
    MoveRule <|.. MovementRule
    MovementRule <|-- AdjacentMovementRule
    MovementRule <|-- DiagonalMovementRule
    MovementRule --> CaptureRule : aplica
    CaptureRule <|.. NoCaptureRule
    CaptureRule <|.. JumpCaptureRule
    CaptureRule <|.. ReplaceCaptureRule
    WinCondition <|.. LineWinCondition
    WinCondition <|.. EliminationWinCondition
    WinCondition <|.. ReachPositionWinCondition
    DrawCondition <|.. BoardFullDrawCondition
