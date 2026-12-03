import java.util.ArrayList;

/** The player's position, gold, health, and inventory. */
public class Player {
    private int row;
    private int col;
    private int gold;
    private int health;
    private ArrayList<String> inventory;

    public Player(int row, int col) {
        this.row = row;
        this.col = col;
        gold = 0;
        health = 20;
        inventory = new ArrayList<String>();
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public int getGold() {
        return gold;
    }

    public int getHealth() {
        return health;
    }

    public ArrayList<String> getInventory() {
        return inventory;
    }

    public void moveTo(int newRow, int newCol) {
        row = newRow;
        col = newCol;
    }

    public void addGold(int amount) {
        gold = gold + amount;
    }

    public void setGold(int amount) {
        gold = amount;
    }

    public void addHealth(int amount) {
        health = health + amount;
    }

    public void setHealth(int amount) {
        health = amount;
    }

    public void addItem(String item) {
        inventory.add(item);
    }

    public boolean hasItem(String item) {
        return inventory.contains(item);
    }

    /** Returns a comma-separated list, or "none" if the pack is empty. */
    public String getInventoryList() {
        if (inventory.size() == 0) {
            return "none";
        }
        String result = inventory.get(0);
        for (int i = 1; i < inventory.size(); i++) {
            result = result + ", " + inventory.get(i);
        }
        return result;
    }

    /** Returns items joined with | for saving, or NONE if empty. */
    public String getInventorySave() {
        if (inventory.size() == 0) {
            return "NONE";
        }
        String result = inventory.get(0);
        for (int i = 1; i < inventory.size(); i++) {
            result = result + "|" + inventory.get(i);
        }
        return result;
    }
}
