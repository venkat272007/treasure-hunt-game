# Treasure Hunt Adventure

A beginner-friendly Java game with a simple window and clickable buttons. You do not need to type game commands.

## Start the game

Open `TreasureHuntGame.java` in a Java editor such as BlueJ, IntelliJ IDEA, Eclipse, or VS Code with Java support. Use the editor's **Run** button for `TreasureHuntGame`. The game opens in its own window.

## Play

- Click **Up**, **Left**, **Down**, and **Right** to move around the 5 by 5 map.
- `?` is an unexplored square. `P` is your position. Other letters show items you have found.
- Find the key (`K`) before reaching the treasure (`$`) in the bottom-right corner.
- Coins (`C`) add 10. A snake (`S`) removes 20 health. A trap (`T`) removes 10 health.
- A potion (`H`) restores up to 20 health. A shield (`D`) blocks one snake attack. A clue (`L`) gives a hint.
- The game ends when you unlock the treasure or your health reaches zero.

## How the code is organized

- `Game` creates the window, map buttons, and movement buttons.
- `Player` stores your health, coins, key, shield, and position.
- `GameMap` stores the 5 by 5 board and its items.
- `GameItem` is the parent class for the different items.
- `GameManager` checks movement and the rules for winning or losing.

The item classes are kept in the same file as the main class so it is easy to open the project and press **Run**.

