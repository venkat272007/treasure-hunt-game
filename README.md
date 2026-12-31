# Treasure Hunt Adventure

A simple Java console game based on the project rules in the PDF.

## Start the game

Open `TreasureHuntGame.java` in a Java editor such as BlueJ, IntelliJ IDEA, Eclipse, or VS Code with Java support. Click the editor's **Run** button for `TreasureHuntGame`. The game opens in the editor's console area.

## Play

- Enter `W` to move up, `A` to move left, `S` to move down, or `D` to move right.
- The map has 5 rows and 5 columns. You start at `(0, 0)`.
- `?` means unexplored, `P` is your position, and `.` is an empty square.
- Find the key (`K`) before the treasure (`$`). The treasure is in the bottom-right corner.
- A coin (`C`) adds 10 coins. A snake (`S`) removes 20 health. A trap (`T`) removes 10 health.
- A shield (`D`) blocks one snake attack. A health potion (`H`) restores up to 20 health. A clue (`L`) gives a hint.
- Health starts at 100 and cannot go above 100. The game ends when health reaches zero or you unlock the treasure.
- Items are used once and are not activated again when you revisit their square.

## Main Java classes

- `Game` starts the game and reads each move.
- `Player` stores health, coins, keys, shield, and position.
- `GameMap` stores and displays the 5 by 5 map.
- `GameItem` is the parent class for items such as `Coin`, `Snake`, and `Treasure`.
- `GameManager` checks moves, item actions, and the win or game-over conditions.

