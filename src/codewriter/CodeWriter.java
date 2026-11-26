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
        switch (command) {
            case "add" -> { popToD(); writeLine("A=A-1"); writeLine("M=D+M"); }
            case "sub" -> { popToD(); writeLine("A=A-1"); writeLine("M=M-D"); }
            case "and" -> { popToD(); writeLine("A=A-1"); writeLine("M=D&M"); }
            case "or"  -> { popToD(); writeLine("A=A-1"); writeLine("M=D|M"); }
            case "neg" -> { writeLine("@SP"); writeLine("A=M-1"); writeLine("M=-M"); }
            case "not" -> { writeLine("@SP"); writeLine("A=M-1"); writeLine("M=!M"); }
            case "eq"  -> writeComparison("JEQ", "EQ");
            case "gt"  -> writeComparison("JGT", "GT");
            case "lt"  -> writeComparison("JLT", "LT");
            default    -> throw new IllegalArgumentException("Comando desconhecido: " + command);
        }
    }

    private void writeComparison(String jump, String opName) throws IOException {
            int id = labelCounter++;
            String trueLabel = "TRUE_" + opName + "_" + id;
            String endLabel  = "END_" + opName + "_" + id;

            popToD();
            writeLine("A=A-1");
            writeLine("D=M-D");
            writeLine("@" + trueLabel);
            writeLine("D;" + jump);
            writeLine("@SP");
            writeLine("A=M-1");
            writeLine("M=0");
            writeLine("@" + endLabel);
            writeLine("0;JMP");
            writeLine("(" + trueLabel + ")");
            writeLine("@SP");
            writeLine("A=M-1");
            writeLine("M=-1");
            writeLine("(" + endLabel + ")");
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
