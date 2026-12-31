# Beginner Treasure Hunt Game

This is a small Java console game based on the attached Treasure Hunt Adventure project brief.

## Run it

You need a Java Development Kit (JDK). Save `TreasureHuntGame.java`, open a terminal in that folder, then run:

```text
javac TreasureHuntGame.java
java TreasureHuntGame
```

## Play

- Use `W` to move up, `A` to move left, `S` to move down, and `D` to move right.
- Explore the 5 by 5 map. `?` means unexplored, `.` means visited and empty, and letters show revealed items.
- Find the key (`K`) before reaching the treasure (`$`) in the bottom-right corner.
- Coins add 10, a snake removes 20 health, a trap removes 10 health, and a health potion restores 20 (up to 100).
- A shield blocks one snake attack. The game ends when health reaches zero or the treasure is unlocked.

## Where to look in the code

- `Game` starts the game and reads keyboard input.
- `Player` stores health, coins, keys, shield, and position.
- `GameMap` holds the 5 by 5 grid and displays explored spaces.
- `GameItem` is the parent class. `Coin`, `Snake`, `Trap`, `Key`, `HealthPotion`, `Shield`, `Clue`, and `Treasure` are child classes.
- `GameManager` checks moves and the win and game-over conditions.

The game uses inheritance for item types, methods to change player state, and `instanceof` to check when the player reaches the treasure. All classes are kept in one source file to make the first run simple.

