import java.util.*;

public class Game {

    private Parser parser;
    private Room currentRoom;
    private List<String> inventory;
    private Set<String> fragmentsFound;
    private boolean echoFreed = false;

    public Game() {
        createDreamWorld();
        parser = new Parser();
        inventory = new ArrayList<>();
        fragmentsFound = new HashSet<>();
    }

    private void createDreamWorld() {
        Room starlitGate = new Room("at the Starlit Gate, where lanterns whisper names you once forgot");
        Room crystalForest = new Room("inside the Crystal Forest, trees hum like distant lullabies");
        Room moonLibrary = new Room("in the Moonlit Library, books float and murmur secrets");
        Room mirroredHall = new Room("in the Hall of Mirrors — reflections show choices not taken");
        Room twilightPlaza = new Room("on the Twilight Plaza, a fountain sprinkles time like rain");
        Room heartSanctum = new Room("within the Heart Sanctum — the place of your lost memory");

        starlitGate.setExit("north", crystalForest);
        starlitGate.setExit("east", moonLibrary);
        starlitGate.setExit("south", twilightPlaza);

        crystalForest.setExit("south", starlitGate);
        crystalForest.setExit("east", mirroredHall);

        moonLibrary.setExit("west", starlitGate);
        moonLibrary.setExit("north", mirroredHall);

        mirroredHall.setExit("west", crystalForest);
        mirroredHall.setExit("south", moonLibrary);
        mirroredHall.setExit("north", heartSanctum);

        twilightPlaza.setExit("north", starlitGate);
        twilightPlaza.setExit("east", heartSanctum); // alternate approach but it's locked initially

        heartSanctum.setExit("south", mirroredHall);
        heartSanctum.setExit("west", twilightPlaza);

        // Lock the path to the Heart Sanctum until you assemble the Memory Seal or use the key
        mirroredHall.setLocked("north", true);
        twilightPlaza.setLocked("east", true);

        // Items placed in rooms
        crystalForest.addItem("glimmer-fragment");  // fragment 1
        moonLibrary.addItem("inked-fragment");      // fragment 2
        mirroredHall.addItem("silver-key");        // a key that helps with a puzzle (but may need a riddle to be taken)

        // Add small clues / items
        starlitGate.addItem("paper-star");         // decorative clue
        twilightPlaza.addItem("memory-seal");      // appears but requires fragments to activate

        // NPCs
        moonLibrary.addNpc("librarian-echo", "a faint echo that keeps shelving memories; it seems distracted.");
        twilightPlaza.addNpc("weeping-echo", "a curled echo hunched on the bench, humming a half-song.");

        currentRoom = starlitGate;
    }

