import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * GameMap holds the world as a 2D array of one-character Strings.
 * Each line in map.txt is one row, and each character is one cell.
 *
 * Legend:
 *   S  start
 *   .  open ground
 *   #  wall
 *   H  Hassim's well
 *   R  relic
 *   B  broken bridge
 */
public class GameMap {
    private String[][] tiles;

    public GameMap(String[][] tiles) {
        this.tiles = tiles;
    }

    /** Loads the map from a text file. Each line is one row, one character per cell. */
    public GameMap(String fileName) throws IOException {
        ArrayList<String> lines = new ArrayList<String>();
        Scanner fileIn = new Scanner(new File(fileName));
        while (fileIn.hasNextLine()) {
            String line = fileIn.nextLine();
            if (line.length() > 0) {
                lines.add(line);
            }
        }
        fileIn.close();

        int rows = lines.size();
        int cols = lines.get(0).length();
        tiles = new String[rows][cols];
        for (int r = 0; r < rows; r++) {
            String line = lines.get(r);
            for (int c = 0; c < cols; c++) {
                tiles[r][c] = line.substring(c, c + 1);
            }
        }
    }

    public int getRows() {
        return tiles.length;
    }

    public int getCols() {
        return tiles[0].length;
    }

    public boolean inBounds(int r, int c) {
        return r >= 0 && r < tiles.length && c >= 0 && c < tiles[0].length;
    }

    public String getTile(int r, int c) {
        return tiles[r][c];
    }

    public void setTile(int r, int c, String symbol) {
        tiles[r][c] = symbol;
    }

    /** True if the player may stand on this cell. Walls and off-map cells are blocked. */
    public boolean isWalkable(int r, int c) {
        if (!inBounds(r, c)) {
            return false;
        }
        return !tiles[r][c].equals("#");
    }

    /** Returns the row of the first cell that matches symbol, or -1. */
    public int findRow(String symbol) {
        for (int r = 0; r < tiles.length; r++) {
            for (int c = 0; c < tiles[r].length; c++) {
                if (tiles[r][c].equals(symbol)) {
                    return r;
                }
            }
        }
        return -1;
    }

    /** Returns the column of the first cell that matches symbol, or -1. */
    public int findCol(String symbol) {
        for (int r = 0; r < tiles.length; r++) {
            for (int c = 0; c < tiles[r].length; c++) {
                if (tiles[r][c].equals(symbol)) {
                    return c;
                }
            }
        }
        return -1;
    }

    /** Prints the map with @ at the player's position. */
    public void print(int playerRow, int playerCol) {
        for (int r = 0; r < tiles.length; r++) {
            for (int c = 0; c < tiles[r].length; c++) {
                if (r == playerRow && c == playerCol) {
                    System.out.print("@ ");
                } else {
                    System.out.print(tiles[r][c] + " ");
                }
            }
            System.out.println();
        }
    }
}
