# Clue Game

A fully playable implementation of the classic board game **Clue (Cluedo)** built in Java with a Swing GUI. One human player competes against up to five AI-controlled opponents to deduce the mystery's culprit, weapon, and location through deductive reasoning and card evidence.

**Collaborator:** [Ethan Leuthauser](https://github.com/ethan-leuthauser)

---

## Demo

![Clue Game Board](docs/screenshot.png)

> *The 30×29 game board renders dynamically, highlighting valid move targets in red each turn.*

---

## Features

- **Interactive GUI** — Swing-based board that scales to window size, with color-coded players, clickable move targets, and room labels rendered in place
- **Turn-based gameplay** — Dice rolls determine movement range; players navigate walkways and doorways on a 30×29 grid loaded from a CSV layout file
- **Suggestion & accusation system** — Upon entering a room, the human player opens a modal dialog to make a suggestion; all other players are queried in turn order to disprove it with a matching card
- **Computer AI** — CPU players prioritize moving to rooms associated with cards they haven't seen yet, and generate suggestions using only unseen cards to narrow down the solution efficiently
- **Card tracking panel** — A live sidebar displays the human player's hand and all cards revealed through suggestions, organized by category (People, Rooms, Weapons)
- **Win/loss detection** — A correct accusation wins the game; an incorrect one eliminates the player; the game auto-resolves if a computer player makes an undisproved suggestion

---

## Architecture & Design

The project applies several object-oriented design patterns taught in the course and beyond:

| Pattern | Where Applied |
|---|---|
| **Singleton** | `Board`, `GameControlPanel`, `CardsPanel` — ensures a single shared game state |
| **Inheritance + Polymorphism** | Abstract `Player` class extended by `HumanPlayer` and `ComputerPlayer` |
| **MVC (partial)** | `Board` manages state (model), `paintComponent` + `BoardCell.draw()` handle rendering (view), `GameControlPanel` and mouse listeners drive input (controller) |
| **Strategy** | `ComputerPlayer` overrides `selectTarget()` and `createSuggestion()` with AI logic |
| **Observer / Listener** | `MouseListener` on the board for movement; `ActionListener` on buttons for turn and accusation events |

**Pathfinding** uses a recursive depth-first search to compute all reachable cells for a given die roll, respecting doors, secret passages, room interiors, and occupied cells.

**Configuration is data-driven** — the board layout is defined in a CSV file and game entities (rooms, players, weapons) in a plain-text setup file, so the board can be swapped without touching source code.

---

## Tech Stack

- **Java** (core language)
- **Java Swing** — `JFrame`, `JPanel`, `JDialog`, `JComboBox`, `Graphics2D`
- **JUnit 5 (Jupiter)** — 10 test suites covering board adjacency, pathfinding, AI behavior, card dealing, file parsing, and exception handling
- **CSV / plain-text config** — board layout and entity setup loaded at runtime via `Scanner` / `FileReader`

---

## Project Structure

```
src/
├── clueGame/
│   ├── Board.java              # Singleton game engine — layout, pathfinding, turn logic
│   ├── BoardCell.java          # Individual cell — type, doors, adjacency, rendering
│   ├── Player.java             # Abstract base — hand, seen cards, disprove logic
│   ├── HumanPlayer.java        # Human-controlled player
│   ├── ComputerPlayer.java     # AI player — smart suggestion & target selection
│   ├── Card.java               # Card with type (ROOM, PERSON, WEAPON)
│   ├── Solution.java           # The mystery triple (room + person + weapon)
│   ├── Room.java               # Room metadata — center, label cell, secret passage
│   ├── GameControlPanel.java   # Bottom UI — dice, current player, guess display
│   ├── CardsPanel.java         # Right sidebar — hand and seen cards
│   ├── SuggestionWindow.java   # Modal dialog for making suggestions
│   ├── AccusationWindow.java   # Modal dialog for making accusations
│   └── ClueGame.java           # Entry point — assembles the frame and panels
├── tests/                      # JUnit test suites (10 classes)
└── experiment/                 # Early adjacency/pathfinding prototypes

data/
├── ClueLayout.csv              # 30×29 board grid (rooms, walkways, doors, passages)
└── ClueSetup.txt               # Room, player, and weapon definitions with colors and start positions
```

---

## Running the Game

### Docker (easiest)

The game uses a Swing GUI, so Docker needs access to your display via X11.

**Linux:**
```bash
xhost +local:docker
docker build -t cluegame .
docker run -e DISPLAY=$DISPLAY -v /tmp/.X11-unix:/tmp/.X11-unix cluegame
```

**macOS** (requires [XQuartz](https://www.xquartz.org/)):
```bash
xhost +localhost
docker build -t cluegame .
docker run -e DISPLAY=host.docker.internal:0 cluegame
```

### From source

**Requirements:** Java 11+, any IDE with JUnit 5 support (Eclipse, IntelliJ)

1. Clone the repository
2. Open as a Java project in your IDE
3. Run `src/clueGame/ClueGame.java`
4. Click **NEXT!** to advance turns; click a highlighted cell to move the human player

To run the test suite, execute the classes under `src/tests/` with JUnit 5.

---

## Skills Demonstrated

- Object-oriented design with abstract classes, inheritance, and interfaces
- GUI programming with Java Swing (custom painting, layouts, event handling)
- Recursive graph traversal (DFS) for movement target calculation
- Data-driven design — board and entities configured via external files
- Unit testing with JUnit 5 across model, AI, and file-parsing logic
- Pair programming and collaborative development
