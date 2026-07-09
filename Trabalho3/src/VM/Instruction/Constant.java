package VM.Instruction;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Objects;

import TypeCheck.Types;
import VM.OpCode;

public class Constant{
    private final Object value;
    private final Types types;

    public Constant(Types type, Object value) {
        //super(opcode);
        this.types = type;
        this.value = value;
    }

    public Object getValue() {
        return value;
    }
    public void writeTo(DataOutputStream out) throws IOException {
        out.writeByte(types.ordinal());
        switch(types) {
            case REAL:
                out.writeDouble((Double)value);
                break;
            case PALAVRAS:
                String a = value.toString();
                out.writeInt(a.length());
                out.writeChars(a);
                break;
            default:
                throw new IllegalArgumentException("Unsupported constant type for opcode: " + types);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Constant)) return false;
        Constant other = (Constant) o;
        return types == other.types && Objects.equals(value, other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(types, value);
    }
}