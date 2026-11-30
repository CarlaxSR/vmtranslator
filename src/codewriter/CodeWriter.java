package codewriter;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class CodeWriter {
    private final FileWriter writer;
    private String fileName = "";
    private int labelCounter = 0;
    private String currentFunction = "";
    private int callCounter = 0;

    public void writeInit() throws IOException {
        writeComment("Bootstrap");
        writeLine("@256");
        writeLine("D=A");
        writeLine("@SP");
        writeLine("M=D");
        writeCall("Sys.init", 0);
    }

    public void writeCall(String funcName, int nArgs) throws IOException {
        String caller = currentFunction.isEmpty() ? "Bootstrap" : currentFunction;
        String retLabel = caller + "$ret." + (callCounter++);

        // push retLabel
        writeLine("@" + retLabel);
        writeLine("D=A");
        pushD();

        // push LCL, ARG, THIS, THAT
        for (String seg : new String[]{"LCL", "ARG", "THIS", "THAT"}) {
            writeLine("@" + seg);
            writeLine("D=M");
            pushD();
        }

        // ARG = SP - 5 - nArgs
        writeLine("@SP");
        writeLine("D=M");
        writeLine("@5");
        writeLine("D=D-A");
        writeLine("@" + nArgs);
        writeLine("D=D-A");
        writeLine("@ARG");
        writeLine("M=D");

        // LCL = SP
        writeLine("@SP");
        writeLine("D=M");
        writeLine("@LCL");
        writeLine("M=D");

        // goto funcName
        writeLine("@" + funcName);
        writeLine("0;JMP");

        // (retLabel)
        writeLine("(" + retLabel + ")");
    }

    private String scopedLabel(String label) {
        return currentFunction.isEmpty() ? label : currentFunction + "$" + label;
    }

    public void writeLabel(String label) throws IOException {
        writeLine("(" + scopedLabel(label) + ")");
    }

    public void writeGoto(String label) throws IOException {
        writeLine("@" + scopedLabel(label));
        writeLine("0;JMP");
    }

    public void writeIf(String label) throws IOException {
        popToD();
        writeLine("@" + scopedLabel(label));
        writeLine("D;JNE");
    }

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

    private String basePointer(String segment) {
        return switch (segment) {
            case "local"    -> "LCL";
            case "argument" -> "ARG";
            case "this"     -> "THIS";
            case "that"     -> "THAT";
            default         -> null;
        };
    }

    public void writePush(String segment, int index) throws IOException {
        String base = basePointer(segment);
        if (segment.equals("constant")) {
            writeLine("@" + index);
            writeLine("D=A");
            pushD();
        } else if (base != null) {
            writeLine("@" + index);
            writeLine("D=A");
            writeLine("@" + base);
            writeLine("A=D+M");
            writeLine("D=M");
            pushD();
        } else if (segment.equals("temp")) {
            writeLine("@" + (5 + index));
            writeLine("D=M");
            pushD();
        } else if (segment.equals("pointer")) {
            writeLine(index == 0 ? "@THIS" : "@THAT");
            writeLine("D=M");
            pushD();
        } else if (segment.equals("static")) {
            writeLine("@" + fileName + "." + index);
            writeLine("D=M");
            pushD();
        }
    }

    public void writePop(String segment, int index) throws IOException {
        String base = basePointer(segment);
        if (base != null) {
            writeLine("@" + index);
            writeLine("D=A");
            writeLine("@" + base);
            writeLine("D=D+M");
            writeLine("@R13");
            writeLine("M=D");
            popToD();
            writeLine("@R13");
            writeLine("A=M");
            writeLine("M=D");
        }
        else if (segment.equals("temp"))
        {popToD();
            writeLine("@"+ (5 + index));
            writeLine("M=D");
        } else if (segment.equals("pointer")) {
            popToD();
            writeLine(index == 0 ? "@THIS" : "@THAT");
            writeLine("M=D");
        } else if (segment.equals("static")) {
            popToD();
            writeLine("@" + fileName + "." + index);
            writeLine("M=D");
        }
    }

    public void writeFunction(String funcName, int nVars) throws IOException {
        this.currentFunction = funcName;
        writeLine("(" + funcName + ")");
        for (int i = 0; i < nVars; i++) {
            writeLine("@0");
            writeLine("D=A");
            pushD();
        }
    }

    public void writeReturn() throws IOException {
        // endFrame (R13) = LCL
        writeLine("@LCL");
        writeLine("D=M");
        writeLine("@R13");
        writeLine("M=D");

        // retAddr (R14) = *(endFrame - 5)
        writeLine("@5");
        writeLine("A=D-A");
        writeLine("D=M");
        writeLine("@R14");
        writeLine("M=D");

        // *ARG = pop()
        popToD();
        writeLine("@ARG");
        writeLine("A=M");
        writeLine("M=D");

        // SP = ARG + 1
        writeLine("@ARG");
        writeLine("D=M+1");
        writeLine("@SP");
        writeLine("M=D");

        // Restaura THAT, THIS, ARG, LCL
        for (String seg : new String[]{"THAT", "THIS", "ARG", "LCL"}) {
            writeLine("@R13");
            writeLine("AM=M-1");
            writeLine("D=M");
            writeLine("@" + seg);
            writeLine("M=D");
        }

        // goto retAddr
        writeLine("@R14");
        writeLine("A=M");
        writeLine("0;JMP");
    }

    public void close() throws IOException {
        writer.close();
    }
}
