package VM;

import TypeCheck.MyType;
import TypeCheck.Types;
import VM.Instruction.*;

import java.util.*;
import java.io.*;

public class vm2 extends vm{
    private MyType[] memory;
    private int globalTop = 0;

    public vm2(byte[] bytecodes, boolean trace) {
        super(bytecodes, trace);
        this.memory = new MyType[100];
    }

   /* private void exec_declvar(int varIndex, int typeIndex) {
        String varName = (String) constantPool[varIndex].getValue();
        Types varType = Types.convert((byte) typeIndex);

        MyType initialValue;
        switch (varType) {
            case INTEIRO:
                initialValue = new MyType(0);
                break;
            case REAL:
                initialValue = new MyType(0.0);
                break;
            case PALAVRAS:
                initialValue = new MyType("");
                break;
            case BOLEANO:
                initialValue = new MyType(false);
                break;
            default:
                initialValue = new MyType(null);
                break;
        }

        memory[varIndex] = initialValue;

        if (trace) {
            System.out.println("A declarar variável: " + varName + " do tipo: " + varType + " com valor inicial: " + initialValue);
        }
    }*/



    private void exec_jump(Integer v){
        IP = v - 1;
    }

    private void exec_jumpf(Integer v){
        MyType cond = stack.pop();
        if (!((Boolean) cond.getValue())) {
            IP = v - 1;
        }
    }

    private void exec_gload(Integer v){
        MyType val = memory[v];
        if (val == null || val.getValue() == null) {
            System.out.println("erro de runtime: tentativa de acesso a valor NULO");
            System.exit(0);
        }
        stack.push(val);
    }

    private void exec_galloc(Integer v){
        for (int i = 0; i < v; i++) {
            memory[globalTop + i] = new MyType(null);
        }
        globalTop += v;
    }

    private void exec_gstore(Integer v){
        MyType val = stack.pop();
       // stack.push(val);
        memory[v] = val;
    }



    protected void exec_inst(Instruction inst) {
        if (trace) {
            System.out.println( String.format("%5s: %-15s Stack: %s", IP, inst, stack ) );
        }
        OpCode opc = inst.getOpCode();
        int v;

        switch (opc) {
            case jump:
                v = ((Instruction1Arg) inst).getArg();
                exec_jump( v ); break;
            case jumpf:
                v = ((Instruction1Arg) inst).getArg();
                exec_jumpf( v ); break;
            case gload:
                v = ((Instruction1Arg) inst).getArg();
                exec_gload( v ); break;
            case galloc:
                v = ((Instruction1Arg) inst).getArg();
                exec_galloc( v ); break;
            case gstore:
                v = ((Instruction1Arg) inst).getArg();
                exec_gstore( v ); break;
            default:
                super.exec_inst(inst);
        }
    }
}
