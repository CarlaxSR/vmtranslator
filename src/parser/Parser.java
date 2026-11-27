package parser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class Parser {
    private final List<Command> commands = new ArrayList<>();
    private int index = -1;
    private Command current;

    public Parser(File inputFile) throws IOException {
        for (String line : Files.readAllLines(inputFile.toPath())) {
            String clean = line.split("//", 2)[0].trim();
            if (!clean.isEmpty()) {
                commands.add(parseLine(clean));
            }
        }
    }

    private Command parseLine(String line) {
        String[] tokens = line.split("\\s+");
        String cmd = tokens[0];

        return switch (cmd) {
            case "push" -> new Command(line, CommandType.C_PUSH, tokens[1], Integer.parseInt(tokens[2]));
            case "pop"  -> new Command(line, CommandType.C_POP, tokens[1], Integer.parseInt(tokens[2]));
            case "label"    -> new Command(line, CommandType.C_LABEL, tokens[1], -1);
            case "goto"     -> new Command(line, CommandType.C_GOTO, tokens[1], -1);
            case "if-goto"  -> new Command(line, CommandType.C_IF, tokens[1], -1);
            case "function" -> new Command(line, CommandType.C_FUNCTION, tokens[1], Integer.parseInt(tokens[2]));
            case "call"     -> new Command(line, CommandType.C_CALL, tokens[1], Integer.parseInt(tokens[2]));
            case "return"   -> new Command(line, CommandType.C_RETURN, "", -1);
            default     -> new Command(line, CommandType.C_ARITHMETIC, cmd, -1);
        };
    }

    public boolean hasMoreCommands() { return index + 1 < commands.size(); }

    public void advance() {
        index++;
        current = commands.get(index);
    }

    public CommandType commandType() { return current.type(); }
    public String arg1()             { return current.arg1(); }
    public int arg2()                { return current.arg2(); }
    public String rawCommand()       { return current.raw(); }
}