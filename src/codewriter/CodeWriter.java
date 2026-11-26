package codewriter;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class CodeWriter {
    private final FileWriter writer;
    private String fileName = "";
    private int labelCounter = 0;

    public CodeWriter(File outputFile) throws IOException{
        this.writer = new FileWriter(outputFile);
    }
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

        public void writeComment(String command) throws IOException {
        writer.write("// " + command + "\n");
    }

    public void writeLine(String Line) throws IOException{
        writer.write(Line + "\n");
    }

        protected void pushD() throws IOException {
        writeLine("@SP");
        writeLine("A=M");
        writeLine("M=D");
        writeLine("@SP");
        writeLine("M=M+1");
    }

    protected void popToD() throws IOException {
        writeLine("@SP");
        writeLine("AM=M-1");
        writeLine("D=M");
    }

    public void writeArithmetic(String command) throws IOException {
        if (command.equals("add")) {
            popToD();
            writeLine("A=A-1");
            writeLine("M=D+M");
        }
    }

    public void writePush(String segment, int index) throws IOException {
        if (segment.equals("constant")) {
            writeLine("@" + index);
            writeLine("D=A");
            pushD();
        }
    }

    public void writePop(String segment, int index) throws IOException {
        // Implementado nos próximos commits
    }

    public void close() throws IOException {
        writer.close();
    }
}
