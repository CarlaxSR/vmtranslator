package parser;

public record Command(String raw, CommandType type, String arg1, int arg2) {}