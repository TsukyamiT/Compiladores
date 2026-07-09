package VM;

import TypeCheck.MyType;
import TypeCheck.Types;
import VM.Instruction.*;

import java.util.*;
import java.io.*;


public class vm {
    protected final boolean trace;       // trace flag
    protected final byte[] bytecodes;    // the bytecodes, storing just for displaying them. Not really needed
    protected Instruction[] code;        // instructions (converted from the bytecodes)
    protected int IP;                    // instruction pointer
    protected final Stack<MyType> stack = new Stack<>();    // runtime stack
    protected boolean halt;
    protected Constant[] constantPool;

    public vm( byte [] bytecodes, boolean trace ) {
        this.trace = trace;
        this.bytecodes = bytecodes;
        decode(bytecodes);
        this.IP = 0;
        this.halt = false;
    }

    // decode the bytecodes into instructions and store them in this.code
    private void decode(byte [] bytecodes) {
        ArrayList<Instruction> inst = new ArrayList<>();
        ArrayList<Constant> constants = new ArrayList<>();
        try {
            // feed the bytecodes into a data input stream
            DataInputStream din = new DataInputStream(new ByteArrayInputStream(bytecodes));
            // convert them into intructions
            int cons = din.readInt();

            for (int i = 0; i < cons; i++) {
                byte b = din.readByte();
                Types type = Types.convert(b);
                switch (type){
                    case REAL:
                        double doubleVal = din.readDouble();
                        constants.add(new Constant(Types.REAL, doubleVal));
                        break;
                    case PALAVRAS:
                        int n = din.readInt();
                        StringBuilder f = new StringBuilder();
                        for(int j = 0; j < n; j++){
                            char strVal = din.readChar();
                            f.append(strVal);
                        }
                        constants.add(new Constant(Types.PALAVRAS, f.toString()));
                        break;
                    default:
                        if (type != Types.INTEIRO && type != Types.BOLEANO) {
                            throw new IOException("Unsupported constant type: " + type);
                        }
                        break;
                }
            }
            while (true) {
                byte b = din.readByte();
                OpCode opc = OpCode.convert(b);
                switch (opc.nArgs()) {
                    case 0:
                        inst.add(new Instruction(opc));
                        break;
                    case 1:
                        int val = din.readInt();
                        inst.add(new Instruction1Arg(opc, val));
                        break;
                    default:
                        System.out.println("This should never happen! In file vm.java, method decode(...)");
                        System.exit(1);
                }
            }
        }
        catch (java.io.EOFException e) {
            // System.out.println("reached end of input stream");
            // reached end of input stream, convert arraylist to array
            this.code = new Instruction[ inst.size() ];
            this.constantPool = new Constant[constants.size()];
            inst.toArray(this.code);
            constants.toArray(this.constantPool);
            if (trace) {
                System.out.println("Disassembled instructions");
                //dumpInstructions();
                dumpInstructionsAndBytecodes();
            }
        }
        catch (java.io.IOException e) {
            System.out.println(e);
        }
    }

    // dump the instructions, along with the corresponding bytecodes
    public void dumpInstructionsAndBytecodes() {
        int idx = 0;
        for (int i=0; i< code.length; i++) {
            StringBuilder s = new StringBuilder();
            s.append(String.format("%02X ", bytecodes[idx++]));
            if (code[i].nArgs() == 1)
                for (int k=0; k<4; k++)
                    s.append(String.format("%02X ", bytecodes[idx++]));
            System.out.println( String.format("%5s: %-15s // %s", i, code[i], s) );
        }
    }

    // dump the instructions to the screen
    public void dumpInstructions() {
        for (int i=0; i< code.length; i++)
            System.out.println( i + ": " + code[i] );
    }

    private void runtime_error(String msg) {
        System.out.println("runtime error: " + msg);
        if (trace)
            System.out.println( String.format("%22s Stack: %s", "", stack ) );
        System.exit(1);
    }

    private void exec_iconst(Integer v) {
        stack.push(new MyType(v));
    }

    private void exec_iuminus() {
        int v = stack.pop().asInt();
        stack.push(new MyType(-v));
    }

    private void exec_ipow(){
        int right = stack.pop().asInt();
        int left = stack.pop().asInt();

        int a;

        if(right < 0) a = -right;
        else a = right;

        double result = 1;
        for (int i = 0; i < a; i++)
            result *= left;

        if(right < 0) result = 1/result;

        stack.push(new MyType((int)Math.ceil(result)));
    }
    private void exec_iadd() {
        int right = stack.pop().asInt();
        int left = stack.pop().asInt();
        stack.push(new MyType(left + right));
    }


