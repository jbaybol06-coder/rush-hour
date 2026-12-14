# Two-player Rush Hour

Command line board editor and game for BPI1116 Programming Technologies.
You (hero car **A**) play against a computer (hero car **B**) that picks a random legal move.
The first player to slide their hero car out through its exit wins.

## Build and run

Requirements: JDK 17 or newer, Maven 3.8+.

```
mvn clean package
java -jar target/rushhour-1.0-jar-with-dependencies.jar
java -jar target/rushhour-1.0-jar-with-dependencies.jar levels/level1.txt
```

Without an argument (or with a missing / invalid file) the built-in 6x12 level is used.

- Tests: `mvn test`
- Coverage report: `target/site/jacoco/index.html` (after `mvn test`)
- JavaDoc: `mvn javadoc:javadoc`, then open `target/site/apidocs/index.html`
- Game log: `logs/games.log`
- Database: `rushhour.db` (SQLite file, created on first start)

## Rules

- Board N x M (default 6 rows x 12 columns). Columns are letters a, b, c..., rows are numbers 1..N.
- Vehicles are 2 or 3 cells long and slide only along their own axis, any number of free cells.
  They cannot jump, overlap, rotate or leave the board.
- On your turn you may move **any** vehicle, including the computer's car.
- A leaves through the right edge (bottom if vertical), B through the left edge (top if vertical).
  Only the owner can drive their hero out. The human moves first.

## Commands

| Command | Example | Meaning |
| --- | --- | --- |
| `help` | | list commands |
| `show` | | print the board |
| `new [rows cols]` | `new 6 12` | default level, or empty board |
| `load <file>` | `load levels/level1.txt` | load a level file |
| `add <id> <cell> <len> <H/V>` | `add C b3 2 H` | editor: place a vehicle |
| `remove <id>` | `remove C` | editor: remove a vehicle |
| `save <name>` / `open <name>` / `list` | `save mylevel` | database |
| `play` | | play the board; type moves like `A +2`, `C -1`, `moves`, `quit` |
| `exit` | | quit |

Level file format: one line per row, `.` = free cell, a letter = vehicle cell. Lines starting with `#` are comments.

## Structure

| Package | Content |
| --- | --- |
| `model` | `Board` (all rules), `Vehicle`, `Position`, `Move`, `Side`, `Orientation` |
| `game` | `Game` (turn loop + logging), `Player`, `HumanPlayer`, `RandomComputerPlayer` |
| `command` | `Menu`, `Command` and one class per menu command, `AppState` |
| `io` | `BoardFormat` (text form), `BoardPrinter` (console), `BoardFactory` (levels) |
| `persistence` | `Dao<T>`, `BoardDao`, `JdbcBoardDao` (SQLite via JDBC) |

## Design patterns

- **Command** – every menu command is a class implementing `Command`; `Menu` finds and runs it.
- **Strategy** – `Player` with `HumanPlayer` and `RandomComputerPlayer`; `Game` treats both the same.
- **DAO** – `BoardDao` / `JdbcBoardDao` hide all SQL from the game.
- **Factory Method** – `BoardFactory.defaultBoard()`, `emptyBoard()`, `fromFile()`.
- **Immutable value objects** – `Position`, `Move`, `Vehicle` (records) and `Board`.
