import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * One story moment tied to a map cell. When the player steps on
 * (row, col), the game can call trigger to run the scene.
 *
 * Results use a short code:
 *   GOLD:10                 add 10 gold
 *   HEALTH:-5               change health by -5
 *   ITEM:Rope               add Rope to the inventory
 *   NONE                    nothing changes
 */
public class Event {
    private int row;
    private int col;
    private String name;
    private String description;
    private String choiceA;
    private String choiceB;
    private String resultA;
    private String resultB;
    private boolean completed;

    public Event(int row, int col, String name, String description,
                 String choiceA, String choiceB, String resultA, String resultB) {
        this.row = row;
        this.col = col;
        this.name = name;
        this.description = description;
        this.choiceA = choiceA;
        this.choiceB = choiceB;
        this.resultA = resultA;
        this.resultB = resultB;
        completed = false;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public String getName() {
        return name;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean value) {
        completed = value;
    }

    /**
     * Runs this event. If it is already done, prints a short message
     * and returns. Otherwise prints the description, asks for a choice,
     * applies the result, and marks the event completed.
     */
    public void trigger(Player p, Scanner in) {
        if (completed) {
            System.out.println("You have already been here. " + name + " has nothing new for you.");
            return;
        }

        System.out.println();
        System.out.println("--- " + name + " ---");
        System.out.println(description);
        System.out.println("  1. " + choiceA);
        System.out.println("  2. " + choiceB);
        System.out.print("Choose 1 or 2: ");
        System.out.flush();

        String pick = in.nextLine().trim();
        while (!pick.equals("1") && !pick.equals("2")) {
            System.out.print("Please type 1 or 2: ");
            System.out.flush();
            pick = in.nextLine().trim();
        }

        if (pick.equals("1")) {
            System.out.println("You chose: " + choiceA);
            applyResult(p, resultA);
        } else {
            System.out.println("You chose: " + choiceB);
            applyResult(p, resultB);
        }
        completed = true;
    }

    /** Changes gold, health, or inventory based on a result code like GOLD:10. */
    public void applyResult(Player p, String result) {
        if (result.equals("NONE")) {
            System.out.println("Nothing changes.");
            return;
        }

        int colon = result.indexOf(":");
        if (colon == -1) {
            System.out.println("Nothing changes.");
            return;
        }

        String kind = result.substring(0, colon);
        String value = result.substring(colon + 1);

        if (kind.equals("GOLD")) {
            int amount = Integer.parseInt(value);
            p.addGold(amount);
            System.out.println("Gold " + signed(amount) + ". Gold: " + p.getGold());
        } else if (kind.equals("HEALTH")) {
            int amount = Integer.parseInt(value);
            p.addHealth(amount);
            System.out.println("Health " + signed(amount) + ". Health: " + p.getHealth());
        } else if (kind.equals("ITEM")) {
            p.addItem(value);
            System.out.println("You got " + value + ".");
        } else {
            System.out.println("Nothing changes.");
        }
    }

    /** Formats a number with a + sign when it is positive, like +10 or -5. */
    private String signed(int amount) {
        if (amount >= 0) {
            return "+" + amount;
        }
        return "" + amount;
    }

    /**
     * Reads events.txt. Each data line has 8 fields separated by |.
     * Lines that are empty or start with # are skipped.
     * split needs \| because | is a special character in split.
     */
    public static ArrayList<Event> loadEvents(String fileName) throws IOException {
        ArrayList<Event> events = new ArrayList<Event>();
        Scanner fileIn = new Scanner(new File(fileName));
        while (fileIn.hasNextLine()) {
            String line = fileIn.nextLine().trim();
            if (line.length() == 0 || line.substring(0, 1).equals("#")) {
                continue;
            }
            String[] parts = line.split("\\|");
            if (parts.length < 8) {
                System.out.println("Skipping a short line in " + fileName + ": " + line);
                continue;
            }
            int row = Integer.parseInt(parts[0]);
            int col = Integer.parseInt(parts[1]);
            Event e = new Event(row, col, parts[2], parts[3],
                                parts[4], parts[5], parts[6], parts[7]);
            events.add(e);
        }
        fileIn.close();
        return events;
    }
}
