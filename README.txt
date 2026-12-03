Eldmere Event Demo
==================

This is a small proof of concept for the next step after the console
map tutorial. Students still use a String[][] map, n/s/e/w/q moves,
and tryMove messages. What is new is an Event class that runs a short
scene when the player steps on certain cells, plus a save file so
progress can be loaded later.

What the program does
---------------------
1. Reads map.txt into a String[][] (8 rows by 10 columns).
2. Reads events.txt into an ArrayList of Event objects.
3. Lets the player walk with n, s, e, or w.
4. After each move, prints the map with @ at the current cell, plus
   Location: row X, col Y, gold, health, and inventory.
5. If the player lands on an event cell, Event.trigger prints a
   description, asks for choice 1 or 2, applies a result, and marks
   the event completed. A later visit prints a short "already done"
   message.
6. Type q to quit. The program writes save.txt with the player's
   position, gold, health, inventory, and which events are done.
7. On the next run, if save.txt is already there, the program asks
   Load saved game? (y/n) and can restore everything.

How to run on CodeHS
--------------------
Create a new Java program and add these files with these exact names:

   Main.java
   GameMap.java
   Player.java
   Event.java
   map.txt
   events.txt

Paste the matching contents into each file. Then run Main.

If you test this on your own computer instead:

   javac --release 8 GameMap.java Player.java Event.java Main.java
   java Main

The map
-------
##########
#S....H..#
#.##..#..#
#.#...#R.#
#...#....#
#........#
#.......B#
##########

Legend: S start, . open, # wall, H Hassim's well, R relic, B broken bridge.
The start cell is row 1, column 1. Hassim is at row 1, column 6.
The relic is at row 3, column 7. The broken bridge is at row 6, column 8.

events.txt format
-----------------
One event per line, eight fields separated by | :

   row|col|name|description|choiceA|choiceB|resultA|resultB

Do not put a | character inside the text itself. Lines that are empty
or start with # are skipped.

Result codes:
   GOLD:10                  add 10 gold
   HEALTH:-5                change health by -5
   ITEM:Rope                add Rope to the inventory
   NONE                     nothing changes

The three sample events
-----------------------
Hassim's Well (1, 6)
   1. Listen to his story        GOLD:10
   2. Take the rope he offers    ITEM:Rope

Relic of the Spring (3, 7)
   1. Pick up the relic          ITEM:Relic of the Spring
   2. Leave it alone             NONE

Broken Bridge (6, 8)
   1. Step carefully across      HEALTH:-5
   2. Search the bank            GOLD:5

Both choices mark the event completed, even "Leave it alone." That is
a design choice you can change later if you want the player to come
back and pick the relic up on a second visit.

save.txt format
---------------
Line 1: row
Line 2: col
Line 3: gold
Line 4: health
Line 5: inventory items separated by |, or NONE
Line 6: completed event names separated by |, or NONE

CodeHS note about save.txt
--------------------------
On CodeHS, a file the program writes (save.txt) works while the
program runs, including on the next run in the same session. It will
not show up in the editor file tree on the left. That is expected.
Uploaded files such as map.txt and events.txt do appear in the tree.

Classes at a glance
-------------------
GameMap   loads the 2D array, isWalkable, and prints the map with @
Player    row, col, gold, health, and an ArrayList inventory
Event     one story moment: location, two choices, trigger, completed
Main      tryMove, the command loop, save, and load