    public void play() {
        printWelcome();

        boolean finished = false;
        while (!finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("\n(You drift back into waking. The dream lingers.)");
    }

    private void printWelcome() {
        System.out.println("========================================");
        System.out.println("   ✦ THE DREAMWALKER'S JOURNEY ✦");
        System.out.println("========================================");
        System.out.println("You are a Dreamwalker. In the deep of sleep your memory fractured.");
        System.out.println("Collect the three memory fragments and decide what to restore.\n");
        System.out.println(currentRoom.getLongDescription());
        System.out.println("Type 'help' for a detailed guide.");
    }

    private boolean processCommand(Command command) {
        if (command.isUnknown()) {
            System.out.println("The dream doesn't understand that word. Try 'help'.");
            return false;
        }

        String cmd = command.getCommandWord();

        switch (cmd) {
            case "help":
                printHelp();
                break;
            case "look":
                System.out.println(currentRoom.getLongDescription());
                break;
            case "map":
                printMap();
                break;
            case "go":
                goRoom(command);
                break;
            case "take":
                takeItem(command);
                break;
            case "inventory":
                showInventory();
                break;
            case "use":
                useItem(command);
                break;
            case "examine":
                examine(command);
                break;
            case "talk":
                talk(command);
                break;
            case "quest":
                showQuest();
                break;
            case "listen":
                listen();
                break;
            case "wait":
                System.out.println("You wait. Dreams rearrange themselves slightly...");
                break;
            case "drop":
                dropItem(command);
                break;
            case "quit":
                System.out.println("You choose to leave the dream for now.");
                return true;
            default:
                System.out.println("That command is recognized but unimplemented. (Try 'help')");
        }
        return false;
    }

    private void printHelp() {
        System.out.println("\n---- HELP: How to play ----");
        System.out.println("Your aim: find the 3 memory fragments and enter the Heart Sanctum to restore your memory.");
        System.out.println("Commands (examples):");
        System.out.println("  go <direction>        e.g. 'go north' — move between places.");
        System.out.println("  look                  — re-describe your current place.");
        System.out.println("  map                   — show a small map of explored areas.");
        System.out.println("  examine <thing>       — look closely at an item or feature. 'examine tree'");
        System.out.println("  take <item>           — pick up an item. 'take silver-key'");
        System.out.println("  use <item>            — use an item from your inventory. 'use memory-seal' or 'use silver-key'");
        System.out.println("  inventory             — list items you carry.");
        System.out.println("  talk <npc>            — talk to an echo. 'talk librarian-echo'");
        System.out.println("  quest                 — check progress on your quest.");
        System.out.println("  listen                — listen to ambient hints and whispers.");
        System.out.println("  drop <item>           — drop an item from inventory into the room.");
        System.out.println("  quit                  — exit the game.\n");

        System.out.println("Tips & Hints:");
        System.out.println("  • Use 'examine' on interesting things (trees, fountain, mirror).");
        System.out.println("  • Some exits are locked — find keys or assemble fragments.");
        System.out.println("  • Talking to echoes can reveal riddles or triggers.");
        System.out.println("  • There are multiple endings depending on which memory you restore.");
        System.out.println("---------------------------\n");
    }

    private void printMap() {
        System.out.println("\nMini-map (approximate):");
        System.out.println("    [Crystal Forest]");
        System.out.println("          |");
        System.out.println("[Moonlit Library] - [Starlit Gate] - [Twilight Plaza]");
        System.out.println("                     |");
        System.out.println("                 [Hall of Mirrors]");
        System.out.println("                     | (locked -> Heart Sanctum)");
        System.out.println("                 [Heart Sanctum]");
        System.out.println("(locked exits are indicated in room descriptions)\n");
    }

    private void goRoom(Command command) {
        if (!command.hasSecondWord()) {
            System.out.println("Go where? (north, south, east, west)");
            return;
        }
        String direction = command.getSecondWord();
        Room next = currentRoom.getExit(direction);
        if (next == null) {
            System.out.println("No path forms that way.");
            return;
        }
        if (currentRoom.isLocked(direction)) {
            System.out.println("A barrier of soft memory mist blocks that exit. It feels locked.");
            return;
        }
        // If the target is Heart Sanctum, check conditions
        if (next.getShortDescription().contains("Heart Sanctum")) {
            if (fragmentsFound.size() < 3) {
                System.out.println("The door to the Heart Sanctum shimmers faintly; your memory whispers you are not yet whole.");
                System.out.println("You feel compelled to collect all fragments first.");
                return;
            } else {
                // Unlock automatically if fragments collected
                currentRoom.setLocked(direction, false);
            }
        }
        currentRoom = next;
        System.out.println(currentRoom.getLongDescription());

        // Room-specific triggers
        roomTriggers();
    }

    private void roomTriggers() {
        String desc = currentRoom.getShortDescription().toLowerCase();

        // If entering Moonlit Library and librarian exists, it may give clue
        if (currentRoom.getShortDescription().toLowerCase().contains("moonlit library")) {
            if (currentRoom.hasNpc("librarian-echo")) {
                System.out.println("A librarian-echo hums: 'Seek the lines that do not finish… they hold a shard.'");
            }
        }

        if (currentRoom.getShortDescription().toLowerCase().contains("hall of mirrors")) {
            System.out.println("Your reflection lingers longer than it should. A riddle waits if you 'talk mirror'.");
        }

        // If in Heart Sanctum and fragments found -> ending
        if (currentRoom.getShortDescription().contains("Heart Sanctum")) {
            enterHeartSanctum();
        }
    }

    private void takeItem(Command command) {
        if (!command.hasSecondWord()) {
            System.out.println("Take what?");
            return;
        }
        String item = command.getSecondWord().toLowerCase();
        if (currentRoom.hasItem(item)) {
            // Special: some items require conditions
            if (item.equals("silver-key") && currentRoom.getShortDescription().toLowerCase().contains("hall of mirrors")) {
                System.out.println("You reach for the silver-key, but the reflection whispers: 'Prove your patience.' Try 'wait' then 'take silver-key'.");
                // allow taking after waiting - but we don't track time. Simpler: you can take but it's guarded; leave hint only.
            }
            currentRoom.removeItem(item);
            inventory.add(item);
            System.out.println("You take the " + item + ".");
            // If it's a fragment, register it
            if (item.endsWith("fragment")) {
                fragmentsFound.add(item);
                System.out.println("A warm memory twinges — fragments found: " + fragmentsFound.size() + "/3.");
                // Unlock something if we have particular combos
                checkFragmentCombos();
            }
        } else {
            System.out.println("There is no '" + item + "' here.");
        }
    }

    private void showInventory() {
        if (inventory.isEmpty()) {
            System.out.println("You carry nothing but a faint aftertaste of starlight.");
        } else {
            System.out.println("You are carrying: " + String.join(", ", inventory));
        }
    }

    private void useItem(Command command) {
        if (!command.hasSecondWord()) {
            System.out.println("Use what?");
            return;
        }
        String item = command.getSecondWord().toLowerCase();

        if (!inventory.contains(item)) {
            System.out.println("You don't have a " + item + ".");
            return;
        }

        switch (item) {
            case "memory-seal":
                if (fragmentsFound.size() == 3) {
                    System.out.println("You place the fragments into the Memory Seal. They sing and a gateway opens.");
                    // unlock both paths to heart sanctum
                    // find the rooms holding the connections and unlock them
                    // For simplicity: unlock mirroredHall->north and twilightPlaza->east (they exist from creation)
                    // We'll search neighbors from currentRoom map - simpler: call helper to unlock known rooms
                    unlockPathToSanctum();
                    inventory.remove(item);
                } else {
                    System.out.println("The Memory Seal trembles. It wants the three fragments to complete its pattern.");
                }
                break;
            case "silver-key":
                // check if any adjacent exit is locked and unlock it
                boolean used = unlockAdjacentLockedExit();
                if (used) {
                    System.out.println("The silver-key turns with a note of wind. A locked passage unlocks.");
                    inventory.remove(item);
                } else {
                    System.out.println("You try the silver-key, but nothing here fits its teeth.");
                }
                break;
            default:
                System.out.println("You try to use the " + item + ", but nothing obvious happens.");
        }
    }

    private boolean unlockAdjacentLockedExit() {
        // try to unlock any locked exit in current room
        for (String dir : Arrays.asList("north", "south", "east", "west")) {
            Room next = currentRoom.getExit(dir);
            if (next != null && currentRoom.isLocked(dir)) {
                currentRoom.setLocked(dir, false);
                return true;
            }
        }
        return false;
    }

    private void unlockPathToSanctum() {
        // Attempt to find the mirroredHall and twilightPlaza via the map (we have references from creation scope omitted)
        // As we don't keep a global registry, we'll assume the player used the seal in an appropriate area.
        // For this code: if current room has path "north" to heart sanctum -> unlock it; otherwise attempt all exits of room.
        for (String dir : Arrays.asList("north", "east", "south", "west")) {
            Room nxt = currentRoom.getExit(dir);
            if (nxt != null && nxt.getShortDescription().contains("Heart Sanctum")) {
                currentRoom.setLocked(dir, false);
                return;
            }
        }
        // Additionally, try unlocking any locked exits you see in current room (best-effort)
        for (String dir : Arrays.asList("north", "east", "south", "west")) {
            if (currentRoom.isLocked(dir)) currentRoom.setLocked(dir, false);
        }
    }

    private void examine(Command command) {
        if (!command.hasSecondWord()) {
            System.out.println("Examine what?");
            return;
        }
        String target = command.getSecondWord().toLowerCase();

        // Check room features (tree, fountain, mirror)
        if (target.contains("tree") && currentRoom.getShortDescription().toLowerCase().contains("crystal forest")) {
            System.out.println("You examine the crystalline tree. Its bark hums; a small shard glows between branches.");
            if (currentRoom.hasItem("glimmer-fragment")) {
                System.out.println("You can take the glimmer-fragment.");
            }
        } else if (target.contains("book") && currentRoom.getShortDescription().toLowerCase().contains("moonlit library")) {
            System.out.println("A book opens to a line that never finishes — and a page folds into a fragment-shaped slip.");
            if (currentRoom.hasItem("inked-fragment")) {
                System.out.println("You can 'take inked-fragment'.");
            }
        } else if (target.contains("fountain") && currentRoom.getShortDescription().toLowerCase().contains("twilight plaza")) {
            System.out.println("The fountain falls upward. If you dip the Memory Seal into it while complete, it will awaken.");
        } else if (target.contains("mirror") && currentRoom.getShortDescription().toLowerCase().contains("hall of mirrors")) {
            System.out.println("Your reflection whispers back a riddle: 'I keep what you lose when you look away. Name it.' (try 'talk mirror' or 'talk weeping-echo')");
        } else {
            // Check items and npcs
            if (currentRoom.hasItem(target)) {
                System.out.println("It's a " + target + ". You can 'take " + target + "'.");
            } else if (currentRoom.hasNpc(target)) {
                System.out.println(currentRoom.getNpcDescription(target));
            } else {
                System.out.println("Examination yields nothing obvious.");
            }
        }
    }

    private void talk(Command command) {
        if (!command.hasSecondWord()) {
            System.out.println("Talk to whom?");
            return;
        }
        String who = command.getSecondWord().toLowerCase();

        // Mirror special case
        if (who.equals("mirror") && currentRoom.getShortDescription().toLowerCase().contains("hall of mirrors")) {
            // Riddle interaction: if player has silver-key they can calm the mirror and get fragment
            if (inventory.contains("silver-key") || fragmentsFound.contains("silver-key")) {
                if (!fragmentsFound.contains("mirror-fragment")) {
                    System.out.println("Your reflection smiles and hands you a fragment of a mirrored memory.");
                    fragmentsFound.add("mirror-fragment");
                    System.out.println("Fragments: " + fragmentsFound.size() + "/3");
                } else {
                    System.out.println("The mirror only repeats old gestures now.");
                }
            } else {
                System.out.println("The mirror's lips form a question but you find no answer. Perhaps a key or patience will help.");
            }
            return;
        }

        // NPC in room?
        if (currentRoom.hasNpc(who)) {
            String desc = currentRoom.getNpcDescription(who);
            System.out.println(who + " says: \"" + generateNpcReply(who) + "\"");
            // Some NPC interactions give items or clues
            if (who.equals("librarian-echo")) {
                if (!inventory.contains("inked-fragment") && currentRoom.hasItem("inked-fragment")) {
                    System.out.println("The librarian-echo gestures to a floating page and gives you permission to take it.");
                } else {
                    System.out.println("The librarian-echo hums a stanza: 'Bind the parts and the heart will find its song.'");
                }
            } else if (who.equals("weeping-echo")) {
                // This NPC may give the Memory Seal if conditions met
                if (!inventory.contains("memory-seal") && currentRoom.hasItem("memory-seal")) {
                    System.out.println("You comfort the weeping-echo. It fades and leaves behind a Memory-Seal.");
                }
            }
        } else {
            System.out.println("No one by that name seems present.");
        }
    }

    private String generateNpcReply(String who) {
        if (who.contains("librarian")) {
            return "Memories are like books — some pages torn, some inked, all waiting.";
        } else if (who.contains("weeping")) {
            return "I remember rain... but not the face that loved it.";
        } else {
            return "A hollow echo answers with a sigh.";
        }
    }

    private void showQuest() {
        System.out.println("\n--- QUEST LOG ---");
        System.out.println("Goal: Gather 3 memory fragments (collect them and use the Memory Seal).");
        System.out.println("Fragments found: " + fragmentsFound.size() + "/3");
        if (!fragmentsFound.isEmpty()) {
            System.out.println("You have: " + String.join(", ", fragmentsFound));
        }
        System.out.println("Hints:");
        System.out.println(" • Crystal Forest hides a glimmer-fragment (examine tree).");
        System.out.println(" • Moonlit Library hides an inked-fragment (inspect books).");
        System.out.println(" • Hall of Mirrors hides a mirrored fragment (talk mirror after you gain the silver-key).");
        System.out.println("-----------------\n");
    }

    private void listen() {
        System.out.println("You close your eyes and listen:");
        // atmospheric hints depending on location
        String loc = currentRoom.getShortDescription().toLowerCase();
        if (loc.contains("starlit")) {
            System.out.println("Lantern whispers: 'Seek the books; they fold truth in ink.'");
        } else if (loc.contains("crystal")) {
            System.out.println("A treetop hums and a shard answers with a melody.");
        } else if (loc.contains("library")) {
            System.out.println("Pages turn themselves to reveal missing lines.");
        } else if (loc.contains("mirrors")) {
            System.out.println("A hundred reflections murmur: 'Who will you be when you remember?'");
        } else if (loc.contains("twilight")) {
            System.out.println("The fountain's droplets sound like names.");
        } else {
            System.out.println("Only your breathing returns as reply.");
        }
    }

    private void dropItem(Command command) {
        if (!command.hasSecondWord()) {
            System.out.println("Drop what?");
            return;
        }
        String item = command.getSecondWord();
        if (inventory.remove(item)) {
            currentRoom.addItem(item);
            System.out.println("You drop the " + item + " here.");
        } else {
            System.out.println("You don't have " + item + " to drop.");
        }
    }

    private void checkFragmentCombos() {
        // If two fragments found and memory-seal exists in twilight plaza, hint
        if (fragmentsFound.size() == 2) {
            System.out.println("Two fragments hum in your pocket. They fit like two halves of a lullaby.");
        } else if (fragmentsFound.size() == 3) {
            System.out.println("The fragments thrums together. You feel a Memory Seal might awaken.");
            // optionally reveal memory-seal in Twilight Plaza
            // find a way for player to reach it — for simplicity we add it to inventory if near twilight
            if (currentRoom.getShortDescription().toLowerCase().contains("twilight plaza") && currentRoom.hasItem("memory-seal")) {
                System.out.println("The Memory-Seal here warms at your touch. You can 'take memory-seal' and 'use memory-seal'.");
            }
        }
    }

    private void enterHeartSanctum() {
        System.out.println("\nA hush like folded paper falls as you step into the Heart Sanctum.");
        if (fragmentsFound.size() < 3) {
            System.out.println("You are not whole. The sanctum offers a blurred recollection and fades. (Incomplete ending)");
            System.out.println("Ending: You awaken with only a feeling of something missing.");
        } else {
            System.out.println("Fragments glow and swirl, returning to form a single warm memory in the seal.");
            // Give the player choice of what to restore — simple branch based on presence of a 'paper-star' or similar
            System.out.println("As the memory coalesces, you sense choices: restore 'love', 'truth', or 'adventure'. Choose wisely.");
            System.out.print("> ");
            Scanner sc = new Scanner(System.in);
            String choice = sc.nextLine().trim().toLowerCase();
            switch (choice) {
                case "love":
                    System.out.println("\nYou restore 'love'. Warmth floods the room — faces of the past return like sunlight.");
                    System.out.println("Ending: The Dreamwalker recalls a lost bond and wakes smiling. (Good ending)");
                    break;
                case "truth":
                    System.out.println("\nYou restore 'truth'. A clear picture forms of events you had blurred.");
                    System.out.println("Ending: Hard but honest memories return; you wake changed and ready to act. (Ambitious ending)");
                    break;
                case "adventure":
                    System.out.println("\nYou restore 'adventure'. The memory is of a journey yet unfinished.");
                    System.out.println("Ending: You wake restless, eager to chase the horizon — the world becomes a map. (Adventurous ending)");
                    break;
                default:
                    System.out.println("\nYou hesitate. The fragments settle into a soft, peaceful void.");
                    System.out.println("Ending: Partial recall — you wake unsure, but with a bittersweet peace. (Neutral ending)");
            }
        }
        // End the game after the sanctum
        System.exit(0);
    }

    public static void main(String[] args) {
        Game game = new Game();
        game.play();
    }
}
