import java.util.*;

public class CommandWords {
    private final Set<String> validCommands = new HashSet<>(Arrays.asList(
            "go","look","help","quit","take","inventory","use","talk","examine","map","quest","listen","wait","drop"
    ));

    public boolean isCommand(String aString) {
        if (aString == null) return false;
        return validCommands.contains(aString);
    }

    public String getCommandList() {
        List<String> sorted = new ArrayList<>(validCommands);
        Collections.sort(sorted);
        return String.join(" ", sorted);
    }
}