    private void exec_isub() {
        int right = stack.pop().asInt();
        int left = stack.pop().asInt();
        stack.push(new MyType(left - right));
    }
    private void exec_imult() {
        int right = stack.pop().asInt();
        int left = stack.pop().asInt();
        stack.push(new MyType(left * right));
    }
    private void exec_idiv() {
        int right = stack.pop().asInt();
        int left = stack.pop().asInt();
        if (right != 0)
            stack.push(new MyType(left / right));
        else
            runtime_error("division by 0");
    }

    private void exec_iprint() {
        int v = stack.pop().asInt();
        System.out.println(v);
    }

    private void exec_dconst(Integer d){
        stack.push(new MyType((Double)constantPool[d].getValue()));
    }

    private void exec_sconst(Integer s)
    {
        stack.push(new MyType((String) constantPool[s].getValue()));
    }

    private void exec_imod(){
        int a = stack.pop().asInt();
        int b = stack.pop().asInt();

        stack.push(new MyType(b % a));
    }

    private void exec_ieq(){
        int a = stack.pop().asInt();
        int b = stack.pop().asInt();

        stack.push(new MyType(a == b));
    }

    private void exec_ineq(){
        int a = stack.pop().asInt();
        int b = stack.pop().asInt();

        stack.push(new MyType(a != b));
    }

    private void exec_ilt(){
        int a = stack.pop().asInt();
        int b = stack.pop().asInt();

        stack.push(new MyType(b < a));
    }

    private void exec_ileq(){
        int a = stack.pop().asInt();
        int b = stack.pop().asInt();

        if(b <= a)
            stack.push(new MyType(true));
        else
            stack.push(new MyType(false));
    }

    private void exec_itod(){
        double a = stack.pop().asInt();
        stack.push(new MyType(a));
    }

    private void exec_itos(){
        stack.push(new MyType(stack.pop().asInt().toString()));
    }

    private void exec_dprint(){
        System.out.println(stack.pop().asDouble());
    }

    private void exec_duminus() {
        double v = stack.pop().asDouble();
        stack.push(new MyType(-v));
    }
    private void exec_dadd() {
        double right = stack.pop().asDouble();
        double left = stack.pop().asDouble();
        stack.push(new MyType(left + right));
    }

    private void exec_dsub() {
        double right = stack.pop().asDouble();
        double left = stack.pop().asDouble();
        stack.push(new MyType(left - right));
    }
    private void exec_dmult() {
        double left = stack.pop().asDouble();
        double right = stack.pop().asDouble();
        stack.push(new MyType(left * right));
    }
    private void exec_ddiv() {
        double right = stack.pop().asDouble();
        double left = stack.pop().asDouble();
        if (right != 0)
            stack.push(new MyType(left / right));
        else
            runtime_error("division by 0");
    }

    private void exec_deq(){
        double a = stack.pop().asDouble();
        double b = stack.pop().asDouble();

        if(a == b)
            stack.push(new MyType(true));
        else
            stack.push(new MyType(false));
    }

    private void exec_dneq(){
        double a = stack.pop().asDouble();
        double b = stack.pop().asDouble();

        if(a != b)
            stack.push(new MyType(true));
        else
            stack.push(new MyType(false));
    }

    private void exec_dlt(){
        double a = stack.pop().asDouble();
        double b = stack.pop().asDouble();

        stack.push(new MyType(b < a));
    }

    private void exec_dleq(){
        double a = stack.pop().asDouble();
        double b = stack.pop().asDouble();

        if(a <= b)
            stack.push(new MyType(true));
        else
            stack.push(new MyType(false));
    }

    private void exec_dtos(){
        stack.push(new MyType(stack.pop().asDouble().toString()));
    }

    private void exec_sprint(){
        Object value = stack.pop().getValue();
        System.out.println(value.toString());
    }

    private void exec_sconcat(){
        MyType a = stack.pop();
        MyType b = stack.pop();

        String left;
        String right;

        if(b.isString())
            left = b.asString();
        else
            left = b.getValue().toString();

        if(a.isString())
            right = a.asString();
        else
            right = a.getValue().toString();

        stack.push(new MyType(left + right));
    }

    private void exec_seq(){
        String a = stack.pop().asString();
        String b = stack.pop().asString();

        stack.push(new MyType(a.equals(b)));
    }

