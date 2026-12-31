import java.util.Scanner;

// A small console game that demonstrates beginner Java OOP ideas.
public class TreasureHuntGame {
    public static void main(String[] args) {
        Game game = new Game();
        game.start();
    }
}

class Game {
    private final Scanner scanner = new Scanner(System.in);
    private final Player player = new Player();
    private final GameMap map = new GameMap();
    private final GameManager manager = new GameManager(player, map);

    public void start() {
        System.out.println("=== TREASURE HUNT ADVENTURE ===");
        System.out.println("Find the key, then reach the treasure. Watch your health!\n");

        while (!manager.isGameOver()) {
            map.display(player);
            System.out.println("Health: " + player.getHealth()
                    + " | Coins: " + player.getCoins()
                    + " | Keys: " + player.getKeys()
                    + " | Shield: " + (player.hasShield() ? "yes" : "no"));
            System.out.print("Move (W=up, A=left, S=down, D=right): ");

            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("Please enter W, A, S, or D.\n");
                continue;
            }

            manager.move(input.charAt(0));
        }

        if (manager.hasWon()) {
            System.out.println("You found and unlocked the treasure! You win!");
        } else {
            System.out.println("Game over. Your health reached zero.");
        }
        System.out.println("Final coins: " + player.getCoins());
        scanner.close();
    }
}

class Player {
    private int row = 0;
    private int column = 0;
    private int health = 100;
    private int coins = 0;
    private int keys = 0;
    private boolean shield = false;

    public int getRow() { return row; }
    public int getColumn() { return column; }
    public int getHealth() { return health; }
    public int getCoins() { return coins; }
    public int getKeys() { return keys; }
    public boolean hasShield() { return shield; }

    public void moveTo(int newRow, int newColumn) {
        row = newRow;
        column = newColumn;
    }

    public void addCoins(int amount) { coins += amount; }
    public void addKey() { keys++; }

    public void heal(int amount) {
        health = Math.min(100, health + amount);
    }

    public void takeDamage(int amount) {
        health = Math.max(0, health - amount);
    }

    public void collectShield() { shield = true; }

    // Returns true when the shield blocked this attack.
    public boolean useShield() {
        if (shield) {
            shield = false;
            return true;
        }
        return false;
    }
}

class GameMap {
    private final GameItem[][] items = new GameItem[5][5];
    private final boolean[][] visited = new boolean[5][5];

    public GameMap() {
        // Coordinates are row, column. The player starts at (0, 0).
        items[0][1] = new Coin();
        items[1][1] = new Snake();
        items[1][2] = new Shield();
        items[2][1] = new HealthPotion();
        items[2][2] = new Trap();
        items[3][2] = new Clue();
        items[3][3] = new Key();
        items[4][4] = new Treasure();
        visited[0][0] = true;
    }

    public boolean isInside(int row, int column) {
        return row >= 0 && row < 5 && column >= 0 && column < 5;
    }

    public GameItem getItem(int row, int column) {
        return items[row][column];
    }

    public void clearItem(int row, int column) {
        items[row][column] = null;
    }

    public void markVisited(int row, int column) {
        visited[row][column] = true;
    }

    public void display(Player player) {
        System.out.println("\nMap ( ? = unexplored, . = empty, P = you )");
        for (int row = 0; row < 5; row++) {
            for (int column = 0; column < 5; column++) {
                if (row == player.getRow() && column == player.getColumn()) {
                    System.out.print("P ");
                } else if (!visited[row][column]) {
                    System.out.print("? ");
                } else if (items[row][column] == null) {
                    System.out.print(". ");
                } else {
                    System.out.print(items[row][column].getSymbol() + " ");
                }
            }
            System.out.println();
        }
    }
}

abstract class GameItem {
    private final String symbol;

    public GameItem(String symbol) { this.symbol = symbol; }
    public String getSymbol() { return symbol; }
    public abstract void interact(Player player);
}

class Coin extends GameItem {
    public Coin() { super("C"); }
    public void interact(Player player) {
        player.addCoins(10);
        System.out.println("You found a coin! +10 coins.");
    }
}

class Snake extends GameItem {
    public Snake() { super("S"); }
    public void interact(Player player) {
        if (player.useShield()) {
            System.out.println("A snake attacked, but your shield blocked it!");
        } else {
            player.takeDamage(20);
            System.out.println("A snake attacked! You lost 20 health.");
        }
    }
}

class Trap extends GameItem {
    public Trap() { super("T"); }
    public void interact(Player player) {
        player.takeDamage(10);
        System.out.println("You stepped on a trap and lost 10 health.");
    }
}

class Key extends GameItem {
    public Key() { super("K"); }
    public void interact(Player player) {
        player.addKey();
        System.out.println("You found the treasure key!");
    }
}

class HealthPotion extends GameItem {
    public HealthPotion() { super("H"); }
    public void interact(Player player) {
        player.heal(20);
        System.out.println("You used a health potion. Health increased by 20 (up to 100).");
    }
}

class Shield extends GameItem {
    public Shield() { super("D"); }
    public void interact(Player player) {
        player.collectShield();
        System.out.println("You found a shield. It blocks one snake attack.");
    }
}

class Clue extends GameItem {
    public Clue() { super("?"); }
    public void interact(Player player) {
        System.out.println("Clue: the treasure is in the bottom-right corner.");
    }
}

class Treasure extends GameItem {
    public Treasure() { super("$"); }
    public void interact(Player player) {
        if (player.getKeys() > 0) {
            System.out.println("The key unlocked the treasure!");
        } else {
            System.out.println("The treasure is locked. Find a key first.");
        }
    }
}

class GameManager {
    private final Player player;
    private final GameMap map;
    private boolean won = false;

    public GameManager(Player player, GameMap map) {
        this.player = player;
        this.map = map;
    }

    public void move(char direction) {
        int nextRow = player.getRow();
        int nextColumn = player.getColumn();

        switch (Character.toUpperCase(direction)) {
            case 'W': nextRow--; break;
            case 'A': nextColumn--; break;
            case 'S': nextRow++; break;
            case 'D': nextColumn++; break;
            default:
                System.out.println("Invalid move. Use W, A, S, or D.\n");
                return;
        }

        if (!map.isInside(nextRow, nextColumn)) {
            System.out.println("You cannot move outside the map.\n");
            return;
        }

        player.moveTo(nextRow, nextColumn);
        map.markVisited(nextRow, nextColumn);
        GameItem item = map.getItem(nextRow, nextColumn);

        if (item != null) {
            item.interact(player);
            if (item instanceof Treasure) {
                if (player.getKeys() > 0) {
                    won = true;
                    map.clearItem(nextRow, nextColumn);
                }
            } else {
                // Remove collected items so they cannot activate a second time.
                map.clearItem(nextRow, nextColumn);
            }
        }
        System.out.println();
    }

    public boolean isGameOver() {
        return won || player.getHealth() <= 0;
    }

    public boolean hasWon() { return won; }
}

