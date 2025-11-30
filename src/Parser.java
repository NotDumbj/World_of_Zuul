import java.util.Scanner;

public class Parser {
    private CommandWords commands;
    private Scanner reader;

    public Parser() {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }

    public Command getCommand() {
        System.out.print("\n> ");
        String inputLine = reader.nextLine().trim().toLowerCase();

        if (inputLine.length() == 0) {
            return new Command(null, null);
        }

        String word1 = null;
        String word2 = null;

        String[] words = inputLine.split("\\s+", 2);
        word1 = words[0];
        if (words.length > 1) word2 = words[1];

        if (!commands.isCommand(word1)) {
            return new Command(null, word2);
        }
        return new Command(word1, word2);
    }

    public String showCommands() {
        return commands.getCommandList();
    }
}