    private void exec_sneq(){
        String a = stack.pop().asString();
        String b = stack.pop().asString();

        stack.push(new MyType(!a.equals(b)));
    }

    private void exec_tconst(){
        stack.push(new MyType(true));
    }

    private void exec_fconst(){
        stack.push(new MyType(false));
    }

    private void exec_bprint(){
        Boolean a = stack.pop().asBoolean();
        if(a)
            System.out.println("verdadeiro");
        else
            System.out.println("falso");
    }

    private void exec_beq(){
        boolean a = stack.pop().asBoolean();
        boolean b = stack.pop().asBoolean();

        stack.push(new MyType(a == b));
    }

    private void exec_bneq(){
        boolean a = stack.pop().asBoolean();
        boolean b = stack.pop().asBoolean();

        stack.push(new MyType(a != b));
    }

    private void exec_and(){
        boolean a = stack.pop().asBoolean();
        boolean b = stack.pop().asBoolean();

        stack.push(new MyType(a && b));
    }

    private void exec_or(){
        boolean a = stack.pop().asBoolean();
        boolean b = stack.pop().asBoolean();

        stack.push(new MyType(a || b));
    }

    private void exec_not(){
        stack.push(new MyType(!stack.pop().asBoolean()));
    }

    private void exec_btos(){
        boolean a = stack.pop().asBoolean();
        if(a)
            stack.push(new MyType("verdadeiro"));
        else
            stack.push(new MyType("falso"));
    }

    private void exec_halt(){
        this.halt = true;
    }
    protected void exec_inst( Instruction inst ) {
        if (trace) {
            System.out.println( String.format("%5s: %-15s Stack: %s", IP, inst, stack ) );
        }
        OpCode opc = inst.getOpCode();
        int nArgs;
        int v;
        switch(opc) {
            case iconst:
                v = ((Instruction1Arg) inst).getArg();
                exec_iconst( v ); break;
            case iuminus:
                exec_iuminus(); break;
            case iadd:
                exec_iadd(); break;
            case isub:
                exec_isub(); break;
            case imult:
                exec_imult(); break;
            case idiv:
                exec_idiv(); break;
            case iprint:
                exec_iprint(); break;
            case ipow:
                exec_ipow(); break;
            case dconst:
                v = ((Instruction1Arg) inst).getArg();
                exec_dconst( v ); break;
            case sconst:
                v = ((Instruction1Arg) inst).getArg();
                exec_sconst( v ); break;
            case imod:
                exec_imod(); break;
            case ieq:
                exec_ieq(); break;
            case ineq:
                exec_ineq(); break;
            case ilt:
                exec_ilt(); break;
            case ileq:
                exec_ileq(); break;
            case itod:
                exec_itod(); break;
            case itos:
                exec_itos(); break;
            case dprint:
                exec_dprint(); break;
            case duminus:
                exec_duminus(); break;
            case dadd:
                exec_dadd(); break;
            case dsub:
                exec_dsub(); break;
            case dmult:
                exec_dmult(); break;
            case ddiv:
                exec_ddiv(); break;
            case deq:
                exec_deq(); break;
            case dneq:
                exec_dneq(); break;
            case dlt:
                exec_dlt(); break;
            case dleq:
                exec_dleq(); break;
            case dtos:
                exec_dtos(); break;
            case sprint:
                exec_sprint(); break;
            case sconcat:
                exec_sconcat(); break;
            case seq:
                exec_seq(); break;
            case sneq:
                exec_sneq(); break;
            case tconst:
                exec_tconst(); break;
            case fconst:
                exec_fconst(); break;
            case bprint:
                exec_bprint(); break;
            case beq:
                exec_beq(); break;
            case bneq:
                exec_bneq(); break;
            case and:
                exec_and(); break;
            case or:
                exec_or(); break;
            case not:
                exec_not(); break;
            case btos:
                exec_btos(); break;
            case halt:
                exec_halt(); break;
            default:
                System.out.println("This should never happen! In file vm.java, method exec_inst()");
                System.exit(1);
        }
    }

    public void run() {
        if (trace) {
            System.out.println("Trace while running the code");
            System.out.println("Execution starts at instrution " + IP);
        }
        while (!halt && IP < code.length) {
            exec_inst( code[IP] );
            IP++;
        }
        if (trace)
            System.out.println( String.format("%22s Stack: %s", "", stack ) );
    }

}

