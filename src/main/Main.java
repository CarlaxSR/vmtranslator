package main;

import codewriter.CodeWriter;
import java.io.File;
import java.io.IOException;
import parser.CommandType;
import parser.Parser;

public class Main {
    public static void main(String[] args) throws IOException {
        if (args.length == 0) {
            System.out.println("Uso: java -cp out main.Main <arquivo.vm ou diretorio>");
            return;
        }

        File input = new File(args[0]);

        if (input.isFile() && input.getName().endsWith(".vm")) {
            File output = new File(input.getAbsolutePath().replaceAll("\\.vm$", ".asm"));
            CodeWriter cw = new CodeWriter(output);
            translateFile(input, cw);
            cw.close();
            System.out.println("Gerado: " + output.getAbsolutePath());
        } else if (input.isDirectory()) {
            File[] vmFiles = input.listFiles((dir, name) -> name.endsWith(".vm"));
            if (vmFiles == null || vmFiles.length == 0) {
                System.out.println("Nenhum arquivo .vm encontrado em: " + input.getPath());
                return;
            }
            java.util.Arrays.sort(vmFiles);
            boolean hasSys = java.util.Arrays.stream(vmFiles)
                    .anyMatch(f -> f.getName().equals("Sys.vm"));

            File output = new File(input, input.getName() + ".asm");
            CodeWriter cw = new CodeWriter(output);
            if (hasSys) {
                cw.writeInit();
            }
            for (File vmFile : vmFiles) {
                translateFile(vmFile, cw);
            }
            cw.close();
            System.out.println("Gerado: " + output.getAbsolutePath());
        }
    }

    private static void translateFile(File vmFile, CodeWriter cw) throws IOException {
        cw.setFileName(vmFile.getName().replaceAll("\\.vm$", ""));
        Parser p = new Parser(vmFile);

        while (p.hasMoreCommands()) {
            p.advance();
            cw.writeComment(p.rawCommand());
            CommandType type = p.commandType();

            switch (type) {
                case C_ARITHMETIC -> cw.writeArithmetic(p.arg1());
                case C_PUSH       -> cw.writePush(p.arg1(), p.arg2());
                case C_POP        -> cw.writePop(p.arg1(), p.arg2());
                case C_LABEL -> cw.writeLabel(p.arg1());
                case C_GOTO  -> cw.writeGoto(p.arg1());
                case C_IF    -> cw.writeIf(p.arg1());
                case C_FUNCTION -> cw.writeFunction(p.arg1(), p.arg2());
                case C_RETURN   -> cw.writeReturn();
                case C_CALL -> cw.writeCall(p.arg1(), p.arg2());
            }
        }
    }
}