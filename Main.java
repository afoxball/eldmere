import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * A small Eldmere proof of concept. The map comes from map.txt,
 * and the story moments come from events.txt. Walk with n, s, e,
 * or w. When you step on an event cell, the Event class runs the
 * scene. Type q to quit and write save.txt so you can come back later.
 */
public class Main {
    private GameMap map;
    private Player player;
    private ArrayList<Event> events;
    private boolean over;

    public Main(GameMap map, Player player, ArrayList<Event> events) {
        this.map = map;
        this.player = player;
        this.events = events;
        over = false;
    }

    /** Returns the event at (row, col), or null if that cell has none. */
    public Event eventAt(int row, int col) {
        for (int i = 0; i < events.size(); i++) {
            Event e = events.get(i);
            if (e.getRow() == row && e.getCol() == col) {
                return e;
            }
        }
        return null;
    }

    /** Tries to move by (dRow, dCol) and returns a message about what happened. */
    public String tryMove(int dRow, int dCol) {
        int newRow = player.getRow() + dRow;
        int newCol = player.getCol() + dCol;

        if (!map.inBounds(newRow, newCol)) {
            return "You can't step on this space. That's the edge of the map.";
        }
        if (!map.isWalkable(newRow, newCol)) {
            return "You can't step on this space. It's a wall.";
        }

        player.moveTo(newRow, newCol);
        return "You move to row " + newRow + ", column " + newCol + ".";
    }

    public void printStatus() {
        map.print(player.getRow(), player.getCol());
        System.out.println("Location: row " + player.getRow() + ", col " + player.getCol());
        System.out.println("Gold: " + player.getGold() + "   Health: " + player.getHealth());
        System.out.println("Inventory: " + player.getInventoryList());
    }

    /**
     * Writes save.txt with the player's position, gold, health,
     * inventory, and the names of completed events.
     *
     * Line 1: row
     * Line 2: col
     * Line 3: gold
     * Line 4: health
     * Line 5: inventory items separated by |, or NONE
     * Line 6: completed event names separated by |, or NONE
     */
    public void save(String fileName) throws IOException {
        PrintWriter out = new PrintWriter(fileName);
        out.println(player.getRow());
        out.println(player.getCol());
        out.println(player.getGold());
        out.println(player.getHealth());
        out.println(player.getInventorySave());
        out.println(completedSave());
        out.close();
    }

    private String completedSave() {
        String result = "";
        for (int i = 0; i < events.size(); i++) {
            Event e = events.get(i);
            if (e.isCompleted()) {
                if (result.length() > 0) {
                    result = result + "|";
                }
                result = result + e.getName();
            }
        }
        if (result.length() == 0) {
            return "NONE";
        }
        return result;
    }

    public void play(Scanner in) throws IOException {
        while (!over) {
            printStatus();
            System.out.print("Move (n/s/e/w, q to quit): ");
            System.out.flush();
            String move = in.nextLine().trim().toLowerCase();
            if (move.equals("n")) {
                System.out.println(tryMove(-1, 0));
            } else if (move.equals("s")) {
                System.out.println(tryMove(1, 0));
            } else if (move.equals("e")) {
                System.out.println(tryMove(0, 1));
            } else if (move.equals("w")) {
                System.out.println(tryMove(0, -1));
            } else if (move.equals("q")) {
                save("save.txt");
                System.out.println("You leave the map. Progress saved to save.txt.");
                over = true;
            } else {
                System.out.println("Type n, s, e, w, or q.");
            }

            if (!over) {
                Event e = eventAt(player.getRow(), player.getCol());
                if (e != null) {
                    e.trigger(player, in);
                }
                System.out.println();
            }
        }
    }

    /** Builds a new player at the S cell and turns that cell into open ground. */
    public static Player newPlayer(GameMap map) {
        int startRow = map.findRow("S");
        int startCol = map.findCol("S");
        map.setTile(startRow, startCol, ".");
        return new Player(startRow, startCol);
    }

    /**
     * Reads save.txt and returns a Player with that progress.
     * Also marks matching events as completed.
     */
    public static Player loadSave(String fileName, GameMap map,
                                  ArrayList<Event> events) throws IOException {
        Scanner fileIn = new Scanner(new File(fileName));
        int row = Integer.parseInt(fileIn.nextLine().trim());
        int col = Integer.parseInt(fileIn.nextLine().trim());
        int gold = Integer.parseInt(fileIn.nextLine().trim());
        int health = Integer.parseInt(fileIn.nextLine().trim());
        String invLine = fileIn.nextLine().trim();
        String doneLine = fileIn.nextLine().trim();
        fileIn.close();

        // Clear the start mark so S does not stay on the map after a load.
        int startRow = map.findRow("S");
        int startCol = map.findCol("S");
        if (startRow != -1) {
            map.setTile(startRow, startCol, ".");
        }

        Player p = new Player(row, col);
        p.setGold(gold);
        p.setHealth(health);

        if (!invLine.equals("NONE") && invLine.length() > 0) {
            String[] items = invLine.split("\\|");
            for (int i = 0; i < items.length; i++) {
                p.addItem(items[i]);
            }
        }

        if (!doneLine.equals("NONE") && doneLine.length() > 0) {
            String[] names = doneLine.split("\\|");
            for (int i = 0; i < names.length; i++) {
                for (int j = 0; j < events.size(); j++) {
                    Event e = events.get(j);
                    if (e.getName().equals(names[i])) {
                        e.setCompleted(true);
                    }
                }
            }
        }

        return p;
    }

    public static void main(String[] args) throws IOException {
        GameMap map = new GameMap("map.txt");
        ArrayList<Event> events = Event.loadEvents("events.txt");
        Scanner in = new Scanner(System.in);

        System.out.println("Eldmere: Event Demo");
        System.out.println("Walk with n, s, e, or w. Type q to quit and save.");
        System.out.println("Legend: # wall  . open  H Hassim  R relic  B bridge  @ you");
        System.out.println();

        Player player;
        File saveFile = new File("save.txt");
        if (saveFile.exists()) {
            System.out.print("Load saved game? (y/n): ");
            System.out.flush();
            String ans = in.nextLine().trim().toLowerCase();
            if (ans.equals("y")) {
                player = loadSave("save.txt", map, events);
                System.out.println("Loaded saved game.");
            } else {
                player = newPlayer(map);
                System.out.println("Starting a new game.");
            }
        } else {
            player = newPlayer(map);
        }

        Main game = new Main(map, player, events);
        game.play(in);
    }
}
