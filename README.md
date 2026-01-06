# Hunter Board Game

A Java Swing board game where hunters try to catch a fugitive.

## Description

A turn-based strategy game with a graphical interface. One player controls a fugitive trying to escape, while hunters work together to catch them. Features variable board sizes and visual move feedback.

## Game Rules

- 2 players: Fugitive vs Hunters
- Fugitive tries to evade capture
- Hunters coordinate to corner the fugitive
- Win by trapping or reaching objective

## Features

- Graphical Swing UI with colored pieces
- Variable board sizes (select at start)
- Turn indicator and status display
- Move validation with error dialogs
- Winner announcement

## How It Works

1. Select board size (shown as buttons)
2. Click a piece to select it
3. Click destination to move
4. Invalid moves show error message
5. Game ends when winner is determined

## Usage

```bash
cd src
javac *.java
java HuntingGUI
```

## Files

- `src/HuntingGUI.java` - Main UI and game controller
- `src/Game.java` - Game logic and state
- `src/GameBoard.java` - Board representation
- `src/Position.java` - Position utilities
- `src/InvalidMoveException.java` - Custom exception
