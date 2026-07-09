package VM;

import TypeCheck.MyType;
import VM.Instruction.Instruction;
import VM.Instruction.Instruction1Arg;

public class vm3 extends vm2{
    private int FP = 0;

    public vm3(byte[] bytecodes, boolean trace) {
        super(bytecodes, trace);
    }

    private void exec_lalloc(int n) {
        if (trace) {
            System.out.println("LALLOC - Before: Stack size = " + stack.size() + ", FP = " + FP);
        }

        for (int i = 0; i < n; i++) {
            stack.push(new MyType(null));
        }

        if (trace) {
            System.out.println("LALLOC - After: Stack size = " + stack.size() + ", FP = " + FP);
            System.out.println("Allocated " + n + " local variables");
        }
    }

    private void exec_lload(int addr) {
        // Let's debug the local variable access
        if (trace) {
            System.out.println("LLOAD - FP = " + FP + ", addr = " + addr + ", accessing index " + (FP + addr));
        }

        MyType val = stack.get(FP + addr);

        if (trace) {
            System.out.println("LLOAD - Value at [" + (FP + addr) + "] = " + (val.getValue() == null ? "null" : val.getValue()));
        }

        if (val.isInt())
            stack.push(new MyType(val.asInt()));
        else if (val.isDouble())
            stack.push(new MyType(val.asDouble()));
        else if (val.isString())
            stack.push(new MyType(val.asString()));
        else if (val.isBoolean())
            stack.push(new MyType(val.asBoolean()));
/*        else
            stack.push(new MyType(null));*/
    }

    private void printStack() {
        System.out.println("Current Stack: ");
        for (int i = 0; i < stack.size(); i++) {
            System.out.println("  Address: " + i + " Value: " + stack.get(i).getValue());
        }
    }

    private void exec_lstore(int addr) {
        MyType val = stack.pop();

        if (trace) {
            System.out.println("LSTORE - FP = " + FP + ", addr = " + addr + ", storing at index " + (FP + addr));
            System.out.println("LSTORE - Value to store: " + (val.getValue() == null ? "null" : val.getValue()));
        }

        if(val.isInt())
            stack.set(FP + addr, new MyType(val.asInt()));
        else if (val.isDouble())
            stack.set(FP + addr, new MyType(val.asDouble()));
        else if(val.isString())
            stack.set(FP + addr, new MyType(val.asString()));
        else if (val.isBoolean())
            stack.set(FP + addr, new MyType(val.asBoolean()));
/*        else
            stack.set(FP + addr, new MyType(null));*/

        if (trace) {
            System.out.println("LSTORE - After store: [" + (FP + addr) + "] = " + stack.get(FP + addr).getValue());
        }
    }

    private void exec_pop(int n) {
        for (int i = 0; i < n; i++) {
            stack.pop();
        }
    }

    private void exec_call(int addr) {
        if (trace) {
            System.out.println("CALL - Before: Stack size = " + stack.size() + ", FP = " + FP);
        }
        stack.push(new MyType(FP));
        stack.push(new MyType(IP));

        FP = stack.size() - 2;
        IP = addr - 1;

        if (trace) {
            System.out.println("CALL - After: Stack size = " + stack.size() + ", FP = " + FP);
            System.out.println("Stack frame: [" + FP + "] = " + stack.get(FP).getValue() + " (old FP), [" + (FP+1) + "] = " + stack.get(FP+1).getValue() + " (return addr)");
        }
    }

    private void exec_retval(int n) {
        MyType returnValue = stack.pop();

        int fpAntigo = stack.get(FP).asInt();
        // System.out.println("FP:" + (FP-2));
        int retAddr = stack.get(FP + 1).asInt();

        while (stack.size() > FP )
            if(!stack.isEmpty())
                stack.pop();

        IP = retAddr;
        FP = fpAntigo;

        for (int i = 0; i < n; i++)
            stack.pop();
        stack.push(returnValue);
    }

    private void exec_ret(int n) {
        int fpAntigo = stack.get(FP).asInt();
        int retAddr = stack.get(FP + 1).asInt();

        while (stack.size() > FP )
            if(!stack.isEmpty())
                stack.pop();

        IP = retAddr;
        FP = fpAntigo;

        for (int i = 0; i < n; i++)
            stack.pop();
    }


    protected void exec_inst(Instruction inst) {
        if (trace) {
            System.out.println( String.format("%5s: %-15s Stack: %s", IP, inst, stack ) );
        }
        OpCode opc = inst.getOpCode();
        int v;

        switch (opc) {
            case lalloc:
                v = ((Instruction1Arg) inst).getArg();
                exec_lalloc( v ); break;
            case lload:
                v = ((Instruction1Arg) inst).getArg();
                exec_lload( v ); break;
            case lstore:
                v = ((Instruction1Arg) inst).getArg();
                exec_lstore( v ); break;
            case pop:
                v = ((Instruction1Arg) inst).getArg();
                exec_pop( v ); break;
            case call:
                v = ((Instruction1Arg) inst).getArg();
                exec_call( v ); break;
            case retval:
                v = ((Instruction1Arg) inst).getArg();
                exec_retval( v ); break;
            case ret:
                v = ((Instruction1Arg) inst).getArg();
                exec_ret( v ); break;
            default:
                super.exec_inst(inst);
        }
    }
}