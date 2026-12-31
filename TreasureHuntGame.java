import java.util.Scanner;

// This is the class that starts the game.
public class TreasureHuntGame {
    public static void main(String[] args) {
        Game game = new Game();
        game.start();
    }
}

// Game runs the simple console game.
class Game {
    private final Scanner input = new Scanner(System.in);
    private final Player player = new Player();
    private final GameMap map = new GameMap();
    private final GameManager manager = new GameManager(player, map);

    public void start() {
        System.out.println("=== TREASURE HUNT ADVENTURE ===");
        System.out.println("Find the key and reach the treasure.\n");

        while (!manager.isGameOver()) {
            map.display(player);
            System.out.println("Health: " + player.getHealth()
                    + " | Coins: " + player.getCoins()
                    + " | Keys: " + player.getKeys());
            System.out.print("Move: W=up, A=left, S=down, D=right: ");

            String choice = input.nextLine().trim();
            if (choice.length() == 0) {
                System.out.println("Please enter W, A, S, or D.\n");
            } else {
                System.out.println(manager.move(choice.charAt(0)));
            }
        }

        if (manager.hasWon()) {
            System.out.println("You unlocked the treasure. You win!");
        } else {
            System.out.println("Game over. Your health reached zero.");
        }
        System.out.println("Coins collected: " + player.getCoins());
        input.close();
    }
}

// Player stores the player's position and score.
class Player {
    private int row = 0;
    private int column = 0;
    private int health = 100;
    private int coins = 0;
    private int keys = 0;
    private boolean hasShield = false;

    public int getRow() { return row; }
    public int getColumn() { return column; }
    public int getHealth() { return health; }
    public int getCoins() { return coins; }
    public int getKeys() { return keys; }
    public boolean hasShield() { return hasShield; }

    public void moveTo(int newRow, int newColumn) {
        row = newRow;
        column = newColumn;
    }

    public void addCoins(int amount) { coins = coins + amount; }
    public void addKey() { keys = keys + 1; }
    public void collectShield() { hasShield = true; }

    public void takeDamage(int amount) {
        health = health - amount;
        if (health < 0) health = 0;
    }

    public void heal(int amount) {
        health = health + amount;
        if (health > 100) health = 100;
    }

    public boolean useShield() {
        if (hasShield) {
            hasShield = false;
            return true;
        }
        return false;
    }
}

// GameMap stores the 5 by 5 board and its hidden items.
class GameMap {
    private final GameItem[][] items = new GameItem[5][5];
    private final boolean[][] visited = new boolean[5][5];

    public GameMap() {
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

    public void visit(int row, int column) {
        visited[row][column] = true;
    }

    public GameItem getItem(int row, int column) {
        return items[row][column];
    }

    public void removeItem(int row, int column) {
        items[row][column] = null;
    }

    public void display(Player player) {
        System.out.println("\nMap: ? unexplored, P player, . empty");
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

// GameItem is the parent class for every item.
abstract class GameItem {
    private final String symbol;

    public GameItem(String symbol) {
        this.symbol = symbol;
    }

    public String getSymbol() { return symbol; }
    public abstract String use(Player player);
    public boolean isTreasure() { return false; }
}

class Coin extends GameItem {
    public Coin() { super("C"); }
    public String use(Player player) {
        player.addCoins(10);
        return "You found a coin. Coins increased by 10.";
    }
}

class Snake extends GameItem {
    public Snake() { super("S"); }
    public String use(Player player) {
        if (player.useShield()) {
            return "A snake attacked, but your shield protected you.";
        }
        player.takeDamage(20);
        return "A snake attacked. You lost 20 health.";
    }
}

class Trap extends GameItem {
    public Trap() { super("T"); }
    public String use(Player player) {
        player.takeDamage(10);
        return "You found a trap. You lost 10 health.";
    }
}

class Key extends GameItem {
    public Key() { super("K"); }
    public String use(Player player) {
        player.addKey();
        return "You found the treasure key.";
    }
}

class Shield extends GameItem {
    public Shield() { super("D"); }
    public String use(Player player) {
        player.collectShield();
        return "You found a shield. It blocks one snake attack.";
    }
}

class HealthPotion extends GameItem {
    public HealthPotion() { super("H"); }
    public String use(Player player) {
        player.heal(20);
        return "You found a health potion. Health increased by up to 20.";
    }
}

class Clue extends GameItem {
    public Clue() { super("L"); }
    public String use(Player player) {
        return "Clue: the treasure is in the bottom-right corner.";
    }
}

class Treasure extends GameItem {
    public Treasure() { super("$"); }
    public String use(Player player) {
        if (player.getKeys() > 0) {
            return "You used the key and found the treasure!";
        }
        return "The treasure is locked. Find the key first.";
    }

    public boolean isTreasure() { return true; }
}

// GameManager checks movement and the game rules.
class GameManager {
    private final Player player;
    private final GameMap map;
    private boolean won = false;

    public GameManager(Player player, GameMap map) {
        this.player = player;
        this.map = map;
    }

    public String move(char direction) {
        int nextRow = player.getRow();
        int nextColumn = player.getColumn();
        direction = Character.toUpperCase(direction);

        if (direction == 'W') nextRow--;
        else if (direction == 'A') nextColumn--;
        else if (direction == 'S') nextRow++;
        else if (direction == 'D') nextColumn++;
        else return "Invalid move. Use W, A, S, or D.\n";

        if (!map.isInside(nextRow, nextColumn)) {
            return "You cannot move outside the map.\n";
        }

        player.moveTo(nextRow, nextColumn);
        map.visit(nextRow, nextColumn);
        GameItem item = map.getItem(nextRow, nextColumn);

        if (item == null) return "The square is empty.\n";

        String result = item.use(player);
        if (item.isTreasure()) {
            if (player.getKeys() > 0) {
                won = true;
                map.removeItem(nextRow, nextColumn);
            }
        } else {
            map.removeItem(nextRow, nextColumn);
        }
        return result + "\n";
    }

    public boolean isGameOver() {
        return won || player.getHealth() == 0;
    }

    public boolean hasWon() { return won; }
}

