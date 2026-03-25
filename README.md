# 🎄 Christmas Tetris

**Quarter:** Autumn 2025  
**Project:** TCSS 305 Tetris

A fully-featured, Christmas-themed implementation of the classic Tetris game built in Java Swing. Featuring festive
visuals, holiday music, sound effects, a persistent high score system, and a piece-hold mechanic.

**Java 21** · **Swing** · **MVC Architecture** · **Observer Pattern (PropertyChangeListener)**

---

## 👥 Group Members

- Alejandro Zamora
- Sofiia Kabaldina
- Makani Malawo
- Christopher Pihlman
- 
---

## ✨ Features

- **Classic Tetris gameplay** — all 7 tetrominoes (I, J, L, O, S, T, Z) with wall kick support
- **Christmas theme** — festive background GIFs, holiday color palette, and Christmas-styled panels
- **Background music** — a custom Tetris/Jingle Bells mashup plays during gameplay
- **Sound effects** — unique sounds for piece movement, rotation, dropping, and line clears
- **Mute toggle** — all audio can be silenced with a single key
- **Scoring & leveling system** — score is calculated based on lines cleared and current level; every 10 lines advances the level
- **Dynamic timer speed** — the game speeds up as the level increases (base: 600ms, min: 10ms)
- **Next piece preview** — displays the upcoming tetromino
- **Hold piece** *(extra credit)* — swap the current piece into a hold slot and retrieve it later
- **Persistent high scores** *(extra credit)* — top 5 scores saved across sessions via Java serialization; prompts for
    3-letter initials on a new high score
- **Game Over panel** — slides up with final stats and top score display; slides back down on new game
- **JMenu bar** — File menu with New Game, End Game, and Reset High Scores options
- **Controls panel** — in-game reference for all key bindings

---

## ⚙️ How It Works

- The game model is driven by `TetrisGame`, which implements `PropertyChangeEnabledGameControls`.
- The GUI listens for `GameEvent` records fired by the model using Java's `PropertyChangeListener` framework.
- Events are type-safe sealed records: `GameStateChanged`, `CurrentPieceChanged`, `NextPieceChanged`,
  `HeldPieceChanged`, `FrozenBlocksChanged`, `RowsCleared`, and `PlaySound`.
- A `javax.swing.Timer` drives the game loop, calling `game.step()` at a delay that decreases with each level.
- Piece rotation uses the standard SRS (Super Rotation System) wall kick tables.
- High scores are persisted to `tetris_HighScores.dat` using Java serialization.

---

## 🎮 Controls

| Action         | Key(s)         |
|----------------|----------------|
| Move Left      | `←` or `A`     |
| Move Right     | `→` or `D`     |
| Move Down      | `↓` or `S`     |
| Rotate Right   | `↑` or `W`     |
| Rotate Left    | `Z`            |
| Hold Piece     | `C`            |
| Drop Piece     | `Space`        |
| Pause          | `P`            |
| Mute / Unmute  | `M`            |
| New Game       | `N`            |
| End Game       | `E`            |

---

## 🏆 Scoring System

| Lines Cleared | Base Points |
|---------------|-------------|
| 1 (Single)    | 40 × level  |
| 2 (Double)    | 100 × level |
| 3 (Triple)    | 300 × level |
| 4 (Tetris)    | 1200 × level|

- **+4 points** are also awarded each time a piece freezes in place.
- **Level up** every 10 lines cleared.

---

## 💾 High Score Persistence

- Top 5 scores are saved to `tetris_HighScores.dat` via Java serialization.
- When a game ends with a qualifying score, a dialog prompts for 3-letter initials.
- Scores persist between application sessions.
- High scores can be reset via **File → Reset High Scores** (confirmation required).

---

## 🔊 Sound Effects

All sound effects were created using [sfxr.me](https://sfxr.me/):

| Event            | File                        |
|------------------|-----------------------------|
| Piece moved      | `TetrisPieceMoved.wav`      |
| Piece rotated    | `TetrisPieceRotated.wav`    |
| Piece dropped    | `TetrisPieceDropped2.wav`   |
| Row cleared      | `TetrisRowCleared.wav`      |
| Game start       | `InitialSound.wav`          |

Background music is a custom Tetris theme × Jingle Bells mashup.

---
## 👥 Group Members

- Alejandro Zamora
- Sofiia Kabaldina
- Makani Malawo
- Christopher Pihlman

