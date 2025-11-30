import java.util.*;

public class Room {
    private String description;
    private Map<String, Room> exits;
    private List<String> items;          // items present in the room
    private Map<String, String> npcs;    // NPC name -> short description
    private Map<String, Boolean> lockedExits; // direction -> locked?

    public Room(String description) {
        this.description = description;
        this.exits = new HashMap<>();
        this.items = new ArrayList<>();
        this.npcs = new HashMap<>();
        this.lockedExits = new HashMap<>();
    }

    // Basic exits
    public void setExit(String direction, Room neighbor) {
        exits.put(direction, neighbor);
        lockedExits.putIfAbsent(direction, false);
    }

    // Lock/unlock an exit
    public void setLocked(String direction, boolean locked) {
        if (exits.containsKey(direction)) {
            lockedExits.put(direction, locked);
        }
    }

    public boolean isLocked(String direction) {
        return lockedExits.getOrDefault(direction, false);
    }

    public Room getExit(String direction) {
        return exits.get(direction);
    }

    // Items
    public void addItem(String item) {
        items.add(item);
    }

    public boolean hasItem(String item) {
        return items.contains(item);
    }

    public boolean removeItem(String item) {
        return items.remove(item);
    }

    public List<String> getItems() {
        return Collections.unmodifiableList(items);
    }

    // NPCs
    public void addNpc(String name, String description) {
        npcs.put(name.toLowerCase(), description);
    }

    public boolean hasNpc(String name) {
        return npcs.containsKey(name.toLowerCase());
    }

    public String getNpcDescription(String name) {
        return npcs.get(name.toLowerCase());
    }

    public Set<String> getNpcNames() {
        return new HashSet<>(npcs.keySet());
    }

    // Descriptions
    public String getShortDescription() {
        return description;
    }

    public String getLongDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append("You are ").append(description).append("\n");
        sb.append(getExitString()).append("\n");
        if (!items.isEmpty()) {
            sb.append("You notice here: ").append(String.join(", ", items)).append("\n");
        }
        if (!npcs.isEmpty()) {
            sb.append("Presence: ").append(String.join(", ", npcs.keySet())).append("\n");
        }
        return sb.toString();
    }

    private String getExitString() {
        StringBuilder sb = new StringBuilder("Exits: ");
        for (String dir : exits.keySet()) {
            sb.append(dir);
            if (isLocked(dir)) sb.append("(locked)");
            sb.append(" ");
        }
        return sb.toString();
    }
}
