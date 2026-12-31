import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

// Start the game by running this class from a Java editor.
public class TreasureHuntGame {
    public static void main(String[] args) {
        new Game();
    }
}

// Game builds the window and connects buttons to the game rules.
class Game {
    private final Player player = new Player();
    private final GameMap map = new GameMap();
    private final GameManager manager = new GameManager(player, map);
    private final JButton[][] mapButtons = new JButton[5][5];
    private final JLabel message = new JLabel("Find the key, then find the treasure!", SwingConstants.CENTER);
    private final JLabel score = new JLabel("", SwingConstants.CENTER);
    private final JFrame window = new JFrame("Treasure Hunt Adventure");
    private final JButton[] moveButtons = new JButton[4];

    public Game() {
        makeWindow();
        showMap();
        showScore();
    }

    private void makeWindow() {
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setSize(480, 520);
        window.setLayout(new BorderLayout(8, 8));

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(message);
        top.add(score);
        window.add(top, BorderLayout.NORTH);

        JPanel mapPanel = new JPanel(new GridLayout(5, 5, 4, 4));
        for (int row = 0; row < 5; row++) {
            for (int column = 0; column < 5; column++) {
                mapButtons[row][column] = new JButton("?");
                mapButtons[row][column].setEnabled(false);
                mapPanel.add(mapButtons[row][column]);
            }
        }
        window.add(mapPanel, BorderLayout.CENTER);

        JPanel controls = new JPanel(new GridLayout(2, 3, 4, 4));
        controls.add(new JLabel(""));
        moveButtons[0] = makeMoveButton("Up", 'W');
        controls.add(moveButtons[0]);
        controls.add(new JLabel(""));
        moveButtons[1] = makeMoveButton("Left", 'A');
        controls.add(moveButtons[1]);
        moveButtons[2] = makeMoveButton("Down", 'S');
        controls.add(moveButtons[2]);
        moveButtons[3] = makeMoveButton("Right", 'D');
        controls.add(moveButtons[3]);
        window.add(controls, BorderLayout.SOUTH);

        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    private JButton makeMoveButton(String label, char direction) {
        JButton button = new JButton(label);
        button.addActionListener(event -> move(direction));
        return button;
    }

    private void move(char direction) {
        message.setText(manager.move(direction));
        showMap();
        showScore();

        if (manager.isGameOver()) {
            for (JButton button : moveButtons) {
                button.setEnabled(false);
            }
            if (manager.hasWon()) {
                message.setText("You found the treasure! You win!");
            } else {
                message.setText("Game over. Your health reached zero.");
            }
        }
    }

    private void showMap() {
        for (int row = 0; row < 5; row++) {
            for (int column = 0; column < 5; column++) {
                String tile = "?";
                if (row == player.getRow() && column == player.getColumn()) {
                    tile = "P";
                } else if (map.wasVisited(row, column)) {
                    GameItem item = map.getItem(row, column);
                    tile = item == null ? "." : item.getSymbol();
                }
                mapButtons[row][column].setText(tile);
            }
        }
    }

    private void showScore() {
        score.setText("Health: " + player.getHealth()
                + "     Coins: " + player.getCoins()
                + "     Keys: " + player.getKeys()
                + "     Shield: " + (player.hasShield() ? "Yes" : "No"));
    }
}

// Player keeps track of the things that can change while you play.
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
    public void collectShield() { shield = true; }

    public void heal(int amount) {
        health = Math.min(100, health + amount);
    }

    public void takeDamage(int amount) {
        health = Math.max(0, health - amount);
    }

    public boolean useShield() {
        if (shield) {
            shield = false;
            return true;
        }
        return false;
    }
}

// GameMap stores the items and remembers which squares you have visited.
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

    public boolean wasVisited(int row, int column) {
        return visited[row][column];
    }

    public void markVisited(int row, int column) {
        visited[row][column] = true;
    }

    public GameItem getItem(int row, int column) {
        return items[row][column];
    }

    public void removeItem(int row, int column) {
        items[row][column] = null;
    }
}

// GameItem is the parent type. Each kind of item has its own action.
abstract class GameItem {
    private final String symbol;

    public GameItem(String symbol) { this.symbol = symbol; }
    public String getSymbol() { return symbol; }
    public abstract String interact(Player player);
}

class Coin extends GameItem {
    public Coin() { super("C"); }
    public String interact(Player player) {
        player.addCoins(10);
        return "You found a coin! +10 coins.";
    }
}

class Snake extends GameItem {
    public Snake() { super("S"); }
    public String interact(Player player) {
        if (player.useShield()) {
            return "A snake attacked, but your shield blocked it!";
        }
        player.takeDamage(20);
        return "A snake attacked! You lost 20 health.";
    }
}

class Trap extends GameItem {
    public Trap() { super("T"); }
    public String interact(Player player) {
        player.takeDamage(10);
        return "You stepped on a trap and lost 10 health.";
    }
}

class Key extends GameItem {
    public Key() { super("K"); }
    public String interact(Player player) {
        player.addKey();
        return "You found the treasure key!";
    }
}

class HealthPotion extends GameItem {
    public HealthPotion() { super("H"); }
    public String interact(Player player) {
        player.heal(20);
        return "You found a potion and gained up to 20 health.";
    }
}

class Shield extends GameItem {
    public Shield() { super("D"); }
    public String interact(Player player) {
        player.collectShield();
        return "You found a shield. It blocks one snake attack.";
    }
}

class Clue extends GameItem {
    public Clue() { super("L"); }
    public String interact(Player player) {
        return "Clue: the treasure is in the bottom-right corner.";
    }
}

class Treasure extends GameItem {
    public Treasure() { super("$"); }
    public String interact(Player player) {
        if (player.getKeys() > 0) {
            return "The key unlocked the treasure!";
        }
        return "The treasure is locked. Find the key first.";
    }
}

// GameManager checks moves and decides when the game is finished.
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

        if (direction == 'W') nextRow--;
        else if (direction == 'A') nextColumn--;
        else if (direction == 'S') nextRow++;
        else if (direction == 'D') nextColumn++;

        if (!map.isInside(nextRow, nextColumn)) {
            return "You cannot move outside the map.";
        }

        player.moveTo(nextRow, nextColumn);
        map.markVisited(nextRow, nextColumn);
        GameItem item = map.getItem(nextRow, nextColumn);

        if (item == null) {
            return "This square is empty.";
        }

        String result = item.interact(player);
        if (item instanceof Treasure) {
            if (player.getKeys() > 0) {
                won = true;
                map.removeItem(nextRow, nextColumn);
            }
        } else {
            map.removeItem(nextRow, nextColumn);
        }
        return result;
    }

    public boolean isGameOver() {
        return won || player.getHealth() == 0;
    }

    public boolean hasWon() { return won; }
}

