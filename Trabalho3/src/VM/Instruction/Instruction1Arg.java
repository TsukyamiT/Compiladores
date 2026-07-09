package VM.Instruction;

import TypeCheck.MyType;
import VM.OpCode;
import java.io.DataOutputStream;
import java.io.IOException;

public class Instruction1Arg extends Instruction {
    int arg;

    public Instruction1Arg(OpCode opc, int arg) {
        super(opc);
        this.arg = arg;
    }

    public int getArg() {
        return arg;
    }

    public void setArg(int newArg) {
        this.arg = newArg;
    }

    @Override
    public int nArgs() {
        return 1;
    }

    @Override
    public String toString() {
        return opc.toString() + " " + arg;
    }

    @Override
    public void writeTo(DataOutputStream out) throws IOException {
        out.writeByte(super.opc.ordinal());

       /* if (arg instanceof Integer)
            out.writeInt((Integer) arg);
        else if (arg instanceof Double)
            out.writeDouble((Double) arg);
        else if (arg instanceof String)
            out.writeUTF((String) arg);
        else if (arg instanceof Boolean)
            out.writeBoolean((Boolean) arg);
        else
            throw new IllegalArgumentException("Unsupported argument type: " + arg.getClass());


        */

        out.writeInt(arg);
    }
}
