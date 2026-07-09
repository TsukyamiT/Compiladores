import CodeGenerator.CodeGen;
import Tuga.TugaLexer;
import Tuga.TugaParser;
import TypeCheck.TypeChecker;
import VM.vm;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

public class TugaCompileAndRun {
    static boolean showAsm;

    public static void main(String[] args) {

        boolean showLexerErrors = false;
        boolean showParserErrors = false;
        boolean showTypeCheckingErrors = true;

        boolean trace = false;
        boolean escrita = true;

        if(!escrita){
            if (args.length < 1) {
                System.out.println("Usage: java TugaCompiler <filename> [-asm]");
                System.exit(0);
            }
            showAsm = args.length == 2 && args[1].equals("-asm");
            String inputFilename = args[0];
            if (!inputFilename.endsWith(".Tuga")) {
                System.out.println("input file must have a '.Tuga' extension");
                System.exit(0);
            }


            String outputFilename = inputFilename + "bc";
            //trace = args.length == 2 && args[1].equals("-trace");
            try {
                InputStream is = new FileInputStream(inputFilename);
                CharStream input = CharStreams.fromStream(is);

                MyErrorListener myErrorListener = new MyErrorListener(showLexerErrors, showParserErrors);
                ParseTree tree = eLexparse(input, myErrorListener);

                ParseTreeWalker walker = new ParseTreeWalker();
                TypeChecker typeChecker = new TypeChecker();
                walker.walk(typeChecker, tree);
                //int numParsingErrors = parser.getNumberOfSyntaxErrors();
                CodeGen codeGen = new CodeGen(typeChecker.types);
                if(myErrorListener.getNumParsingErrors() > 0)
                    System.out.println("Input has parsing errors");
                else if (myErrorListener.getNumLexerErrors() > 0)
                    System.out.println("Input has lexical errors");
                else if (showTypeCheckingErrors && typeChecker.hasTypeCheckingErrors())
                    System.out.println("Input has type checking errors");
                else {
                    codeGen.visit(tree);
                    codeGen.dumpCode();
                    codeGen.saveBytecodes(outputFilename);
                    byte[] bytecodes = loadBytecodes(outputFilename);
                    if (trace) {
                        System.out.println("Bytecodes");
                        dumpBytecodes(bytecodes);
                    }
                    System.out.println("*** VM output ***");
                    vm VM = new vm(bytecodes, trace);
                    VM.run();
                }
                //codeGen.saveBytecodes(outputFilename);
            } catch (java.io.IOException e) {
                System.out.println(e);
            }
        }
        else
        {
            try {
                CharStream input = CharStreams.fromStream(System.in);

                MyErrorListener myErrorListener = new MyErrorListener(showLexerErrors, showParserErrors);
                ParseTree tree = eLexparse(input, myErrorListener);

                ParseTreeWalker walker = new ParseTreeWalker();
                TypeChecker typeChecker = new TypeChecker();
                walker.walk(typeChecker, tree);

                CodeGen codeGen = new CodeGen(typeChecker.types);
                if(myErrorListener.getNumParsingErrors() > 0)
                    System.out.println("Input has parsing errors");
                else if (myErrorListener.getNumLexerErrors() > 0)
                    System.out.println("Input has lexical errors");
                else if (showTypeCheckingErrors && typeChecker.hasTypeCheckingErrors())
                    System.out.println("Input has type checking errors");
                else {
                    codeGen.visit(tree);
                    codeGen.dumpCode();
                    codeGen.saveBytecodes("bytecodes.bc");
                    byte[] bytecodes = loadBytecodes("bytecodes.bc");
                    if (trace) {
                        System.out.println("Bytecodes");
                        dumpBytecodes(bytecodes);
                    }
                    System.out.println("*** VM output ***");
                    vm VM = new vm(bytecodes, trace);
                    VM.run();
                }
                //codeGen.saveBytecodes(outputFilename);
            } catch (java.io.IOException e) {
                System.out.println(e);
            }
        }
/*
        if (args.length < 1) {
            System.out.println("Usage: java calVM <filename> [-trace]");
            System.exit(0);
        }

        boolean trace = args.length == 2 && args[1].equals("-trace");
        String filename = args[0];
        if (!filename.endsWith(".Tuga")) {
            System.out.println("input file must have a '.Tuga' extension");
            System.exit(0);
        }

 */
        /*try {
            byte[] bytecodes = loadBytecodes(filename);
            if (trace) {
                System.out.println("Bytecodes");
                dumpBytecodes(bytecodes);
            }
            vm VM = new vm(bytecodes, trace);
            VM.run();
        }
        catch (java.io.IOException e) {
            System.out.println(e);
        }

         */
    }

    public static void dumpBytecodes(byte [] bytecodes) {
        /*
        for (byte b : bytecodes)
            System.out.print(b + " ");
        System.out.println();
        */
        StringBuilder s = new StringBuilder();
        for (byte b : bytecodes)
            s.append(String.format("%02X ", b));
        System.out.println(s);
    }

    public static byte[] loadBytecodes(String filename) throws IOException {
        try {
            File file = new File(filename);
            byte [] bytecodes = new byte[(int) file.length()];
            try(FileInputStream fis = new FileInputStream(file)) {
                fis.read(bytecodes);
            }
            return bytecodes;
        }
        catch (IOException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public static ParseTree eLexparse(CharStream input, MyErrorListener errorListener){
        TugaLexer lexer = new TugaLexer(input);
        lexer.removeErrorListeners();
        lexer.addErrorListener( errorListener );

        CommonTokenStream tokens = new CommonTokenStream( lexer );

        TugaParser parser = new TugaParser(tokens);
        parser.removeErrorListeners();
        parser.addErrorListener( errorListener );
        ParseTree tree = parser.prog();

        return tree;
    }
}
